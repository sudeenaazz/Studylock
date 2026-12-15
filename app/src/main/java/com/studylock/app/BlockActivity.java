package com.studylock.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;

public class BlockActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(0xFF101126);
        getWindow().setNavigationBarColor(0xFF101126);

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

        TextView message = new TextView(this);
        message.setText(
            "\nBu uygulama odak süren bitene kadar engellendi.\n\n" +
            "Hedeflerine odaklan. Başarabilirsin!");
        message.setTextSize(16);
        message.setTextColor(0xFFB9B9D3);
        message.setGravity(Gravity.CENTER);
        root.addView(message);

        TextView time = new TextView(this);
        time.setTextColor(0xFF54D7FF);
        time.setTextSize(22);
        time.setGravity(Gravity.CENTER);
        root.addView(time);

        long end = getSharedPreferences(
            MainActivity.PREFS, MODE_PRIVATE)
            .getLong(MainActivity.END, 0);

        long remaining = Math.max(
            0, end - System.currentTimeMillis());

        time.setText(
            "\nKalan süre: " +
            (remaining / 60000) + " dakika");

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
}
