package com.example.wattwise;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    Button backAboutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        backAboutButton = findViewById(R.id.backAboutButton);

        backAboutButton.setOnClickListener(v -> {
            finish();
        });
    }
}