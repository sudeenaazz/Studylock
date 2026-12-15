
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
import android.view.inputmethod.InputMethodManager;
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

    Handler handler = new Handler();
    Runnable ticker;

    ArrayList<ResolveInfo> allApps = new ArrayList<>();
    HashMap<String, CheckBox> appChecks = new HashMap<>();

    int dark = 0xFF101126;
    int panel = 0xFF1E203F;
    int purple = 0xFF8963FF;
    int cyan = 0xFF4AD2FF;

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

    void space(int h) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(1, dp(h)));
    }

    void heading(String value) {
        TextView t = text(value, 16, cyan);
        t.setTypeface(null, Typeface.BOLD);
        root.addView(t);
        space(8);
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

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        createChannel();
        requestNotificationPermission();
        createScreen();
    }

    void createScreen() {

        ScrollView mainScroll = new ScrollView(this);
        mainScroll.setBackgroundColor(dark);
        mainScroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(25), dp(20), dp(30));

        mainScroll.addView(root);

        TextView logo = text("◈ STUDYLOCK", 29, cyan);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo);

        TextView sub = text(
            "Odaklan. Süreni yönet.", 14, 0xFFB9B9D3);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        space(25);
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

        space(12);

        timer = text("00:00:00", 30, Color.WHITE);
        timer.setGravity(Gravity.CENTER);
        timer.setTypeface(null, Typeface.BOLD);
        root.addView(timer);

        updateTimer();

        space(24);
        heading("İZİN VERİLEN UYGULAMALAR");

        TextView info = text(
            "Sadece seçtiğin uygulamalar kullanılabilir.",
            13, 0xFFB9B9D3);
        root.addView(info);

        space(10);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Uygulama ara...");
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(0xFFB9B9D3);
        search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackground(shape(panel));

        root.addView(search,
            new LinearLayout.LayoutParams(-1, dp(48)));

        appCount = text("Uygulamalar yükleniyor...", 13, cyan);
        appCount.setPadding(0, dp(10), 0, dp(10));
        root.addView(appCount);

        ScrollView appScroll = new ScrollView(this);
        appScroll.setBackground(shape(panel));
        appScroll.setFillViewport(false);
        appScroll.setVerticalScrollBarEnabled(true);
        appScroll.setNestedScrollingEnabled(false);

        appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        appList.setPadding(dp(12), dp(8), dp(12), dp(8));

        appScroll.addView(appList);

        root.addView(appScroll,
            new LinearLayout.LayoutParams(-1, dp(350)));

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

        space(25);
        heading("GÜNLÜK ANALİZ");

        analysis = text("", 15, Color.WHITE);
        analysis.setPadding(dp(14), dp(15), dp(14), dp(15));
        analysis.setBackground(shape(panel));

        root.addView(analysis);
        updateAnalysis();

        space(15);

        Button access = button("ENGELLEYİCİYİ ETKİNLEŞTİR");
        root.addView(access);

        access.setOnClickListener(v -> {
            saveSelectedApps();
            startActivity(new Intent(
                Settings.ACTION_ACCESSIBILITY_SETTINGS));
        });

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

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(5), dp(4), dp(5), dp(4));

            ImageView icon = new ImageView(this);

            try {
                icon.setImageDrawable(info.loadIcon(pm));
            } catch (Exception e) {
                icon.setImageResource(
                    android.R.drawable.sym_def_app_icon);
            }

            row.addView(icon,
                new LinearLayout.LayoutParams(dp(38), dp(38)));

            CheckBox cb = new CheckBox(this);
            cb.setText(info.loadLabel(pm));
            cb.setTextColor(Color.WHITE);
            cb.setTextSize(14);
            cb.setTag(pkg);
            cb.setChecked(selected.contains(pkg));
            cb.setButtonTintList(
                ColorStateList.valueOf(purple));

            row.addView(cb,
                new LinearLayout.LayoutParams(0, dp(48), 1));

            cb.setOnCheckedChangeListener((button, checked) -> {
                saveSelectedApps();
                updateAppCount();
            });

            appChecks.put(pkg, cb);
            appList.addView(row);
        }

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

            if (cb != null) {

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(5), dp(4), dp(5), dp(4));

                ImageView icon = new ImageView(this);

                try {
                    icon.setImageDrawable(info.loadIcon(pm));
                } catch (Exception e) {
                    icon.setImageResource(
                        android.R.drawable.sym_def_app_icon);
                }

                row.addView(icon,
                    new LinearLayout.LayoutParams(dp(38), dp(38)));

                if (cb.getParent() != null) {
                    ((android.view.ViewGroup)cb.getParent())
                        .removeView(cb);
                }

                row.addView(cb,
                    new LinearLayout.LayoutParams(0, dp(48), 1));

                appList.addView(row);
                found++;
            }
        }

        if (found == 0) {
            TextView empty = text(
                "Uygulama bulunamadı.", 14, Color.WHITE);
            appList.addView(empty);
        }
    }

    void updateAppCount() {

        int selected = 0;

        for (CheckBox cb : appChecks.values()) {
            if (cb.isChecked()) selected++;
        }

        appCount.setText(
            "Bulunan: " + allApps.size() +
            " | İzin verilen: " + selected);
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

                if (end > 0 && remaining == 0) {
                    prefs.edit()
                        .putLong(START, 0)
                        .putLong(END, 0)
                        .apply();
                    saveStats((int)Math.max(0,
                        (end - prefs.getLong(START, end)) / 60000L));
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
