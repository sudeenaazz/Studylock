
package com.studylock.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Set;

public class StudyLockService extends AccessibilityService {

    private boolean launching = false;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event.getEventType() !=
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }

        if (event.getPackageName() == null) return;

        String pkg = event.getPackageName().toString();

        if (pkg.equals(getPackageName())) {
            launching = false;
            return;
        }

        SharedPreferences prefs =
            getSharedPreferences("StudyLock", MODE_PRIVATE);

        boolean studying =
            prefs.getBoolean("is_studying", false);

        if (!studying || launching) return;

        Set<String> selected =
            prefs.getStringSet("selectedApps", null);

        if (selected == null || !selected.contains(pkg)) return;

        launching = true;

        Intent intent = new Intent(this, BlockActivity.class);
        intent.putExtra("blocked_app", pkg);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TOP);

        startActivity(intent);
    }

    @Override
    public void onInterrupt() {
        launching = false;
    }
}
