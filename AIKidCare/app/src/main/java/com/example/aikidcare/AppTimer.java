package com.example.aikidcare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.widget.Toast;

import java.util.HashMap;

public class AppTimer {

    private final Context context;
    private final HashMap<String, Handler> activeTimers = new HashMap<>();
    private final SharedPreferences prefs;

    public AppTimer(Context context){
        this.context = context;
        prefs = context.getSharedPreferences("time_limits", Context.MODE_PRIVATE);
    }

    // Call this whenever app is opened
    public void startTimer(String packageName){
        long limit = prefs.getLong(packageName, 0);
        boolean enabled = prefs.getBoolean(getEnabledKey(packageName), false);

        if(limit > 0 && enabled && !activeTimers.containsKey(packageName)){
            Toast.makeText(context, getAppName(packageName) + " timer started", Toast.LENGTH_SHORT).show();

            Handler handler = new Handler();
            Runnable task = () -> {
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_HOME);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);

                Toast.makeText(context, getAppName(packageName) + " time is over!", Toast.LENGTH_LONG).show();
                activeTimers.remove(packageName);
            };

            handler.postDelayed(task, limit);
            activeTimers.put(packageName, handler);
        }
    }

    private String getEnabledKey(String packageName){
        switch (packageName){
            case "com.facebook.katana": return "facebook_enabled";
            case "com.google.android.youtube": return "youtube_enabled";
            case "com.instagram.android": return "instagram_enabled";
            case "com.zhiliaoapp.musically": return "tiktok_enabled";
            default: return packageName + "_enabled";
        }
    }

    private String getAppName(String pkg){
        switch (pkg){
            case "com.facebook.katana": return "Facebook";
            case "com.google.android.youtube": return "YouTube";
            case "com.instagram.android": return "Instagram";
            case "com.zhiliaoapp.musically": return "TikTok";
            default: return pkg;
        }
    }
}
