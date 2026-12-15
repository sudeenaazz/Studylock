
package com.studylock.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;

public class BlockActivity extends Activity {

    TextView time;
    TextView appName;

    Handler handler = new Handler();

    Runnable timerRunnable;

    long end;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(0xFF101126);
        getWindow().setNavigationBarColor(0xFF101126);

        end = getSharedPreferences(
            MainActivity.PREFS, MODE_PRIVATE)
            .getLong(MainActivity.END, 0);

        String pkg = getIntent().getStringExtra(
            "blocked_package");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(30, 30, 30, 30);
        root.setBackgroundColor(0xFF101126);

        TextView logo = new TextView(this);
        logo.setText("◈");
        logo.setTextSize(75);
        logo.setTextColor(0xFF54D7FF);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo);

        TextView title = new TextView(this);
        title.setText("ŞİMDİ ÇALIŞMA ZAMANI!");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        root.addView(title);

        appName = new TextView(this);
        appName.setTextColor(0xFF54D7FF);
        appName.setTextSize(17);
        appName.setGravity(Gravity.CENTER);
        appName.setPadding(0, 20, 0, 0);

        try {
            PackageManager pm = getPackageManager();
            String label = pm.getApplicationLabel(
                pm.getApplicationInfo(pkg, 0)).toString();

            appName.setText(label);
        } catch (Exception e) {
            appName.setText("Seçilmeyen uygulama");
        }

        root.addView(appName);

        TextView message = new TextView(this);
        message.setText(
            "\nBu uygulama odak süren bitene kadar engellendi.\n\n" +
            "Hedeflerine odaklan. Başarabilirsin!");

        message.setTextSize(16);
        message.setTextColor(0xFFB9B9D3);
        message.setGravity(Gravity.CENTER);

        root.addView(message);

        time = new TextView(this);
        time.setTextColor(0xFF54D7FF);
        time.setTextSize(22);
        time.setGravity(Gravity.CENTER);

        root.addView(time);

        Button home = new Button(this);
        home.setText("ANA EKRANA DÖN");
        home.setTextColor(Color.WHITE);

        GradientDrawable button = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{0xFF8963FF, 0xFF4AD2FF});

        button.setCornerRadius(25);
        home.setBackground(button);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, 60);

        p.topMargin = 30;

        root.addView(home, p);

        home.setOnClickListener(v -> goHome());

        setContentView(root);

        updateTime();
    }

    private void updateTime() {

        timerRunnable = new Runnable() {
            @Override
            public void run() {

                long remaining = Math.max(
                    0, end - System.currentTimeMillis());

                long minutes = remaining / 60000;
                long seconds = (remaining % 60000) / 1000;

                time.setText(
                    String.format(
                        java.util.Locale.getDefault(),
                        "\nKalan süre: %02d:%02d",
                        minutes, seconds));

                if (remaining <= 0) {
                    finish();
                    return;
                }

                handler.postDelayed(this, 1000);
            }
        };

        handler.post(timerRunnable);
    }

    private void goHome() {

        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_HOME);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        startActivity(i);
        finish();
    }

    @Override
    public void onBackPressed() {
        goHome();
    }

    @Override
    protected void onDestroy() {

        if (timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
        }

        super.onDestroy();
    }
}
