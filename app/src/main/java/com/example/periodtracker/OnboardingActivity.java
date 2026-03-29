package com.example.periodtracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.animation.AlphaAnimation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.TextView;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class OnboardingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        View illustration = findViewById(R.id.illustrationCircle);
        TextView title = findViewById(R.id.onboardingTitle);
        TextView subtitle = findViewById(R.id.onboardingSubtitle);
        Button startBtn = findViewById(R.id.startBtn);

        // Staggered animations
        animateFadeIn(illustration, 0);
        animateFadeIn(title, 300);
        animateFadeIn(subtitle, 500);
        animateFadeIn(startBtn, 700);

        startBtn.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);
            prefs.edit().putBoolean("onboarding_completed", true).apply();
            startActivity(new Intent(this, DashboardActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }

    private void animateFadeIn(View view, int offset) {
        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(600);
        fade.setStartOffset(offset);
        fade.setFillAfter(true);
        view.startAnimation(fade);
    }
}