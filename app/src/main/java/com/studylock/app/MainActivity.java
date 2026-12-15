
package com.studylock.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import android.text.*;

import java.util.*;

public class MainActivity extends Activity {

    public static final String PREFS = "StudyLockPrefs";
    public static final String END = "sessionEnd";
    public static final String START = "sessionStart";
    public static final String SELECTED = "selectedApps";

    SharedPreferences prefs;

    LinearLayout root, appList;
    EditText duration, search;
    TextView timer, analysis, appCount;
    TextView statusText;

    Handler handler = new Handler();
    Runnable ticker;

    ArrayList<ResolveInfo> allApps = new ArrayList<>();
    HashMap<String, CheckBox> appChecks = new HashMap<>();

    final int BG = 0xFFFFF7FA;
    final int WHITE = 0xFFFFFFFF;
    final int PINK = 0xFFF4A8C4;
    final int DARK_PINK = 0xFFD96D99;
    final int LIGHT_PINK = 0xFFFFE8F0;
    final int TEXT = 0xFF593C4A;
    final int MUTED = 0xFFAA8998;
    final int BORDER = 0xFFF5DCE6;

    int dp(int n) {
        return (int)(n * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    GradientDrawable borderShape(int color, int stroke) {
        GradientDrawable d = shape(color, 20);
        d.setStroke(dp(1), stroke);
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    void space(int height) {
        View v = new View(this);
        root.addView(v,
            new LinearLayout.LayoutParams(1, dp(height)));
    }

    TextView heading(String value) {
        TextView t = text(value, 17, TEXT);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(17), dp(17), dp(17), dp(17));
        box.setBackground(borderShape(WHITE, BORDER));
        return box;
    }

    Button button(String value, int color) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(shape(color, 18));
        b.setElevation(dp(2));
        return b;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        if (Build.VERSION.SDK_INT >= 23) {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            );
        }

        createChannel();
        requestNotificationPermission();
        createScreen();
    }

    void createScreen() {

        ScrollView mainScroll = new ScrollView(this);
        mainScroll.setBackgroundColor(BG);
        mainScroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(30));

        mainScroll.addView(root);

        // LOGO VE BAŞLIK

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER);
        header.setOrientation(LinearLayout.VERTICAL);

        ImageView logo = new ImageView(this);

        try {
            logo.setImageResource(R.drawable.ic_studylock_logo);
        } catch (Exception e) {
            logo.setImageResource(
                android.R.drawable.ic_lock_idle_lock);
        }

        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        header.addView(logo,
            new LinearLayout.LayoutParams(dp(75), dp(75)));

        TextView title = text("StudyLock", 29, DARK_PINK);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        header.addView(title);

        TextView subtitle = text(
            "Odaklan • Çalış • Başar ✨", 14, MUTED);
        subtitle.setGravity(Gravity.CENTER);
        header.addView(subtitle);

        root.addView(header);

        space(22);

        // ÇALIŞMA KARTI

        LinearLayout studyCard = card();
        studyCard.setBackground(shape(LIGHT_PINK, 25));

        TextView studyTitle = text(
            "♡  ÇALIŞMA ZAMANI", 16, DARK_PINK);
        studyTitle.setTypeface(null, Typeface.BOLD);
        studyTitle.setGravity(Gravity.CENTER);

        studyCard.addView(studyTitle);

        TextView timerLabel = text(
            "Kendine ve hedeflerine odaklan", 13, MUTED);
        timerLabel.setGravity(Gravity.CENTER);
        timerLabel.setPadding(0, dp(8), 0, dp(12));
        studyCard.addView(timerLabel);

        timer = text("00:00:00", 38, TEXT);
        timer.setTypeface(null, Typeface.BOLD);
        timer.setGravity(Gravity.CENTER);
        studyCard.addView(timer);

        statusText = text(
            "Yeni bir odak seansına hazır mısın?", 12, MUTED);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, dp(8), 0, dp(15));
        studyCard.addView(statusText);

        TextView durationLabel = text(
            "Çalışma süresi (dakika)", 13, TEXT);
        durationLabel.setTypeface(null, Typeface.BOLD);
        studyCard.addView(durationLabel);

        duration = new EditText(this);
        duration.setSingleLine(true);
        duration.setInputType(2);
        duration.setHint("Örn. 45");
        duration.setTextColor(TEXT);
        duration.setHintTextColor(MUTED);
        duration.setTextSize(16);
        duration.setGravity(Gravity.CENTER);
        duration.setBackground(borderShape(WHITE, BORDER));
        duration.setText(String.valueOf(
            prefs.getInt("duration", 45)));

        LinearLayout.LayoutParams durationParams =
            new LinearLayout.LayoutParams(-1, dp(48));
        durationParams.topMargin = dp(7);

        studyCard.addView(duration, durationParams);

        Button start = button("♡  ÇALIŞMAYI BAŞLAT", DARK_PINK);

        LinearLayout.LayoutParams startParams =
            new LinearLayout.LayoutParams(-1, dp(53));
        startParams.topMargin = dp(14);

        studyCard.addView(start, startParams);
        start.setOnClickListener(v -> startStudy());

        Button stop = button("ÇALIŞMAYI BİTİR", 0xFFE9B6C9);

        LinearLayout.LayoutParams stopParams =
            new LinearLayout.LayoutParams(-1, dp(48));
        stopParams.topMargin = dp(9);

        studyCard.addView(stop, stopParams);
        stop.setOnClickListener(v -> stopStudy());

        root.addView(studyCard,
            new LinearLayout.LayoutParams(-1, -2));

        updateTimer();

        space(23);

        // UYGULAMA SEÇİMİ

        root.addView(heading("Uygulama Seçimi ♡"));

        TextView appInfo = text(
            "Çalışma sırasında yalnızca izin verdiğin uygulamalar açık kalır.",
            13, MUTED);
        appInfo.setPadding(0, dp(6), 0, dp(12));
        root.addView(appInfo);

        LinearLayout appsCard = card();

        TextView searchTitle = text(
            "Uygulamalarını seç", 15, TEXT);
        searchTitle.setTypeface(null, Typeface.BOLD);
        appsCard.addView(searchTitle);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("⌕  Uygulama ara...");
        search.setTextColor(TEXT);
        search.setHintTextColor(MUTED);
        search.setPadding(dp(13), 0, dp(13), 0);
        search.setBackground(borderShape(BG, BORDER));

        LinearLayout.LayoutParams searchParams =
            new LinearLayout.LayoutParams(-1, dp(46));
        searchParams.topMargin = dp(12);

        appsCard.addView(search, searchParams);

        appCount = text(
            "Uygulamalar yükleniyor...", 12, DARK_PINK);
        appCount.setPadding(0, dp(12), 0, dp(8));
        appsCard.addView(appCount);

        ScrollView appScroll = new ScrollView(this);
        appScroll.setBackground(shape(BG, 15));
        appScroll.setFillViewport(false);
        appScroll.setVerticalScrollBarEnabled(true);
        appScroll.setNestedScrollingEnabled(false);

        appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        appList.setPadding(dp(8), dp(8), dp(8), dp(8));

        appScroll.addView(appList);

        appsCard.addView(appScroll,
            new LinearLayout.LayoutParams(-1, dp(290)));

        root.addView(appsCard);

        loadApps();

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(
                CharSequence s, int st, int c, int a) {}

            public void onTextChanged(
                CharSequence s, int st, int before, int count) {
                filterApps(s.toString());
            }

            public void afterTextChanged(Editable e) {}
        });

        space(23);

        // GÜNLÜK İSTATİSTİK

        root.addView(heading("Günlük İstatistik ✨"));
        space(10);

        LinearLayout statsCard = card();
        statsCard.setBackground(shape(WHITE, 22));

        TextView statsIcon = text("♡", 27, DARK_PINK);
        statsIcon.setGravity(Gravity.CENTER);
        statsCard.addView(statsIcon);

        analysis = text("", 15, TEXT);
        analysis.setGravity(Gravity.CENTER);
        analysis.setPadding(dp(8), dp(10), dp(8), dp(10));
        statsCard.addView(analysis);

        TextView motivation = text(
            "Daha odaklı bir sen mümkün! 🌸", 13, DARK_PINK);
        motivation.setGravity(Gravity.CENTER);
        motivation.setPadding(0, dp(8), 0, dp(3));
        statsCard.addView(motivation);

        root.addView(statsCard);
        updateAnalysis();

        space(20);

        // AYARLAR

        Button access = button(
            "⚙  ENGELLEYİCİ AYARLARI", PINK);

        root.addView(access,
            new LinearLayout.LayoutParams(-1, dp(50)));

        access.setOnClickListener(v -> {
            saveSelectedApps();
            startActivity(new Intent(
                Settings.ACTION_ACCESSIBILITY_SETTINGS));
        });

        space(12);

        TextView footer = text(
            "StudyLock ile küçük adımlar, büyük başarılar. ♡",
            12, MUTED);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);

        setContentView(mainScroll);
    }

    void loadApps() {

        appList.removeAllViews();
        allApps.clear();
        appChecks.clear();

        PackageManager pm = getPackageManager();

        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> results =
            pm.queryIntentActivities(query, 0);

        HashMap<String, ResolveInfo> unique =
            new HashMap<>();

        for (ResolveInfo info : results) {
            if (info.activityInfo == null) continue;

            String pkg = info.activityInfo.packageName;

            if (!pkg.equals(getPackageName())) {
                unique.put(pkg, info);
            }
        }

        allApps.addAll(unique.values());

        Collections.sort(allApps, (a, b) ->
            a.loadLabel(pm).toString().compareToIgnoreCase(
                b.loadLabel(pm).toString()));

        Set<String> selected = new HashSet<>(
            prefs.getStringSet(SELECTED, new HashSet<>()));

        for (ResolveInfo info : allApps) {

            String pkg = info.activityInfo.packageName;

            CheckBox cb = new CheckBox(this);
            cb.setText(info.loadLabel(pm));
            cb.setTextColor(TEXT);
            cb.setTextSize(14);
            cb.setTag(pkg);
            cb.setMinHeight(dp(48));
            cb.setChecked(selected.contains(pkg));
            cb.setButtonTintList(
                ColorStateList.valueOf(DARK_PINK));

            appChecks.put(pkg, cb);

            cb.setOnCheckedChangeListener((button, checked) -> {
                saveSelectedApps();
                updateAppCount();
            });
        }

        filterApps("");
        updateAppCount();
    }

    void filterApps(String query) {

        String q = query.toLowerCase(Locale.ROOT);
        appList.removeAllViews();

        PackageManager pm = getPackageManager();
        int found = 0;

        for (ResolveInfo info : allApps) {

            String label = info.loadLabel(pm).toString();

            if (!label.toLowerCase(Locale.ROOT).contains(q)) {
                continue;
            }

            String pkg = info.activityInfo.packageName;
            CheckBox cb = appChecks.get(pkg);

            if (cb == null) continue;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(5), dp(3), dp(5), dp(3));

            ImageView icon = new ImageView(this);

            try {
                icon.setImageDrawable(info.loadIcon(pm));
            } catch (Exception e) {
                icon.setImageResource(
                    android.R.drawable.sym_def_app_icon);
            }

            row.addView(icon,
                new LinearLayout.LayoutParams(dp(34), dp(34)));

            if (cb.getParent() != null) {
                ((android.view.ViewGroup)cb.getParent())
                    .removeView(cb);
            }

            row.addView(cb,
                new LinearLayout.LayoutParams(0, dp(48), 1));

            appList.addView(row);
            found++;
        }

        if (found == 0) {
            TextView empty = text(
                "Uygulama bulunamadı.", 14, MUTED);
            empty.setPadding(dp(10), dp(15), dp(10), dp(15));
            appList.addView(empty);
        }
    }

    void updateAppCount() {

        int selected = 0;

        for (CheckBox cb : appChecks.values()) {
            if (cb.isChecked()) selected++;
        }

        if (appCount != null) {
            appCount.setText(
                "Toplam: " + allApps.size() +
                "     İzin verilen: " + selected);
        }
    }

    void saveSelectedApps() {

        Set<String> selected = new HashSet<>();

        for (Map.Entry<String, CheckBox> entry :
            appChecks.entrySet()) {

            if (entry.getValue().isChecked()) {
                selected.add(entry.getKey());
            }
        }

        prefs.edit()
            .putStringSet(SELECTED, selected)
            .apply();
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

        Set<String> selected = new HashSet<>(
            prefs.getStringSet(SELECTED, new HashSet<>()));

        if (selected.isEmpty()) {
            Toast.makeText(this,
                "En az bir uygulamaya izin vermelisin.",
                Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isAccessibilityEnabled()) {

            new AlertDialog.Builder(this)
                .setTitle("Engelleyici gerekli")
                .setMessage(
                    "StudyLock engelleyicisini etkinleştirmelisin.")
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
            "Çalışma başladı! 🌸",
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

        if (ticker != null) {
            handler.removeCallbacks(ticker);
        }

        ticker = new Runnable() {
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

                if (statusText != null) {
                    if (end > System.currentTimeMillis()) {
                        statusText.setText(
                            "Odaklanma zamanı! 🌸");
                    } else {
                        statusText.setText(
                            "Yeni bir odak seansına hazır mısın?");
                    }
                }

                // Oturum bitince istatistik kaydını
                // SessionEndReceiver gerçekleştirir.
                // Böylece aynı oturum iki kez sayılmaz.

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

        AlarmManager am =
            (AlarmManager)getSystemService(ALARM_SERVICE);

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

        AlarmManager am =
            (AlarmManager)getSystemService(ALARM_SERVICE);

        if (am != null) am.cancel(pi);
    }

    void saveStats(int minutes) {

        String today = new java.text.SimpleDateFormat(
            "yyyyMMdd", Locale.US).format(new Date());

        boolean same = today.equals(
            prefs.getString("statsDay", ""));

        int sessions = same ? prefs.getInt("sessions", 0) : 0;
        int total = same ? prefs.getInt("totalMinutes", 0) : 0;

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

        int sessions = same ? prefs.getInt("sessions", 0) : 0;
        int minutes = same ? prefs.getInt("totalMinutes", 0) : 0;

        analysis.setText(
            "Tamamlanan oturum: " + sessions +
            "\nToplam odak süresi: " + minutes + " dakika");
    }

    boolean isAccessibilityEnabled() {

        String services = Settings.Secure.getString(
            getContentResolver(),
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);

        return services != null &&
            services.contains(
                getPackageName() + "/" +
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
                new String[]{"android.permission.POST_NOTIFICATIONS"},
                10);
        }
    }

    void showNotification(String title, String message) {

        android.app.Notification notification;

        if (Build.VERSION.SDK_INT >= 26) {

            notification =
                new android.app.Notification.Builder(
                    this, "studylock")
                    .setSmallIcon(
                        android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setAutoCancel(true)
                    .build();

        } else {

            notification =
                new android.app.Notification.Builder(this)
                    .setSmallIcon(
                        android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setAutoCancel(true)
                    .build();
        }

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

        if (ticker != null) {
            handler.removeCallbacks(ticker);
        }

        super.onDestroy();
    }
}
