
package com.studylock.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class StudyLockService extends AccessibilityService {

    private long lastBlock = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null ||
            event.getPackageName() == null) return;

        SharedPreferences prefs =
            getSharedPreferences("StudyLock", MODE_PRIVATE);

        long end = prefs.getLong("focus_end", 0);

        if (System.currentTimeMillis() >= end) return;

        Set<String> apps = prefs.getStringSet(
            "selectedApps", new HashSet<>());

        String current =
            event.getPackageName().toString();

        if (apps == null || !apps.contains(current)) return;

        if (current.equals(getPackageName())) return;

        long now = System.currentTimeMillis();

        if (now - lastBlock < 1500) return;

        lastBlock = now;

        performGlobalAction(GLOBAL_ACTION_HOME);
    }

    @Override
    public void onInterrupt() {
    }
}
