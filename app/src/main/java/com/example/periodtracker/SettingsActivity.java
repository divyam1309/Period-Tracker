package com.example.periodtracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        LinearLayout profileCard = findViewById(R.id.settingsProfileCard);
        LinearLayout reminderCard = findViewById(R.id.settingsReminderCard);
        LinearLayout historyCard = findViewById(R.id.settingsHistoryCard);
        TextView profileSummary = findViewById(R.id.profileSummaryText);

        SharedPreferences prefs = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);
        String name = prefs.getString("user_name", "");
        profileSummary.setText(name.isEmpty() ? "Set up your profile" : "Signed in as " + name);

        profileCard.setOnClickListener(v -> navTo(ProfileSetupActivity.class));
        reminderCard.setOnClickListener(v -> navTo(ReminderActivity.class));
        historyCard.setOnClickListener(v -> navTo(HistoryActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);
        String name = prefs.getString("user_name", "");
        TextView ps = findViewById(R.id.profileSummaryText);
        ps.setText(name.isEmpty() ? "Set up your profile" : "Signed in as " + name);
    }

    private void navTo(Class<?> cls) {
        startActivity(new Intent(this, cls));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}