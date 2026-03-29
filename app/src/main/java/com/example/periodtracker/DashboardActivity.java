package com.example.periodtracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    DatabaseHelper db;
    TextView welcomeText, greetingText, periodDayText, periodDateText, dayBadge;
    TextView cycleSubText, saveDaySubText;
    LinearLayout chartContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = new DatabaseHelper(this);

        welcomeText = findViewById(R.id.welcomeText);
        greetingText = findViewById(R.id.greetingText);
        periodDayText = findViewById(R.id.periodDayText);
        periodDateText = findViewById(R.id.periodDateText);
        dayBadge = findViewById(R.id.dayBadge);
        cycleSubText = findViewById(R.id.cycleSubText);
        saveDaySubText = findViewById(R.id.saveDaySubText);
        chartContainer = findViewById(R.id.chartContainer);

        // Greeting based on time
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) greetingText.setText("Hi, Good Morning");
        else if (hour < 17) greetingText.setText("Hi, Good Afternoon");
        else greetingText.setText("Hi, Good Evening");

        // Card click listeners
        findViewById(R.id.editPeriodRow).setOnClickListener(v -> navigateTo(LogPeriodActivity.class));
        findViewById(R.id.cardCycle).setOnClickListener(v -> navigateTo(PredictionActivity.class));
        findViewById(R.id.cardSaveDay).setOnClickListener(v -> navigateTo(SymptomsActivity.class));
        findViewById(R.id.iconProfile).setOnClickListener(v -> navigateTo(SettingsActivity.class));
        findViewById(R.id.iconNotif).setOnClickListener(v -> navigateTo(ReminderActivity.class));
        findViewById(R.id.iconChat).setOnClickListener(v -> navigateTo(ChatActivity.class));
        findViewById(R.id.cardInsights).setOnClickListener(v -> navigateTo(ChatActivity.class));
        findViewById(R.id.cardMood).setOnClickListener(v -> navigateTo(MoodActivity.class));
        findViewById(R.id.cardGoals).setOnClickListener(v -> navigateTo(ReminderActivity.class));

        // Bottom navigation
        findViewById(R.id.navCalendar).setOnClickListener(v -> navigateTo(CalendarActivity.class));
        findViewById(R.id.navReports).setOnClickListener(v -> navigateTo(StatisticsActivity.class));
        findViewById(R.id.navRead).setOnClickListener(v -> navigateTo(NotesActivity.class));
        findViewById(R.id.fabAdd).setOnClickListener(v -> navigateTo(LogPeriodActivity.class));

        // Animations
        animateView(findViewById(R.id.chartContainer).getParent() instanceof View ?
                (View) findViewById(R.id.chartContainer).getParent() : null, 0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboard();
        buildChart();
    }

    private void navigateTo(Class<?> cls) {
        startActivity(new Intent(this, cls));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void updateDashboard() {
        String name = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE)
                .getString("user_name", "");
        welcomeText.setText(name.isEmpty() ? "User \uD83C\uDF19" : name + " \uD83C\uDF19");

        Cursor cursor = db.getLastPeriod();
        if (cursor != null && cursor.moveToFirst()) {
            try {
                String lastDate = cursor.getString(cursor.getColumnIndexOrThrow("start_date"));
                int cycleLength = cursor.getInt(cursor.getColumnIndexOrThrow("cycle_length"));

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat displaySdf = new SimpleDateFormat("dd MMM", Locale.getDefault());
                Date firstPeriod = sdf.parse(lastDate);

                Calendar currentCycleStart = Calendar.getInstance();
                currentCycleStart.setTime(firstPeriod);
                Calendar today = Calendar.getInstance();
                
                // Clean time from today to avoid time-of-day diff issues
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                
                Calendar checkCal = (Calendar) currentCycleStart.clone();
                checkCal.set(Calendar.HOUR_OF_DAY, 0);
                checkCal.set(Calendar.MINUTE, 0);
                checkCal.set(Calendar.SECOND, 0);

                // Auto-predict forward if the period is from the past
                while (true) {
                    Calendar nextCal = (Calendar) checkCal.clone();
                    nextCal.add(Calendar.DAY_OF_MONTH, cycleLength);
                    if (nextCal.after(today)) {
                        break;
                    }
                    checkCal.add(Calendar.DAY_OF_MONTH, cycleLength);
                }

                long diff = today.getTimeInMillis() - checkCal.getTimeInMillis();
                int daysSince = (int) (diff / (1000 * 60 * 60 * 24)) + 1;
                
                Calendar nextPeriod = (Calendar) checkCal.clone();
                nextPeriod.add(Calendar.DAY_OF_MONTH, cycleLength);

                if (daysSince <= 6 && daysSince > 0) {
                    periodDayText.setText("Period Day " + daysSince);
                    periodDateText.setText(displaySdf.format(checkCal.getTime()));
                    dayBadge.setText(daysSince + "day");
                } else {
                    periodDayText.setText("Next Period");
                    periodDateText.setText(displaySdf.format(nextPeriod.getTime()));
                    int daysLeft = (int) ((nextPeriod.getTimeInMillis() - today.getTimeInMillis()) / (1000 * 60 * 60 * 24));
                    if(daysLeft == 0) daysLeft = cycleLength; // Edge case
                    dayBadge.setText("in " + daysLeft + " d");
                }

                // Update prediction sub-cards
                Calendar fertileCal = (Calendar) checkCal.clone();
                fertileCal.add(Calendar.DAY_OF_MONTH, cycleLength - 14 - 3); // Approx fertile window start

                if (today.after(fertileCal) && today.before((Calendar)nextPeriod.clone())) {
                   // Inside or past fertile window, predict next one
                   fertileCal.add(Calendar.DAY_OF_MONTH, cycleLength);
                }
                
                int fertileDaysLeft = (int) ((fertileCal.getTimeInMillis() - today.getTimeInMillis()) / (1000 * 60 * 60 * 24));
                if (fertileDaysLeft < 0) fertileDaysLeft = 0;

                TextView phaseSubText = findViewById(R.id.phaseSubText);
                if (phaseSubText != null) {
                    phaseSubText.setText("Fertile Window\nin " + fertileDaysLeft + " days");
                }

                // Update Cycle sub-card to show predicted next date
                cycleSubText.setText(displaySdf.format(nextPeriod.getTime()));
                
                // Hide manual edit since it's automatically predicted
                findViewById(R.id.editPeriodRow).setVisibility(View.GONE);

            } catch (Exception e) {
                setDefaultDashboard();
            }
            cursor.close();
        } else {
            setDefaultDashboard();
        }
    }

    private void setDefaultDashboard() {
        periodDayText.setText("No Period Logged");
        periodDateText.setText("Tap + to log");
        dayBadge.setText("--");
        cycleSubText.setText("View cycle");
        
        TextView phaseSubText = findViewById(R.id.phaseSubText);
        if (phaseSubText != null) {
            phaseSubText.setText("Log period\nto predict");
        }
    }

    private void buildChart() {
        chartContainer.removeAllViews();

        String[] months = {"Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        int[] defaultHeights = {45, 30, 55, 65, 70, 95};

        // Try to get real data
        Cursor cursor = db.getAllPeriods();
        int count = 0;
        int[] cycleLengths = new int[6];
        if (cursor != null) {
            while (cursor.moveToNext() && count < 6) {
                cycleLengths[5 - count] = cursor.getInt(cursor.getColumnIndexOrThrow("cycle_length"));
                count++;
            }
            cursor.close();
        }

        // Get current month names if we have real data
        if (count > 0) {
            Calendar cal = Calendar.getInstance();
            for (int i = 5; i >= 0; i--) {
                months[i] = new SimpleDateFormat("MMM", Locale.getDefault()).format(cal.getTime());
                cal.add(Calendar.MONTH, -1);
            }
        }

        for (int i = 0; i < 6; i++) {
            int barHeight;
            boolean isActive = (i == 5);

            if (count > 0 && cycleLengths[i] > 0) {
                barHeight = (int) (cycleLengths[i] * 3.2); // Scale to dp
            } else {
                barHeight = defaultHeights[i];
            }

            LinearLayout column = new LinearLayout(this);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams colParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            colParams.setMargins(6, 0, 6, 0);
            column.setLayoutParams(colParams);

            // Bar
            View bar = new View(this);
            float density = getResources().getDisplayMetrics().density;
            int barW = (int) (22 * density);
            int barH = (int) (barHeight * density);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(barW, barH);
            bar.setLayoutParams(barParams);
            bar.setBackgroundResource(isActive ? R.drawable.chart_bar_active : R.drawable.chart_bar_light);

            // Animate bar
            AnimationSet anim = new AnimationSet(true);
            anim.setInterpolator(new DecelerateInterpolator());
            TranslateAnimation slide = new TranslateAnimation(0, 0, 50, 0);
            slide.setDuration(500);
            AlphaAnimation fade = new AlphaAnimation(0, 1);
            fade.setDuration(500);
            anim.addAnimation(slide);
            anim.addAnimation(fade);
            anim.setStartOffset(i * 80L);
            bar.startAnimation(anim);

            column.addView(bar);

            // Month label
            TextView label = new TextView(this);
            label.setText(months[i]);
            label.setTextSize(11);
            label.setTextColor(0xFF8E8E9A);
            label.setGravity(Gravity.CENTER);
            label.setPadding(0, (int) (8 * density), 0, 0);
            column.addView(label);

            chartContainer.addView(column);
        }
    }

    private void animateView(View view, int delay) {
        if (view == null) return;
        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(600);
        fade.setStartOffset(delay);
        fade.setFillAfter(true);
        view.startAnimation(fade);
    }
}