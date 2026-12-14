
package com.studylock.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

import java.util.*;

public class MainActivity extends Activity {

    private LinearLayout root, content;
    private TextView timerText, durationText, statsText;
    private ProgressRing ring;
    private CountDownTimer timer;

    private int duration = 25;
    private long endTime = 0;

    private SharedPreferences prefs;
    private Set<String> selected = new HashSet<>();

    private int purple = Color.rgb(105, 48, 255);
    private int blue = Color.rgb(40, 145, 255);
    private int white = Color.WHITE;
    private int background = Color.rgb(8, 8, 25);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("StudyLock", MODE_PRIVATE);

        selected.addAll(prefs.getStringSet(
            "selectedApps", new HashSet<>()));

        createLayout();
        showHome();
        restoreTimer();
    }

    private int dp(float value) {
        return (int)(value * getResources()
            .getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable gradient() {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{purple, blue}
        );
        d.setCornerRadius(dp(18));
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private void createLayout() {
        root = vertical();
        root.setBackgroundColor(background);

        content = vertical();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);

        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = horizontal();
        nav.setPadding(dp(10), dp(12), dp(10), dp(12));
        nav.setBackgroundColor(Color.rgb(13, 13, 38));

        nav.addView(navButton("⌂\nAna Sayfa", 0),
            new LinearLayout.LayoutParams(0, -2, 1));

        nav.addView(navButton("▥\nAnaliz", 1),
            new LinearLayout.LayoutParams(0, -2, 1));

        nav.addView(navButton("⚙\nAyarlar", 2),
            new LinearLayout.LayoutParams(0, -2, 1));

        root.addView(nav);
        setContentView(root);
    }

    private TextView navButton(String label, int page) {
        TextView t = text(label, 13, Color.LTGRAY);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(5), dp(5), dp(5), dp(5));

        t.setOnClickListener(v -> {
            if (page == 0) showHome();
            if (page == 1) showAnalysis();
            if (page == 2) showSettings();
        });

        return t;
    }

    private LinearLayout card() {
        LinearLayout c = vertical();
        c.setPadding(dp(17), dp(17), dp(17), dp(17));
        c.setBackground(shape(Color.rgb(24, 20, 65), 20));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(10), 0, dp(10));
        content.addView(c, p);

        return c;
    }

    private void preparePage() {
        content.removeAllViews();
        content.setPadding(dp(20), dp(22), dp(20), dp(20));
    }

    private void showHome() {
        preparePage();

        LinearLayout header = horizontal();

        TextView title = text("StudyLock", 27, white);
        title.setTypeface(null, Typeface.BOLD);

        header.addView(title,
            new LinearLayout.LayoutParams(0, -2, 1));

        TextView settings = text("⚙", 27, blue);
        settings.setOnClickListener(v -> showSettings());
        header.addView(settings);

        content.addView(header);

        TextView subtitle = text(
            "Bugün kendin için bir adım at.",
            14, Color.LTGRAY
        );

        subtitle.setPadding(0, dp(7), 0, dp(12));
        content.addView(subtitle);

        FrameLayout timerFrame = new FrameLayout(this);

        ring = new ProgressRing(this);

        timerFrame.addView(ring,
            new FrameLayout.LayoutParams(
                dp(270), dp(270), Gravity.CENTER
            ));

        LinearLayout center = vertical();
        center.setGravity(Gravity.CENTER);

        timerText = text("25:00", 43, white);
        timerText.setTypeface(null, Typeface.BOLD);
        timerText.setGravity(Gravity.CENTER);

        TextView caption = text(
            "Odaklanma Zamanı", 14, Color.LTGRAY
        );
        caption.setGravity(Gravity.CENTER);

        center.addView(timerText);
        center.addView(caption);

        timerFrame.addView(center,
            new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));

        content.addView(timerFrame);

        LinearLayout durationCard = card();

        durationCard.addView(text(
            "Çalışma Süresi (dakika)", 14, white
        ));

        LinearLayout controls = horizontal();
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(0, dp(12), 0, 0);

        Button minus = button("−");
        durationText = text(duration + " dk", 23, white);
        durationText.setGravity(Gravity.CENTER);
        Button plus = button("+");

        controls.addView(minus,
            new LinearLayout.LayoutParams(dp(65), dp(48)));

        controls.addView(durationText,
            new LinearLayout.LayoutParams(0, -2, 1));

        controls.addView(plus,
            new LinearLayout.LayoutParams(dp(65), dp(48)));

        durationCard.addView(controls);

        minus.setOnClickListener(v -> changeDuration(-5));
        plus.setOnClickListener(v -> changeDuration(5));

        LinearLayout stats = card();

        stats.addView(text(
            "▥ Bugünkü İstatistikler", 17, white
        ));

        statsText = text("", 15, Color.LTGRAY);
        statsText.setPadding(0, dp(12), 0, 0);

        stats.addView(statsText);
        updateStats();

        Button apps = button("Uygulamalarımı Seç");
        apps.setOnClickListener(v -> showApps());
        content.addView(apps);

        Button start = button("ÇALIŞMAYI BAŞLAT");
        start.setBackground(gradient());
        start.setTextColor(white);
        start.setOnClickListener(v -> startStudy());
        content.addView(start);

        Button stop = button("Seansı Bitir");
        stop.setOnClickListener(v -> stopStudy());
        content.addView(stop);
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(white);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setBackground(shape(Color.rgb(53, 38, 130), 16));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(52));

        p.setMargins(0, dp(7), 0, dp(7));
        b.setLayoutParams(p);

        return b;
    }

    private void changeDuration(int amount) {
        if (endTime > System.currentTimeMillis()) {
            Toast.makeText(this,
                "Aktif seans sırasında süre değiştirilemez.",
                Toast.LENGTH_SHORT).show();
            return;
        }

        duration = Math.max(5, Math.min(240, duration + amount));

        if (durationText != null)
            durationText.setText(duration + " dk");

        if (timerText != null)
            timerText.setText(String.format(
                Locale.getDefault(), "%02d:00", duration
            ));
    }

    private void startStudy() {
        if (selected.isEmpty()) {
            Toast.makeText(this,
                "Önce uygulama seçmelisin.",
                Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isAccessibilityEnabled()) {
            new AlertDialog.Builder(this)
                .setTitle("İzin gerekli")
                .setMessage("Uygulama kısıtlaması için StudyLock erişilebilirlik iznini açmalısın.")
                .setPositiveButton("Ayarlara git", (d, w) ->
                    startActivity(new Intent(
                        Settings.ACTION_ACCESSIBILITY_SETTINGS
                    )))
                .setNegativeButton("İptal", null)
                .show();
            return;
        }

        long now = System.currentTimeMillis();
        long time = duration * 60000L;

        endTime = now + time;

        prefs.edit()
            .putLong("focus_end", endTime)
            .putLong("session_start", now)
            .putBoolean("session_recorded", false)
            .putBoolean("is_studying", true)
            .apply();

        startCountdown(time);
    }

    private boolean isAccessibilityEnabled() {
        int enabled = 0;

        try {
            enabled = Settings.Secure.getInt(
                getContentResolver(),
                Settings.Secure.ACCESSIBILITY_ENABLED
            );
        } catch (Settings.SettingNotFoundException e) {
            return false;
        }

        return enabled == 1;
    }

    private void startCountdown(long time) {
        if (timer != null) timer.cancel();

        timer = new CountDownTimer(time, 1000) {

            @Override
            public void onTick(long millis) {
                long m = millis / 60000;
                long s = (millis % 60000) / 1000;

                if (timerText != null)
                    timerText.setText(String.format(
                        Locale.getDefault(), "%02d:%02d", m, s
                    ));

                if (ring != null)
                    ring.setProgress(
                        (float) millis / (duration * 60000f)
                    );
            }

            @Override
            public void onFinish() {
                finishStudy(true);
            }
        }.start();
    }

    private void restoreTimer() {
        long end = prefs.getLong("focus_end", 0);
        long remaining = end - System.currentTimeMillis();

        if (remaining > 0 &&
            prefs.getBoolean("is_studying", false)) {

            endTime = end;
            duration = Math.max(5,
                (int)Math.ceil(remaining / 60000.0));

            startCountdown(remaining);

        } else {
            prefs.edit()
                .putBoolean("is_studying", false)
                .putLong("focus_end", 0)
                .apply();

            endTime = 0;
        }
    }

    private void stopStudy() {
        if (endTime == 0) return;
        finishStudy(false);
    }

    private void finishStudy(boolean completed) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }

        long start = prefs.getLong("session_start", 0);

        long minutes = Math.max(0,
            (System.currentTimeMillis() - start) / 60000);

        if (!prefs.getBoolean("session_recorded", false)) {
            String key = todayKey();

            prefs.edit()
                .putInt(key + "_minutes",
                    prefs.getInt(key + "_minutes", 0) + (int)minutes)
                .putInt(key + "_sessions",
                    prefs.getInt(key + "_sessions", 0) + 1)
                .putBoolean("session_recorded", true)
                .apply();
        }

        prefs.edit()
            .putLong("focus_end", 0)
            .putBoolean("is_studying", false)
            .apply();

        endTime = 0;

        if (timerText != null)
            timerText.setText("00:00");

        if (ring != null)
            ring.setProgress(0);

        updateStats();

        new AlertDialog.Builder(this)
            .setTitle(completed ? "Tebrikler! 🎉" : "Seans bitti")
            .setMessage(completed ?
                "Çalışma süreni tamamladın. Harika iş!" :
                "Çalışma seansın sonlandırıldı.")
            .setPositiveButton("Tamam", null)
            .show();
    }

    private String todayKey() {
        return new java.text.SimpleDateFormat(
            "yyyyMMdd", Locale.getDefault()
        ).format(new Date());
    }

    private void updateStats() {
        if (statsText == null) return;

        int minutes = prefs.getInt(todayKey() + "_minutes", 0);
        int sessions = prefs.getInt(todayKey() + "_sessions", 0);

        statsText.setText(
            "Toplam çalışma: " + minutes + " dk\n" +
            "Tamamlanan seans: " + sessions
        );
    }

    private void showApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();

        List<ResolveInfo> list =
            pm.queryIntentActivities(intent, 0);

        List<String> names = new ArrayList<>();
        List<String> pkgs = new ArrayList<>();

        for (ResolveInfo info : list) {
            String pkg = info.activityInfo.packageName;

            if (pkg.equals(getPackageName())) continue;

            names.add(info.loadLabel(pm).toString());
            pkgs.add(pkg);
        }

        boolean[] checked = new boolean[pkgs.size()];

        for (int i = 0; i < pkgs.size(); i++)
            checked[i] = selected.contains(pkgs.get(i));

        new AlertDialog.Builder(this)
            .setTitle("Engellenecek uygulamalar")
            .setMultiChoiceItems(
                names.toArray(new String[0]),
                checked,
                (d, which, value) -> {
                    if (value) selected.add(pkgs.get(which));
                    else selected.remove(pkgs.get(which));
                })
            .setPositiveButton("Seçimleri Kaydet", (d, w) -> {
                prefs.edit().putStringSet(
                    "selectedApps", new HashSet<>(selected)
                ).apply();
            })
            .setNegativeButton("İptal", null)
            .show();
    }

    private void showAnalysis() {
        preparePage();

        TextView title = text("Günlük Analiz", 27, white);
        title.setTypeface(null, Typeface.BOLD);
        content.addView(title);

        int minutes = prefs.getInt(todayKey() + "_minutes", 0);
        int sessions = prefs.getInt(todayKey() + "_sessions", 0);

        LinearLayout c = card();

        c.addView(text("🏆 Bugünkü Başarım", 19, white));
        c.addView(text(minutes + " dakika", 32, white));
        c.addView(text(
            sessions + " tamamlanan seans", 15, Color.LTGRAY
        ));

        LinearLayout advice = card();

        advice.addView(text("💡 Günlük Özet", 18, white));

        String message;

        if (minutes == 0) {
            message = "Bugün henüz çalışma kaydın yok. Küçük bir hedefle başlayabilirsin.";
        } else if (minutes < 60) {
            message = "Bugün " + minutes + " dakika çalıştın. Yarın yeni bir hedef belirleyebilirsin.";
        } else {
            message = "Bugün " + minutes + " dakika çalıştın. Emeğine sağlık!";
        }

        advice.addView(text(message, 15, Color.LTGRAY));
    }

    private void showSettings() {
        preparePage();

        TextView title = text("Ayarlar", 27, white);
        title.setTypeface(null, Typeface.BOLD);
        content.addView(title);

        Button accessibility = button("Erişilebilirlik İznini Aç");

        accessibility.setOnClickListener(v ->
            startActivity(new Intent(
                Settings.ACTION_ACCESSIBILITY_SETTINGS
            ))
        );

        content.addView(accessibility);

        Button apps = button("Engellenen Uygulamaları Düzenle");
        apps.setOnClickListener(v -> showApps());
        content.addView(apps);

        content.addView(text(
            "StudyLock • Odaklan. Başar.",
            14, Color.LTGRAY
        ));
    }

    public class ProgressRing extends View {

        private Paint paint = new Paint(3);
        private float progress = 1f;

        public ProgressRing(Context context) {
            super(context);
        }

        public void setProgress(float value) {
            progress = Math.max(0, Math.min(1, value));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = Math.min(cx, cy) - dp(17);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(13));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(Color.rgb(36, 30, 80));

            canvas.drawCircle(cx, cy, radius, paint);

            paint.setShader(new LinearGradient(
                0, 0, getWidth(), getHeight(),
                purple, blue, Shader.TileMode.CLAMP
            ));

            RectF rect = new RectF(
                cx - radius, cy - radius,
                cx + radius, cy + radius
            );

            canvas.drawArc(rect, -90,
                360 * progress, false, paint);

            paint.setShader(null);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (prefs != null) {
            selected.clear();
            selected.addAll(prefs.getStringSet(
                "selectedApps", new HashSet<>()));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
