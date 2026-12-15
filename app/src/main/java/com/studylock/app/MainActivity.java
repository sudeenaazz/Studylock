package com.studylock.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    public static final String PREFS = "StudyLockPrefs";
    public static final String END = "sessionEnd";
    public static final String START = "sessionStart";
    public static final String SELECTED = "selectedApps";

    SharedPreferences prefs;
    LinearLayout root, appList;
    EditText duration;
    TextView timer, analysis;
    Handler handler = new Handler();
    Runnable ticker;

    int dark = 0xFF101126;
    int panel = 0xFF1E203F;
    int purple = 0xFF8963FF;
    int cyan = 0xFF4AD2FF;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        createChannel();
        requestNotificationPermission();
        createScreen();
    }

    int dp(int n) {
        return (int)(n * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(16));
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    void addSpace(int height) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(
            1, dp(height)));
    }

    void heading(String value) {
        TextView t = text(value, 16, cyan);
        t.setTypeface(null, Typeface.BOLD);
        root.addView(t);
        addSpace(8);
    }

    Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(shape(purple));
        return b;
    }

    void createScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(dark);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(25), dp(20), dp(30));
        scroll.addView(root);

        TextView logo = text("◈ STUDYLOCK", 29, cyan);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo);

        TextView sub = text(
            "Odaklan. Süreni yönet.", 14, 0xFFB9B9D3);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        addSpace(25);
        heading("ÇALIŞMA SÜRESİ");

        duration = new EditText(this);
        duration.setSingleLine(true);
        duration.setInputType(2);
        duration.setHint("Dakika (1-1440)");
        duration.setTextColor(Color.WHITE);
        duration.setHintTextColor(0xFFB9B9D3);
        duration.setPadding(dp(14), 0, dp(14), 0);
        duration.setBackground(shape(panel));
        duration.setText(String.valueOf(
            prefs.getInt("duration", 45)));

        root.addView(duration,
            new LinearLayout.LayoutParams(-1, dp(52)));

        addSpace(12);

        timer = text("00:00:00", 30, Color.WHITE);
        timer.setGravity(Gravity.CENTER);
        timer.setTypeface(null, Typeface.BOLD);
        root.addView(timer);
        updateTimer();

        addSpace(24);
        heading("ENGELLENECEK UYGULAMALAR");

        TextView info = text(
            "Sadece işaretlediğin uygulamalar engellenir.",
            13, 0xFFB9B9D3);
        root.addView(info);

        appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        appList.setPadding(dp(12), dp(8), dp(12), dp(8));
        appList.setBackground(shape(panel));

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, dp(270));
        lp.topMargin = dp(10);
        root.addView(appList, lp);

        loadApps();

        Button start = button("ÇALIŞMAYI BAŞLAT");
        LinearLayout.LayoutParams bp =
            new LinearLayout.LayoutParams(-1, dp(54));
        bp.topMargin = dp(18);
        root.addView(start, bp);
        start.setOnClickListener(v -> startStudy());

        Button stop = button("ÇALIŞMAYI BİTİR");
        LinearLayout.LayoutParams sp =
            new LinearLayout.LayoutParams(-1, dp(50));
        sp.topMargin = dp(10);
        root.addView(stop, sp);
        stop.setOnClickListener(v -> stopStudy());

        addSpace(25);
        heading("GÜNLÜK ANALİZ");

        analysis = text("", 15, Color.WHITE);
        analysis.setPadding(dp(14), dp(15), dp(14), dp(15));
        analysis.setBackground(shape(panel));
        root.addView(analysis);
        updateAnalysis();

        addSpace(15);

        Button access = button("ENGELLEYİCİYİ ETKİNLEŞTİR");
        root.addView(access);
        access.setOnClickListener(v ->
            startActivity(new Intent(
                Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        setContentView(scroll);
    }

    void loadApps() {
        appList.removeAllViews();

        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> apps =
            pm.queryIntentActivities(query, 0);

        Collections.sort(apps, (a, b) ->
            a.loadLabel(pm).toString().compareToIgnoreCase(
                b.loadLabel(pm).toString()));

        Set<String> selected =
            prefs.getStringSet(SELECTED, new HashSet<>());

        for (ResolveInfo info : apps) {
            String pkg = info.activityInfo.packageName;

            if (pkg.equals(getPackageName())) continue;

            CheckBox cb = new CheckBox(this);
            cb.setText(info.loadLabel(pm));
            cb.setTextColor(Color.WHITE);
            cb.setTextSize(14);
            cb.setTag(pkg);
            cb.setChecked(selected.contains(pkg));

            cb.setButtonTintList(
                android.content.res.ColorStateList.valueOf(purple));

            appList.addView(cb);
        }
    }

    void saveSelectedApps() {
        Set<String> selected = new HashSet<>();

        for (int i = 0; i < appList.getChildCount(); i++) {
            View v = appList.getChildAt(i);

            if (v instanceof CheckBox) {
                CheckBox cb = (CheckBox)v;
                if (cb.isChecked()) {
                    selected.add((String)cb.getTag());
                }
            }
        }

        prefs.edit().putStringSet(SELECTED, selected).apply();
    }

    void startStudy() {
        int minutes;

        try {
            minutes = Integer.parseInt(
                duration.getText().toString().trim());
        } catch (Exception e) {
            Toast.makeText(this,
                "Geçerli bir süre gir.",
                Toast.LENGTH_SHORT).show();
            return;
        }

        if (minutes < 1 || minutes > 1440) {
            Toast.makeText(this,
                "Süre 1-1440 dakika arasında olmalı.",
                Toast.LENGTH_SHORT).show();
            return;
        }

        saveSelectedApps();

        Set<String> selected =
            prefs.getStringSet(SELECTED, new HashSet<>());

        if (selected.isEmpty()) {
            Toast.makeText(this,
                "En az bir uygulama seçmelisin.",
                Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isAccessibilityEnabled()) {
            new AlertDialog.Builder(this)
                .setTitle("Engelleyici gerekli")
                .setMessage("StudyLock uygulama engelleyicisini açmak için Erişilebilirlik ayarlarına git.")
                .setPositiveButton("Ayarlara git",
                    (d, w) -> startActivity(new Intent(
                        Settings.ACTION_ACCESSIBILITY_SETTINGS)))
                .setNegativeButton("İptal", null)
                .show();
            return;
        }

        long now = System.currentTimeMillis();
        long end = now + minutes * 60000L;

        prefs.edit()
            .putLong(START, now)
            .putLong(END, end)
            .putInt("duration", minutes)
            .apply();

        scheduleEnd(end);
        showNotification(
            "StudyLock başladı",
            "Odak süren başladı. Başarılar!");

        updateTimer();
        Toast.makeText(this,
            "Çalışma başladı!",
            Toast.LENGTH_SHORT).show();
    }

    void stopStudy() {
        long start = prefs.getLong(START, 0);
        long end = prefs.getLong(END, 0);

        if (end > System.currentTimeMillis() && start > 0) {
            int elapsed = (int)(
                (System.currentTimeMillis() - start) / 60000L);
            saveStats(Math.max(0, elapsed));
        }

        prefs.edit()
            .putLong(START, 0)
            .putLong(END, 0)
            .apply();

        cancelAlarm();
        updateTimer();
        updateAnalysis();

        Toast.makeText(this,
            "Çalışma sona erdi.",
            Toast.LENGTH_SHORT).show();
    }

    void updateTimer() {
        if (ticker != null) handler.removeCallbacks(ticker);

        ticker = new Runnable() {
            @Override
            public void run() {
                long end = prefs.getLong(END, 0);
                long remaining = Math.max(
                    0, end - System.currentTimeMillis());

                long seconds = remaining / 1000;
                long h = seconds / 3600;
                long m = (seconds % 3600) / 60;
                long s = seconds % 60;

                if (timer != null) {
                    timer.setText(String.format(
                        Locale.getDefault(),
                        "%02d:%02d:%02d", h, m, s));
                }

                if (end > 0 && remaining == 0) {
                    updateAnalysis();
                }

                handler.postDelayed(this, 1000);
            }
        };

        handler.post(ticker);
    }

    void scheduleEnd(long end) {
        Intent i = new Intent(this, SessionEndReceiver.class);

        PendingIntent pi = PendingIntent.getBroadcast(
            this, 100, i,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE);

        AlarmManager am = (AlarmManager)
            getSystemService(ALARM_SERVICE);

        if (am != null) {
            am.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, end, pi);
        }
    }

    void cancelAlarm() {
        Intent i = new Intent(this, SessionEndReceiver.class);

        PendingIntent pi = PendingIntent.getBroadcast(
            this, 100, i,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE);

        AlarmManager am = (AlarmManager)
            getSystemService(ALARM_SERVICE);

        if (am != null) am.cancel(pi);
    }

    void saveStats(int minutes) {
        String today = new java.text.SimpleDateFormat(
            "yyyyMMdd", Locale.US).format(new Date());

        boolean same = today.equals(
            prefs.getString("statsDay", ""));

        int sessions = same ?
            prefs.getInt("sessions", 0) : 0;

        int total = same ?
            prefs.getInt("totalMinutes", 0) : 0;

        prefs.edit()
            .putString("statsDay", today)
            .putInt("sessions", sessions + 1)
            .putInt("totalMinutes", total + minutes)
            .apply();
    }

    void updateAnalysis() {
        if (analysis == null) return;

        String today = new java.text.SimpleDateFormat(
            "yyyyMMdd", Locale.US).format(new Date());

        boolean same = today.equals(
            prefs.getString("statsDay", ""));

        int sessions = same ?
            prefs.getInt("sessions", 0) : 0;

        int minutes = same ?
            prefs.getInt("totalMinutes", 0) : 0;

        analysis.setText(
            "Tamamlanan oturum: " + sessions +
            "\nToplam odak süresi: " + minutes + " dakika");
    }

    boolean isAccessibilityEnabled() {
        String services = Settings.Secure.getString(
            getContentResolver(),
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);

        return services != null &&
            services.contains(getPackageName() + "/" +
                AppBlockAccessibilityService.class.getName());
    }

    void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel =
                new NotificationChannel(
                    "studylock",
                    "StudyLock bildirimleri",
                    NotificationManager.IMPORTANCE_DEFAULT);

            getSystemService(NotificationManager.class)
                .createNotificationChannel(channel);
        }
    }

    void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(
                "android.permission.POST_NOTIFICATIONS") !=
                PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{
                    "android.permission.POST_NOTIFICATIONS"
                }, 10);
        }
    }

    void showNotification(String title, String message) {
        android.app.Notification notification =
            new android.app.Notification.Builder(
                this, "studylock")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .build();

        NotificationManager nm =
            (NotificationManager)getSystemService(
                NOTIFICATION_SERVICE);

        if (nm != null) nm.notify(1, notification);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (prefs != null) {
            if (timer != null) updateTimer();
            if (analysis != null) updateAnalysis();
        }
    }

    @Override
    protected void onDestroy() {
        if (ticker != null) handler.removeCallbacks(ticker);
        super.onDestroy();
    }
            }
