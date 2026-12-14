
package com.studylock.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.view.Gravity;
import android.view.accessibility.AccessibilityManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.provider.Settings;
import android.net.Uri;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {

    private TextView timerText, statusText, statsText;
    private EditText durationInput;
    private CountDownTimer timer;
    private long endTime = 0;
    private SharedPreferences prefs;
    private final List<String> names = new ArrayList<>();
    private final List<String> packages = new ArrayList<>();
    private final Set<String> selected = new HashSet<>();

    private static final String PREF = "StudyLock";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences(PREF, MODE_PRIVATE);
        selected.addAll(prefs.getStringSet(
            "selectedApps", new HashSet<>()));

        createNotificationChannel();
        scheduleDailyReport();
        requestNotificationPermission();
        createScreen();
        restoreTimer();
        updateStats();
    }

    private void createScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setGravity(Gravity.CENTER);
        root.setPadding(24, 30, 24, 30);
        root.setBackgroundColor(Color.rgb(18,20,35));

        TextView title = new TextView(this);
        title.setText("STUDYLOCK");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        statusText = new TextView(this);
        statusText.setTextColor(Color.LTGRAY);
        statusText.setTextSize(17);
        statusText.setGravity(Gravity.CENTER);
        root.addView(statusText);

        timerText = new TextView(this);
        timerText.setTextColor(Color.WHITE);
        timerText.setTextSize(55);
        timerText.setGravity(Gravity.CENTER);
        root.addView(timerText);

        durationInput = new EditText(this);
        durationInput.setSingleLine(true);
        durationInput.setInputType(2);
        durationInput.setHint("Çalışma süresi (dakika)");
        durationInput.setTextColor(Color.WHITE);
        durationInput.setHintTextColor(Color.LTGRAY);
        durationInput.setText("25");
        root.addView(durationInput);

        Button apps = button("Engellenecek Uygulamaları Seç");
        Button start = button("Çalışmayı Başlat");
        Button stop = button("Seansı Bitir");
        Button accessibility = button("Engelleme İznini Aç");

        statsText = new TextView(this);
        statsText.setTextColor(Color.WHITE);
        statsText.setTextSize(16);
        statsText.setGravity(Gravity.CENTER);

        root.addView(apps);
        root.addView(start);
        root.addView(stop);
        root.addView(accessibility);
        root.addView(statsText);

        setContentView(root);

        apps.setOnClickListener(v -> showApps());
        start.setOnClickListener(v -> startStudy());
        stop.setOnClickListener(v -> stopStudy());

        accessibility.setOnClickListener(v ->
            startActivity(new Intent(
                Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        return b;
    }

    private void showApps() {
        names.clear();
        packages.clear();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();

        List<ResolveInfo> list =
            pm.queryIntentActivities(intent, 0);

        for (ResolveInfo info : list) {
            String pkg = info.activityInfo.packageName;

            if (pkg.equals(getPackageName())) continue;

            names.add(info.loadLabel(pm).toString());
            packages.add(pkg);
        }

        boolean[] checked = new boolean[packages.size()];

        for (int i = 0; i < packages.size(); i++) {
            checked[i] = selected.contains(packages.get(i));
        }

        new AlertDialog.Builder(this)
            .setTitle("Engellenecek uygulamalar")
            .setMultiChoiceItems(
                names.toArray(new String[0]),
                checked,
                (dialog, which, value) -> {
                    String pkg = packages.get(which);
                    if (value) selected.add(pkg);
                    else selected.remove(pkg);
                })
            .setPositiveButton("Kaydet", (d, w) -> {
                prefs.edit().putStringSet(
                    "selectedApps", new HashSet<>(selected)
                ).apply();

                Toast.makeText(this,
                    "Uygulamalar kaydedildi.",
                    Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("İptal", null)
            .show();
    }

    private void startStudy() {
        String value = durationInput.getText().toString().trim();

        if (value.isEmpty()) {
            Toast.makeText(this, "Süre gir.", Toast.LENGTH_SHORT).show();
            return;
        }

        int minutes;
        try {
            minutes = Integer.parseInt(value);
        } catch (Exception e) {
            return;
        }

        if (minutes < 1 || minutes > 240) {
            Toast.makeText(this,
                "1 ile 240 dakika arasında süre seç.",
                Toast.LENGTH_SHORT).show();
            return;
        }

        if (selected.isEmpty()) {
            Toast.makeText(this,
                "Önce engellenecek uygulamaları seç.",
                Toast.LENGTH_LONG).show();
            return;
        }

        if (timer != null) timer.cancel();

        long now = System.currentTimeMillis();
        long duration = minutes * 60 * 1000L;
        endTime = now + duration;

        prefs.edit()
            .putLong("focus_end", endTime)
            .putLong("session_start", now)
            .putBoolean("session_recorded", false)
            .apply();

        statusText.setText("ODAKLANMA ZAMANI");
        startCountdown(duration);
    }

    private void restoreTimer() {
        endTime = prefs.getLong("focus_end", 0);

        if (endTime > System.currentTimeMillis()) {
            startCountdown(endTime - System.currentTimeMillis());
        } else {
            endTime = 0;
            timerText.setText("00:00");
            statusText.setText("Yeni bir çalışma seansı başlat.");
        }
    }

    private void startCountdown(long duration) {
        if (timer != null) timer.cancel();

        timer = new CountDownTimer(duration, 1000) {
            public void onTick(long millis) {
                long min = millis / 60000;
                long sec = (millis % 60000) / 1000;
                timerText.setText(String.format(
                    Locale.getDefault(), "%02d:%02d", min, sec));
            }

            public void onFinish() {
                finishSession(true);
            }
        }.start();
    }

    private void stopStudy() {
        if (endTime == 0) return;
        finishSession(false);
    }

    private void finishSession(boolean completed) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }

        long start = prefs.getLong("session_start", 0);
        long end = System.currentTimeMillis();

        if (!prefs.getBoolean("session_recorded", false)) {
            long minutes = Math.max(0, (end - start) / 60000);

            if (minutes > 0) {
                String today = todayKey();
                int old = prefs.getInt(today + "_minutes", 0);
                int sessions = prefs.getInt(today + "_sessions", 0);

                prefs.edit()
                    .putInt(today + "_minutes", old + (int) minutes)
                    .putInt(today + "_sessions", sessions + 1)
                    .putBoolean("session_recorded", true)
                    .apply();
            }
        }

        prefs.edit().putLong("focus_end", 0).apply();
        endTime = 0;

        timerText.setText("00:00");
        statusText.setText(completed ?
            "Tebrikler! Seans tamamlandı." :
            "Seans sonlandırıldı.");

        updateStats();

        showNotification(
            "StudyLock",
            completed ? "Çalışma süren tamamlandı!" :
                        "Çalışma seansın sona erdi."
        );
    }

    private String todayKey() {
        return new SimpleDateFormat(
            "yyyyMMdd", Locale.getDefault()
        ).format(new Date());
    }

    private void updateStats() {
        String key = todayKey();
        int minutes = prefs.getInt(key + "_minutes", 0);
        int sessions = prefs.getInt(key + "_sessions", 0);

        statsText.setText(
            "\nBUGÜNKÜ ÇALIŞMAN\n" +
            "Toplam: " + minutes + " dakika\n" +
            "Seans sayısı: " + sessions
        );
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel =
                new NotificationChannel(
                    "studylock",
                    "StudyLock Bildirimleri",
                    NotificationManager.IMPORTANCE_DEFAULT
                );

            getSystemService(NotificationManager.class)
                .createNotificationChannel(channel);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(
                "android.permission.POST_NOTIFICATIONS"
            ) != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{"android.permission.POST_NOTIFICATIONS"},
                100
            );
        }
    }

    private void showNotification(String title, String message) {
        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26)
            builder = new Notification.Builder(this, "studylock");
        else
            builder = new Notification.Builder(this);

        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true);

        getSystemService(NotificationManager.class)
            .notify((int) System.currentTimeMillis(), builder.build());
    }

    private void scheduleDailyReport() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 21);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis())
            calendar.add(Calendar.DAY_OF_YEAR, 1);

        Intent intent = new Intent(this, DailyReportReceiver.class);

        PendingIntent pending = PendingIntent.getBroadcast(
            this, 21, intent,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarm =
            (AlarmManager) getSystemService(ALARM_SERVICE);

        alarm.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.getTimeInMillis(),
            AlarmManager.INTERVAL_DAY,
            pending
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
