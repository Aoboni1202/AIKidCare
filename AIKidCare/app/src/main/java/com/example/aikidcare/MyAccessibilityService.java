package com.example.aikidcare;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;


public class MyAccessibilityService extends AccessibilityService {

    private AppTimer appTimer;

    @Override
    public void onCreate() {
        super.onCreate();

        appTimer = new AppTimer(this);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        String packageName = event.getPackageName() != null ? event.getPackageName().toString() : "";


        appTimer.startTimer(packageName);


        if (isAppBlocked(packageName)) {
            Intent startMain = new Intent(Intent.ACTION_MAIN);
            startMain.addCategory(Intent.CATEGORY_HOME);
            startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(startMain);

            Toast.makeText(this, "App blocked: " + getAppName(packageName), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onInterrupt() {
        // Optional interrupt handling
    }

    // Original blocking logic unchanged
    private boolean isAppBlocked(String packageName) {
        return getSharedPreferences("app_prefs", MODE_PRIVATE).getBoolean(getBlockedKey(packageName), false);
    }

    private String getBlockedKey(String packageName) {
        switch (packageName) {
            case "com.facebook.katana": return "facebook_blocked";
            case "com.google.android.youtube": return "youtube_blocked";
            case "com.instagram.android": return "instagram_blocked";
            case "com.zhiliaoapp.musically": return "tiktok_blocked";
            default: return "";
        }
    }

    private String getAppName(String packageName) {
        switch (packageName) {
            case "com.facebook.katana": return "Facebook";
            case "com.google.android.youtube": return "YouTube";
            case "com.instagram.android": return "Instagram";
            case "com.zhiliaoapp.musically": return "TikTok";
            default: return packageName;
        }
    }
}
