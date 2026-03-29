package com.example.periodtracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    CalendarView calendarView;
    TextView infoText;
    DatabaseHelper db;
    List<String> periodDates = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        db = new DatabaseHelper(this);
        calendarView = findViewById(R.id.calendarView);
        infoText = findViewById(R.id.calendarInfoText);

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Bottom navigation
        findViewById(R.id.navCycle).setOnClickListener(v -> navTo(DashboardActivity.class));
        findViewById(R.id.navReports).setOnClickListener(v -> navTo(StatisticsActivity.class));
        findViewById(R.id.navRead).setOnClickListener(v -> navTo(NotesActivity.class));
        findViewById(R.id.fabAdd).setOnClickListener(v -> navTo(LogPeriodActivity.class));

        loadPeriodDates();

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String selected = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            if (periodDates.contains(selected)) {
                infoText.setText("\uD83D\uDCCC Period was logged on " + selected);
            } else {
                infoText.setText("No period data for " + selected);
            }
        });
    }

    private void navTo(Class<?> cls) {
        startActivity(new Intent(this, cls));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void loadPeriodDates() {
        Cursor cursor = db.getAllPeriods();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                try {
                    String startDate = cursor.getString(cursor.getColumnIndexOrThrow("start_date"));
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    Date start = sdf.parse(startDate);
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(start);
                    for (int i = 0; i < 5; i++) {
                        periodDates.add(sdf.format(cal.getTime()));
                        cal.add(Calendar.DAY_OF_MONTH, 1);
                    }
                } catch (Exception ignored) {}
            }
            cursor.close();
        }
        if (periodDates.isEmpty()) {
            infoText.setText("No periods logged yet. Log a period to see dates here.");
        } else {
            infoText.setText("Tap a date to check. " + periodDates.size() + " days tracked.");
        }
    }
}