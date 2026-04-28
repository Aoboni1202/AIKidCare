package com.example.aikidcare;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class BlockSettingsActivity extends AppCompatActivity {

    private Switch switchBlockFacebook, switchBlockYouTube, switchBlockInstagram, switchBlockTikTok;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_block_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Block Settings");
        }

        switchBlockFacebook = findViewById(R.id.switch_block_facebook);
        switchBlockYouTube = findViewById(R.id.switch_block_youtube);
        switchBlockInstagram = findViewById(R.id.switch_block_instagram);
        switchBlockTikTok = findViewById(R.id.switch_block_tiktok);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        // Correct keys to match with MyAccessibilityService keys
        switchBlockFacebook.setChecked(prefs.getBoolean("facebook_blocked", false));
        switchBlockYouTube.setChecked(prefs.getBoolean("youtube_blocked", false));
        switchBlockInstagram.setChecked(prefs.getBoolean("instagram_blocked", false));
        switchBlockTikTok.setChecked(prefs.getBoolean("tiktok_blocked", false));

        switchBlockFacebook.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveBlockSetting("facebook_blocked", isChecked);
            Toast.makeText(this, isChecked ? "Facebook blocked" : "Facebook unblocked", Toast.LENGTH_SHORT).show();
        });

        switchBlockYouTube.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveBlockSetting("youtube_blocked", isChecked);
            Toast.makeText(this, isChecked ? "YouTube blocked" : "YouTube unblocked", Toast.LENGTH_SHORT).show();
        });

        switchBlockInstagram.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveBlockSetting("instagram_blocked", isChecked);
            Toast.makeText(this, isChecked ? "Instagram blocked" : "Instagram unblocked", Toast.LENGTH_SHORT).show();
        });

        switchBlockTikTok.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveBlockSetting("tiktok_blocked", isChecked);
            Toast.makeText(this, isChecked ? "TikTok blocked" : "TikTok unblocked", Toast.LENGTH_SHORT).show();
        });
    }

    private void saveBlockSetting(String key, boolean isBlocked) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(key, isBlocked);
        editor.apply();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
