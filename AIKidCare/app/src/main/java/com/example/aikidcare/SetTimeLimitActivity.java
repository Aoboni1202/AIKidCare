package com.example.aikidcare;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class SetTimeLimitActivity extends AppCompatActivity {

    private Switch switchFacebook, switchYouTube, switchInstagram, switchTiktok;
    private EditText etTimeLimit;
    private Button btnSaveLimit;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_time_limit);

        // Toolbar setup with back arrow
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if(getSupportActionBar() != null){
            getSupportActionBar().setTitle("Set App Time Limit");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        switchFacebook = findViewById(R.id.switch_facebook);
        switchYouTube = findViewById(R.id.switch_youtube);
        switchInstagram = findViewById(R.id.switch_instagram);
        switchTiktok = findViewById(R.id.switch_tiktok);
        etTimeLimit = findViewById(R.id.et_time_limit);
        btnSaveLimit = findViewById(R.id.btn_save_time_limit);

        prefs = getSharedPreferences("time_limits", MODE_PRIVATE);

        loadSwitchStates();

        // Save button
        btnSaveLimit.setOnClickListener(v -> saveTimeLimits());
    }

    // Back arrow handling
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadSwitchStates() {
        switchFacebook.setChecked(prefs.getBoolean("facebook_enabled", false));
        switchYouTube.setChecked(prefs.getBoolean("youtube_enabled", false));
        switchInstagram.setChecked(prefs.getBoolean("instagram_enabled", false));
        switchTiktok.setChecked(prefs.getBoolean("tiktok_enabled", false));
    }

    private void saveTimeLimits() {
        String timeStr = etTimeLimit.getText().toString().trim();
        if(timeStr.isEmpty()){
            Toast.makeText(this, "Enter time in minutes", Toast.LENGTH_SHORT).show();
            return;
        }

        long timeMillis = Long.parseLong(timeStr) * 60L * 1000L;
        SharedPreferences.Editor editor = prefs.edit();

        if(switchFacebook.isChecked()){
            editor.putLong("com.facebook.katana", timeMillis);
            editor.putBoolean("facebook_enabled", true);
        } else {
            editor.remove("com.facebook.katana");
            editor.putBoolean("facebook_enabled", false);
        }

        if(switchYouTube.isChecked()){
            editor.putLong("com.google.android.youtube", timeMillis);
            editor.putBoolean("youtube_enabled", true);
        } else {
            editor.remove("com.google.android.youtube");
            editor.putBoolean("youtube_enabled", false);
        }

        if(switchInstagram.isChecked()){
            editor.putLong("com.instagram.android", timeMillis);
            editor.putBoolean("instagram_enabled", true);
        } else {
            editor.remove("com.instagram.android");
            editor.putBoolean("instagram_enabled", false);
        }

        if(switchTiktok.isChecked()){
            editor.putLong("com.zhiliaoapp.musically", timeMillis);
            editor.putBoolean("tiktok_enabled", true);
        } else {
            editor.remove("com.zhiliaoapp.musically");
            editor.putBoolean("tiktok_enabled", false);
        }

        editor.apply();
        Toast.makeText(this, "Time limits saved!", Toast.LENGTH_SHORT).show();
    }
}
