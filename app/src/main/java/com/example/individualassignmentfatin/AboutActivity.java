package com.example.individualassignmentfatin;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private Button btnBackAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Connect Back button
        btnBackAbout = findViewById(R.id.btnBackAbout);

        // Return to MainActivity
        btnBackAbout.setOnClickListener(v -> finish());
    }
}