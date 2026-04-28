package com.example.aikidcare;

import android.app.AppOpsManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

public class ParentDashboardActivity extends AppCompatActivity {

    Button btnHistory, btnBlockSettings, btnTimeLimit, btnVideoLogs;
    TextView tvUsageStats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_dashboard);

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Parent Dashboard");
        }

        // Initialize Buttons
        btnHistory = findViewById(R.id.btn_history);
        btnBlockSettings = findViewById(R.id.btn_block_settings);
        btnTimeLimit = findViewById(R.id.btn_time_limit);
        btnVideoLogs = findViewById(R.id.btn_video_logs);

        // Initialize TextView for showing usage stats
        tvUsageStats = findViewById(R.id.tv_usage_stats);

        // Check permission on start
        if (!hasUsageStatsPermission()) {
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
            Toast.makeText(this, "Please enable Usage Access for AIKidCare", Toast.LENGTH_LONG).show();
        }

        // btnHistory click listener to show usage stats
        btnHistory.setOnClickListener(view -> showAppUsageStats());

        // btnBlockSettings opens BlockSettingsActivity
        btnBlockSettings.setOnClickListener(view -> {
            Intent intent = new Intent(ParentDashboardActivity.this, BlockSettingsActivity.class);
            startActivity(intent);
        });

        // Other button placeholders
        btnTimeLimit.setOnClickListener(view -> {
            Intent intent = new Intent(ParentDashboardActivity.this, SetTimeLimitActivity.class);
            startActivity(intent);
        });

        btnVideoLogs.setOnClickListener(view ->
                Toast.makeText(ParentDashboardActivity.this, "Video logs clicked", Toast.LENGTH_SHORT).show());
    }

    // Back arrow pressed: finish activity
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Check if app has permission to access usage stats
    private boolean hasUsageStatsPermission() {
        AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    // Display usage stats of target apps
    private void showAppUsageStats() {
        UsageStatsManager usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        long endTime = System.currentTimeMillis();
        long startTime = endTime - 1000 * 60 * 60 * 24; // last 24 hours

        List<UsageStats> usageStatsList = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime);

        if (usageStatsList == null || usageStatsList.isEmpty()) {
            tvUsageStats.setText("No usage data available. Please enable permission.");
            return;
        }

        StringBuilder sb = new StringBuilder();

        // Add TikTok package here along with existing apps
        String[] targetApps = {
                "com.facebook.katana",
                "com.google.android.youtube",
                "com.instagram.android",
                "com.zhiliaoapp.musically"  // TikTok package name
        };

        for (UsageStats stats : usageStatsList) {
            String packageName = stats.getPackageName();
            long timeInForeground = stats.getTotalTimeInForeground();

            for (String target : targetApps) {
                if (packageName.equals(target) && timeInForeground > 0) {
                    sb.append("App: ").append(getAppNameFromPackage(packageName)).append("\n")
                            .append("Usage Time: ").append(formatTime(timeInForeground)).append("\n\n");
                }
            }
        }

        if (sb.length() == 0) {
            sb.append("No usage data found for Facebook, YouTube, Instagram, or TikTok.");
        }

        tvUsageStats.setText(sb.toString());
    }

    // Map package names to friendly app names
    private String getAppNameFromPackage(String packageName) {
        switch (packageName) {
            case "com.facebook.katana":
                return "Facebook";
            case "com.google.android.youtube":
                return "YouTube";
            case "com.instagram.android":
                return "Instagram (Reels)";
            case "com.zhiliaoapp.musically":
                return "TikTok";    // TikTok friendly name
            default:
                return packageName;
        }
    }

    // Format milliseconds to hh:mm format
    private String formatTime(long millis) {
        long seconds = millis / 1000;
        long minutes = (seconds / 60) % 60;
        long hours = seconds / 3600;
        return String.format("%02dh %02dm", hours, minutes);
    }
}
