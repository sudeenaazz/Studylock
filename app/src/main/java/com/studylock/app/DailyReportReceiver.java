
package com.studylock.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DailyReportReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        String day = new SimpleDateFormat(
            "yyyyMMdd", Locale.getDefault()
        ).format(new Date());

        android.content.SharedPreferences prefs =
            context.getSharedPreferences(
                "StudyLock", Context.MODE_PRIVATE);

        int minutes = prefs.getInt(day + "_minutes", 0);
        int sessions = prefs.getInt(day + "_sessions", 0);

        String message;

        if (minutes == 0) {
            message = "Bugün henüz çalışma kaydın yok. " +
                      "Yarın küçük bir hedefle başlayabilirsin.";
        } else if (minutes < 60) {
            message = "Bugün " + minutes +
                      " dakika çalıştın. Yarın biraz daha " +
                      "çalışmayı deneyebilirsin.";
        } else {
            message = "Bugün " + minutes +
                      " dakika ve " + sessions +
                      " seans çalıştın. Emeğine sağlık!";
        }

        NotificationManager manager =
            (NotificationManager) context.getSystemService(
                Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel =
                new NotificationChannel(
                    "studylock",
                    "StudyLock Bildirimleri",
                    NotificationManager.IMPORTANCE_DEFAULT);

            manager.createNotificationChannel(channel);
        }

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26)
            builder = new Notification.Builder(context, "studylock");
        else
            builder = new Notification.Builder(context);

        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Günlük StudyLock Raporun")
            .setContentText(message)
            .setStyle(new Notification.BigTextStyle()
                .bigText(message))
            .setAutoCancel(true);

        manager.notify(2100, builder.build());
    }
}
