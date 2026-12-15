
package com.studylock.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;

import java.util.HashSet;
import java.util.Set;

public class AppBlockAccessibilityService
        extends AccessibilityService {

    private long lastOpen = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null ||
            event.getEventType() !=
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }

        SharedPreferences prefs =
            getSharedPreferences(
                MainActivity.PREFS, MODE_PRIVATE);

        long end = prefs.getLong(MainActivity.END, 0);

        if (end <= System.currentTimeMillis()) {
            return;
        }

        CharSequence packageName = event.getPackageName();

        if (packageName == null) return;

        String pkg = packageName.toString();

        // StudyLock her zaman erişilebilir.
        if (pkg.equals(getPackageName())) return;

        // Temel telefon ve sistem ekranlarını koru.
        if (pkg.equals("com.android.systemui") ||
            pkg.equals("com.android.settings") ||
            pkg.equals("com.google.android.permissioncontroller") ||
            pkg.equals("com.android.permissioncontroller")) {
            return;
        }

        // Kullanıcının izin verdiği uygulamalar.
        Set<String> allowed = new HashSet<>(
            prefs.getStringSet(
                MainActivity.SELECTED,
                new HashSet<>()));

        // İzin verilen uygulamaları engelleme.
        if (allowed.contains(pkg)) return;

        long now = System.currentTimeMillis();

        if (now - lastOpen < 1500) return;

        lastOpen = now;

        Intent block = new Intent(
            this, BlockActivity.class);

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
