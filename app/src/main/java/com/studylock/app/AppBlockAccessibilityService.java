
package com.studylock.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.telecom.TelecomManager;

import java.util.HashSet;
import java.util.Set;

public class AppBlockAccessibilityService
        extends AccessibilityService {

    private long lastOpen = 0;

    private Set<String> getProtectedPackages() {

        Set<String> safe = new HashSet<>();

        // StudyLock
        safe.add(getPackageName());

        // Temel sistem ekranları
        safe.add("com.android.systemui");
        safe.add("com.android.settings");
        safe.add("com.google.android.permissioncontroller");
        safe.add("com.android.permissioncontroller");
        safe.add("com.google.android.packageinstaller");
        safe.add("com.android.packageinstaller");

        PackageManager pm = getPackageManager();

        // Ana ekran uygulaması
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);

            ResolveInfo info =
                pm.resolveActivity(home, 0);

            if (info != null &&
                info.activityInfo != null) {
                safe.add(info.activityInfo.packageName);
            }
        } catch (Exception ignored) {
        }

        // Klavye uygulamaları
        try {
            InputMethodManager imm =
                (InputMethodManager)
                getSystemService(INPUT_METHOD_SERVICE);

            if (imm != null) {
                for (InputMethodInfo ime :
                        imm.getEnabledInputMethodList()) {
                    safe.add(ime.getPackageName());
                }
            }
        } catch (Exception ignored) {
        }

        // Varsayılan telefon uygulaması
        try {
            TelecomManager telecom =
                (TelecomManager)
                getSystemService(TELECOM_SERVICE);

            if (telecom != null) {
                String dialer =
                    telecom.getDefaultDialerPackage();

                if (dialer != null) {
                    safe.add(dialer);
                }
            }
        } catch (Exception ignored) {
        }

        // Telefon arama ekranı
        try {
            Intent dial = new Intent(Intent.ACTION_DIAL);

            ResolveInfo info =
                pm.resolveActivity(dial, 0);

            if (info != null &&
                info.activityInfo != null) {
                safe.add(info.activityInfo.packageName);
            }
        } catch (Exception ignored) {
        }

        return safe;
    }

    private boolean isSystemApp(String pkg) {

        try {
            ApplicationInfo info =
                getPackageManager().getApplicationInfo(pkg, 0);

            return (info.flags & ApplicationInfo.FLAG_SYSTEM) != 0
                || (info.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0;

        } catch (Exception e) {
            return true;
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null ||
            event.getEventType() !=
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }

        SharedPreferences prefs =
            getSharedPreferences(
                MainActivity.PREFS,
                MODE_PRIVATE);

        long end = prefs.getLong(MainActivity.END, 0);

        if (end <= System.currentTimeMillis()) {
            return;
        }

        CharSequence packageName = event.getPackageName();

        if (packageName == null) return;

        String pkg = packageName.toString();

        // Korunan uygulamalar
        if (getProtectedPackages().contains(pkg)) {
            return;
        }

        // Sistem uygulamalarını engelleme
        if (isSystemApp(pkg)) {
            return;
        }

        // İzin verilen uygulamalar
        Set<String> allowed = new HashSet<>(
            prefs.getStringSet(
                MainActivity.SELECTED,
                new HashSet<String>()));

        if (allowed.contains(pkg)) {
            return;
        }

        long now = System.currentTimeMillis();

        if (now - lastOpen < 1500) {
            return;
        }

        lastOpen = now;

        Intent block = new Intent(
            this,
            BlockActivity.class);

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
