package com.pangparapang.game;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;

/** 매일 아침 8시 30분쯤 "오늘의 퍼즐" 알림을 예약하거나 꺼요. (정확한 시각 권한 없이, 기기 배터리에 맞춰 조금 늦을 수 있어요) */
final class Reminder {
    static final String PREFS = "pang_reminder";
    static final String KEY_ON = "on";
    static final String KEY_DONE = "dailyDone";
    private static final int HOUR = 8, MINUTE = 30;

    private Reminder() {}

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean isOn(Context c) {
        return prefs(c).getBoolean(KEY_ON, false);
    }

    static void set(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_ON, on).apply();
        schedule(c);
    }

    /** 켜져 있으면 다음 아침부터 하루 한 번, 꺼져 있으면 예약을 지워요. */
    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(c, ReminderReceiver.class).setAction(ReminderReceiver.ACTION_FIRE);
        PendingIntent pi = PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
        if (!isOn(c)) return;
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, HOUR);
        next.set(Calendar.MINUTE, MINUTE);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) next.add(Calendar.DAY_OF_YEAR, 1);
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi);
    }

    /** 오늘 날짜를 게임과 같은 모양(20261126)으로 만들어요. */
    static String todayKey() {
        Calendar n = Calendar.getInstance();
        return String.valueOf(n.get(Calendar.YEAR) * 10000 + (n.get(Calendar.MONTH) + 1) * 100 + n.get(Calendar.DAY_OF_MONTH));
    }
}
