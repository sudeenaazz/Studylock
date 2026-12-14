
package com.studylock.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;

public class BlockActivity extends Activity {

    private Handler handler = new Handler();
    private TextView timerText;
    private int seconds = 10;

    private Runnable countdown = new Runnable() {
        @Override
        public void run() {

            timerText.setText(
                "Çalışma zamanı!\n\n" +
                seconds + " saniye sonra çalışma ekranına dönüyorsun."
            );

            seconds--;

            if (seconds >= 0) {
                handler.postDelayed(this, 1000);
            } else {
                android.content.Intent intent =
                    new android.content.Intent(
                        BlockActivity.this,
                        MainActivity.class
                    );

                intent.addFlags(
                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);
                finish();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.rgb(8, 8, 25));
        layout.setPadding(30, 30, 30, 30);

        TextView title = new TextView(this);
        title.setText("🔒 STUDYLOCK");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        timerText = new TextView(this);
        timerText.setTextColor(Color.WHITE);
        timerText.setTextSize(20);
        timerText.setGravity(Gravity.CENTER);
        timerText.setPadding(0, 35, 0, 0);

        layout.addView(title);
        layout.addView(timerText);

        setContentView(layout);

        handler.post(countdown);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(countdown);
        super.onDestroy();
    }
}
