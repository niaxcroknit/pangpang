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
        NotificationChannel ch = new NotificationChannel(CHANNEL, "오늘의 퍼즐 알림", NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription("매일 아침 새 퍼즐이 열리면 알려 드려요");
        nm.createNotificationChannel(ch);

        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 2, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_notify)
                .setColor(0xFFFF6F89)
                .setContentTitle("오늘의 퍼즐이 열렸어요")
                .setContentText("새 퍼즐 하나가 기다려요. 연속 기록을 이어 가 볼까요?")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        nm.notify(1, n);
    }
}
