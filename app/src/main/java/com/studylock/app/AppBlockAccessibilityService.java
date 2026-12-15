package com.studylock.app;

import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.view.accessibility.AccessibilityEvent;

public class AppBlockAccessibilityService
        extends AccessibilityService {

    long lastOpen = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null ||
            event.getEventType() !=
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }

        SharedPreferences prefs =
            getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE);

        long end = prefs.getLong(MainActivity.END, 0);

        if (end <= System.currentTimeMillis()) return;

        CharSequence name = event.getPackageName();

        if (name == null) return;

        String pkg = name.toString();

        if (pkg.equals(getPackageName())) return;

        if (!prefs.getStringSet(
            MainActivity.SELECTED, new java.util.HashSet<>())
            .contains(pkg)) return;

        long now = System.currentTimeMillis();

        if (now - lastOpen < 1500) return;

        lastOpen = now;

        Intent block = new Intent(this, BlockActivity.class);
        block.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK |
            Intent.FLAG_ACTIVITY_CLEAR_TOP |
            Intent.FLAG_ACTIVITY_SINGLE_TOP);

        block.putExtra("blocked_package", pkg);

        startActivity(block);
    }

    @Override
    public void onInterrupt() {
    }
        }
