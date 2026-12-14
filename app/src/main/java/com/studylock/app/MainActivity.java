
package com.studylock.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Typeface;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {

    private TextView timerText, statusText;
    private CountDownTimer timer;
    private Button startButton, breakButton;

    private long remaining = 25 * 60 * 1000L;
    private SharedPreferences prefs;

    private final List<String> appNames = new ArrayList<>();
    private final List<String> appPackages = new ArrayList<>();
    private final Set<String> selectedApps = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("StudyLock", MODE_PRIVATE);
        selectedApps.addAll(
            prefs.getStringSet("selectedApps", new HashSet<>())
        );

        createScreen();
    }

    private void createScreen() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28, 28, 28, 28);
        layout.setBackgroundColor(Color.rgb(18, 20, 35));

        TextView title = new TextView(this);
        title.setText("STUDYLOCK");
        title.setTextSize(32);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        statusText = new TextView(this);
        statusText.setText("Bugün kendine odaklan!");
        statusText.setTextColor(Color.LTGRAY);
        statusText.setTextSize(18);
        statusText.setGravity(Gravity.CENTER);

        timerText = new TextView(this);
        timerText.setText("25:00");
        timerText.setTextColor(Color.WHITE);
        timerText.setTextSize(54);
        timerText.setGravity(Gravity.CENTER);

        startButton = new Button(this);
        startButton.setText("25 Dakika Çalış");

        breakButton = new Button(this);
        breakButton.setText("15 Dakika Mola");

        Button appsButton = new Button(this);
        appsButton.setText("Uygulamalarımı Seç");

        Button stopButton = new Button(this);
        stopButton.setText("Seansı Bitir");

        layout.addView(title);
        addSpace(layout, 25);
        layout.addView(statusText);
        addSpace(layout, 20);
        layout.addView(timerText);
        addSpace(layout, 25);
        layout.addView(startButton);
        layout.addView(breakButton);
        layout.addView(appsButton);
        layout.addView(stopButton);

        setContentView(layout);

        startButton.setOnClickListener(v ->
            startTimer(25 * 60 * 1000L, true)
        );

        breakButton.setOnClickListener(v ->
            startTimer(15 * 60 * 1000L, false)
        );

        stopButton.setOnClickListener(v -> stopTimer());

        appsButton.setOnClickListener(v -> showApps());
    }

    private void addSpace(LinearLayout layout, int height) {
        Space space = new Space(this);
        layout.addView(space,
            new LinearLayout.LayoutParams(1, height));
    }

    private void startTimer(long duration, boolean work) {

        if (timer != null) timer.cancel();

        startButton.setEnabled(false);
        breakButton.setEnabled(false);

        statusText.setText(
            work ? "ODAKLANMA ZAMANI" : "MOLA ZAMANI"
        );

        timer = new CountDownTimer(duration, 1000) {

            @Override
            public void onTick(long millis) {
                remaining = millis;

                long minutes = millis / 60000;
                long seconds = (millis % 60000) / 1000;

                timerText.setText(
                    String.format("%02d:%02d", minutes, seconds)
                );
            }

            @Override
            public void onFinish() {
                remaining = 0;
                timerText.setText("00:00");
                statusText.setText("Süre tamamlandı!");

                startButton.setEnabled(true);
                breakButton.setEnabled(true);

                Toast.makeText(
                    MainActivity.this,
                    "Seans tamamlandı!",
                    Toast.LENGTH_LONG
                ).show();
            }
        }.start();
    }

    private void stopTimer() {

        if (timer != null) timer.cancel();

        remaining = 25 * 60 * 1000L;

        timerText.setText("25:00");
        statusText.setText("Seans durduruldu.");

        startButton.setEnabled(true);
        breakButton.setEnabled(true);
    }

    private void showApps() {

        appNames.clear();
        appPackages.clear();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();
        List<ResolveInfo> installed =
            pm.queryIntentActivities(intent, 0);

        for (ResolveInfo info : installed) {

            String name = info.loadLabel(pm).toString();
            String packageName =
                info.activityInfo.packageName;

            if (packageName.equals(getPackageName())) continue;

            appNames.add(name);
            appPackages.add(packageName);
        }

        boolean[] checked = new boolean[appNames.size()];

        for (int i = 0; i < appPackages.size(); i++) {
            checked[i] = selectedApps.contains(appPackages.get(i));
        }

        AlertDialog.Builder builder =
            new AlertDialog.Builder(this);

        builder.setTitle("Engellenecek uygulamaları seç");

        builder.setMultiChoiceItems(
            appNames.toArray(new String[0]),
            checked,
            (dialog, which, isChecked) -> {
                String pkg = appPackages.get(which);

                if (isChecked) selectedApps.add(pkg);
                else selectedApps.remove(pkg);
            }
        );

        builder.setPositiveButton("Kaydet", (dialog, which) -> {
            prefs.edit()
                .putStringSet(
                    "selectedApps",
                    new HashSet<>(selectedApps)
                )
                .apply();

            Toast.makeText(
                this,
                "Seçimler kaydedildi.",
                Toast.LENGTH_SHORT
            ).show();
        });

        builder.setNegativeButton("İptal", null);
        builder.show();
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }
}
