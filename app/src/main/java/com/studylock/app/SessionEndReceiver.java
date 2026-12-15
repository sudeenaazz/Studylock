
package com.studylock.app;

import android.content.*;
import android.app.*;
import android.os.Build;

public class SessionEndReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        SharedPreferences prefs =
            context.getSharedPreferences(
                MainActivity.PREFS,
                Context.MODE_PRIVATE);

        long end = prefs.getLong(MainActivity.END, 0);

        if (end == 0 ||
            end > System.currentTimeMillis()) {
            return;
        }

        long start = prefs.getLong(MainActivity.START, 0);

        int minutes = start > 0
            ? (int)Math.max(0, (end - start) / 60000L)
            : 0;

        String today = new java.text.SimpleDateFormat(
            "yyyyMMdd",
            java.util.Locale.US
        ).format(new java.util.Date());

        boolean same = today.equals(
            prefs.getString("statsDay", ""));

        int sessions = same
            ? prefs.getInt("sessions", 0) : 0;

        int total = same
            ? prefs.getInt("totalMinutes", 0) : 0;

        prefs.edit()
            .putString("statsDay", today)
            .putInt("sessions", sessions + 1)
            .putInt("totalMinutes", total + minutes)
            .putLong(MainActivity.END, 0)
            .putLong(MainActivity.START, 0)
            .apply();

        NotificationManager manager =
            (NotificationManager)context.getSystemService(
                Context.NOTIFICATION_SERVICE);

        if (manager == null) return;

        if (Build.VERSION.SDK_INT >= 26) {

            NotificationChannel channel =
                new NotificationChannel(
                    "studylock",
                    "StudyLock bildirimleri",
                    NotificationManager.IMPORTANCE_DEFAULT);

            manager.createNotificationChannel(channel);
        }

        Notification notification;

        if (Build.VERSION.SDK_INT >= 26) {

            notification =
                new Notification.Builder(context, "studylock")
                    .setSmallIcon(
                        android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(
                        "StudyLock • Süre tamamlandı!")
                    .setContentText(
                        "Tebrikler! Odak oturumun tamamlandı.")
                    .setAutoCancel(true)
                    .build();

        } else {

            notification =
                new Notification.Builder(context)
                    .setSmallIcon(
                        android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(
                        "StudyLock • Süre tamamlandı!")
                    .setContentText(
                        "Tebrikler! Odak oturumun tamamlandı.")
                    .setAutoCancel(true)
                    .build();
        }

        manager.notify(12, notification);
    }
}
