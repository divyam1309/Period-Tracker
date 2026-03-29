package com.example.periodtracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileSetupActivity extends AppCompatActivity {

    EditText nameInput, ageInput, cycleLengthInput;
    Button saveBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);

        nameInput = findViewById(R.id.profileName);
        ageInput = findViewById(R.id.profileAge);
        cycleLengthInput = findViewById(R.id.profileCycleLength);
        saveBtn = findViewById(R.id.profileSaveBtn);

        // Load existing data
        SharedPreferences prefs = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);
        nameInput.setText(prefs.getString("user_name", ""));
        int age = prefs.getInt("user_age", 0);
        if (age > 0) ageInput.setText(String.valueOf(age));
        int cycle = prefs.getInt("default_cycle_length", 0);
        if (cycle > 0) cycleLengthInput.setText(String.valueOf(cycle));

        saveBtn.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String ageStr = ageInput.getText().toString().trim();
            String cycleStr = cycleLengthInput.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("user_name", name);

            if (!ageStr.isEmpty()) {
                editor.putInt("user_age", Integer.parseInt(ageStr));
            }
            if (!cycleStr.isEmpty()) {
                editor.putInt("default_cycle_length", Integer.parseInt(cycleStr));
            }

            editor.apply();
            Toast.makeText(this, "Profile saved! ✓", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}