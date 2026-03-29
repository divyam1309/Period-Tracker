package com.example.periodtracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class StatisticsActivity extends AppCompatActivity {

    TextView totalPeriodsText, avgCycleLengthText, statusText;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        db = new DatabaseHelper(this);
        totalPeriodsText = findViewById(R.id.totalPeriodsText);
        avgCycleLengthText = findViewById(R.id.avgCycleLengthText);
        statusText = findViewById(R.id.statsStatusText);

        // Bottom navigation
        findViewById(R.id.navCycle).setOnClickListener(v -> navTo(DashboardActivity.class));
        findViewById(R.id.navCalendar).setOnClickListener(v -> navTo(CalendarActivity.class));
        findViewById(R.id.navRead).setOnClickListener(v -> navTo(NotesActivity.class));
        findViewById(R.id.fabAdd).setOnClickListener(v -> navTo(LogPeriodActivity.class));

        loadStatistics();
    }

    private void navTo(Class<?> cls) {
        startActivity(new Intent(this, cls));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void loadStatistics() {
        int count = db.getPeriodCount();
        double avg = db.getAverageCycleLength();
        if (count > 0) {
            totalPeriodsText.setText(String.valueOf(count));
            avgCycleLengthText.setText(String.format("%.1f days", avg));
            if (avg >= 21 && avg <= 35) {
                statusText.setText("✅ Your cycle length is within the normal range (21-35 days).");
            } else {
                statusText.setText("⚠️ Your average cycle is outside the typical range. Consider consulting a healthcare professional.");
            }
        } else {
            totalPeriodsText.setText("0");
            avgCycleLengthText.setText("-- days");
            statusText.setText("Log periods to see your statistics and cycle insights.");
        }
    }
}