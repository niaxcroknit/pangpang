package com.pangparapang.game;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

/** 아침 알림을 띄우고, 폰을 다시 켰을 때 알림 예약을 되살려요. */
public class ReminderReceiver extends BroadcastReceiver {
    static final String ACTION_FIRE = "com.pangparapang.game.DAILY_REMINDER";
    private static final String CHANNEL = "daily";

    @Override
    public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        PangWidget.refresh(c); // 새 날이 되면 위젯도 '아직 안 했어요'로 바꿔요
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            Reminder.schedule(c);
            return;
        }
        if (!ACTION_FIRE.equals(action) || !Reminder.isOn(c)) return;
        // 오늘 퍼즐을 이미 깼으면 알리지 않아요
        if (Reminder.todayKey().equals(Reminder.prefs(c).getString(Reminder.KEY_DONE, ""))) return;
        if (Build.VERSION.SDK_INT >= 33
                && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;

        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Context t = PangWidget.localized(c);
        NotificationChannel ch = new NotificationChannel(CHANNEL, t.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription(t.getString(R.string.notif_channel_desc));
        nm.createNotificationChannel(ch);

        Intent open = new Intent(c, MainActivity.class).putExtra(PangWidget.EXTRA_OPEN, "daily")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 2, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_notify)
                .setColor(0xFFFF6F89)
                .setContentTitle(t.getString(R.string.notif_title))
                .setContentText(t.getString(R.string.notif_text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        nm.notify(1, n);
    }
}
