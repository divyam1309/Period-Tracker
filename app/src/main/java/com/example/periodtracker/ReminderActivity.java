package com.example.periodtracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ReminderActivity extends AppCompatActivity {

    Switch reminderSwitch;
    TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);

        reminderSwitch = findViewById(R.id.reminderSwitch);
        statusText = findViewById(R.id.reminderStatusText);

        SharedPreferences prefs = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);
        boolean enabled = prefs.getBoolean("reminder_enabled", false);
        reminderSwitch.setChecked(enabled);
        updateStatusText(enabled);

        reminderSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("reminder_enabled", isChecked).apply();
            updateStatusText(isChecked);
            Toast.makeText(this, isChecked ? "Reminders enabled ✓" : "Reminders disabled", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateStatusText(boolean enabled) {
        if (enabled) {
            statusText.setText("You will be reminded before your predicted period date. Reminders are based on your logged cycle data.");
        } else {
            statusText.setText("Enable reminders to get notified before your next predicted period.");
        }
    }
}