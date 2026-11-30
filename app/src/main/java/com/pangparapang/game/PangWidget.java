package com.pangparapang.game;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Locale;

/** 홈 화면 위젯: 오늘의 퍼즐을 깼는지와 연속 일수를 보여 줘요. 누르면 오늘의 퍼즐이 바로 열려요. */
public class PangWidget extends AppWidgetProvider {
    static final String PREFS = "pang_widget";
    static final String EXTRA_OPEN = "open";

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** 게임이 알려 준 값(마지막으로 깬 날, 연속 일수, 게임 언어)을 저장하고 위젯을 새로 그려요. */
    static void save(Context c, String lastDaily, int streak, String lang) {
        prefs(c).edit().putString("last", lastDaily).putInt("streak", streak).putString("lang", lang).apply();
        refresh(c);
    }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, PangWidget.class));
        if (ids.length > 0) draw(c, m, ids);
    }

    /** 게임 안에서 고른 언어로 문구를 보여 줘요(아직 모르면 폰 언어). */
    static Context localized(Context c) {
        String lang = prefs(c).getString("lang", "");
        if (lang == null || lang.isEmpty()) return c;
        Configuration conf = new Configuration(c.getResources().getConfiguration());
        conf.setLocale(Locale.forLanguageTag(lang));
        return c.createConfigurationContext(conf);
    }

    static String dayKey(int daysAgo) {
        Calendar n = Calendar.getInstance();
        n.add(Calendar.DAY_OF_YEAR, -daysAgo);
        return String.valueOf(n.get(Calendar.YEAR) * 10000 + (n.get(Calendar.MONTH) + 1) * 100 + n.get(Calendar.DAY_OF_MONTH));
    }

    private static void draw(Context c, AppWidgetManager m, int[] ids) {
        SharedPreferences p = prefs(c);
        String last = p.getString("last", "");
        boolean done = dayKey(0).equals(last);
        // 어제나 오늘 깼을 때만 연속 기록이 살아 있어요
        int streak = done || dayKey(1).equals(last) ? p.getInt("streak", 0) : 0;
        Context t = localized(c);

        Intent open = new Intent(c, MainActivity.class)
                .putExtra(EXTRA_OPEN, "daily")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 3, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
            v.setTextViewText(R.id.w_title, t.getString(R.string.widget_title));
            v.setTextViewText(R.id.w_status, t.getString(done ? R.string.widget_done : R.string.widget_todo));
            v.setTextColor(R.id.w_status, c.getColor(done ? R.color.w_done : R.color.w_todo));
            v.setTextViewText(R.id.w_streak, streak > 0
                    ? t.getString(R.string.widget_streak, streak) : t.getString(R.string.widget_streak_none));
            v.setOnClickPendingIntent(R.id.w_root, pi);
            m.updateAppWidget(id, v);
        }
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        draw(c, m, ids);
    }

    /** 날짜가 바뀌거나 시간대·언어가 바뀌면 다시 그려요. */
    @Override
    public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);
        String a = intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(a) || Intent.ACTION_LOCALE_CHANGED.equals(a)) refresh(c);
    }
}
