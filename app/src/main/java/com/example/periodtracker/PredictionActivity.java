package com.example.periodtracker;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PredictionActivity extends AppCompatActivity {

    TextView predictionText, fertileWindowText, ovulationText, statusText;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction);

        db = new DatabaseHelper(this);
        predictionText = findViewById(R.id.predictionText);
        fertileWindowText = findViewById(R.id.fertileWindowText);
        ovulationText = findViewById(R.id.ovulationText);
        statusText = findViewById(R.id.statusText);

        calculatePredictions();
    }

    private void calculatePredictions() {
        Cursor cursor = db.getLastPeriod();
        if (cursor != null && cursor.moveToFirst()) {
            try {
                String lastDate = cursor.getString(cursor.getColumnIndexOrThrow("start_date"));
                int cycleLength = cursor.getInt(cursor.getColumnIndexOrThrow("cycle_length"));

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date lastPeriod = sdf.parse(lastDate);
                Calendar cal = Calendar.getInstance();

                // Next period
                cal.setTime(lastPeriod);
                cal.add(Calendar.DAY_OF_MONTH, cycleLength);
                String nextPeriod = sdf.format(cal.getTime());
                long daysUntil = (cal.getTimeInMillis() - System.currentTimeMillis()) / (1000 * 60 * 60 * 24);

                predictionText.setText("Next Period: " + nextPeriod);

                if (daysUntil > 0) {
                    statusText.setText(daysUntil + " days from now");
                } else if (daysUntil == 0) {
                    statusText.setText("Expected today!");
                } else {
                    statusText.setText(Math.abs(daysUntil) + " days overdue");
                }

                // Ovulation (typically 14 days before next period)
                cal.setTime(lastPeriod);
                cal.add(Calendar.DAY_OF_MONTH, cycleLength - 14);
                ovulationText.setText("Estimated Ovulation: " + sdf.format(cal.getTime()));

                // Fertile window (5 days before ovulation to 1 day after)
                Calendar fertileStart = (Calendar) cal.clone();
                fertileStart.add(Calendar.DAY_OF_MONTH, -5);
                Calendar fertileEnd = (Calendar) cal.clone();
                fertileEnd.add(Calendar.DAY_OF_MONTH, 1);
                fertileWindowText.setText("Fertile Window: " + sdf.format(fertileStart.getTime()) +
                        " to " + sdf.format(fertileEnd.getTime()));

            } catch (Exception e) {
                setDefaults();
            }
            cursor.close();
        } else {
            setDefaults();
        }
    }

    private void setDefaults() {
        predictionText.setText("No data available");
        statusText.setText("Log a period first to see predictions");
        fertileWindowText.setText("Fertile Window: --");
        ovulationText.setText("Ovulation: --");
    }
}