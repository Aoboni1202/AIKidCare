package com.example.aikidcare;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class OutdoorActivity extends AppCompatActivity {

    private ImageView imgOutdoor;
    private TextView tvMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.outdoor_activity);


        Toolbar toolbar = findViewById(R.id.toolbar_outdoor);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // back arrow
            getSupportActionBar().setTitle("Outdoor Activity");  // toolbar title
        }

        // Image and message
        imgOutdoor = findViewById(R.id.img_outdoor_play);
        tvMessage = findViewById(R.id.tv_outdoor_message);


    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // close activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
