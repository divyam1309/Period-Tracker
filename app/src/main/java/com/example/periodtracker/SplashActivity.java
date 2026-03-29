package com.example.periodtracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.ScaleAnimation;
import android.view.animation.Animation;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View logo = findViewById(R.id.logoCircle);
        TextView appName = findViewById(R.id.appName);
        TextView tagline = findViewById(R.id.tagline);

        // Animate logo: scale + fade
        AnimationSet logoAnim = new AnimationSet(true);
        logoAnim.setInterpolator(new DecelerateInterpolator());
        ScaleAnimation scale = new ScaleAnimation(0.3f, 1f, 0.3f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scale.setDuration(900);
        AlphaAnimation logoFade = new AlphaAnimation(0f, 1f);
        logoFade.setDuration(900);
        logoAnim.addAnimation(scale);
        logoAnim.addAnimation(logoFade);
        logo.startAnimation(logoAnim);

        // Animate app name
        AlphaAnimation nameAnim = new AlphaAnimation(0f, 1f);
        nameAnim.setDuration(600);
        nameAnim.setStartOffset(500);
        nameAnim.setFillAfter(true);
        appName.startAnimation(nameAnim);

        // Animate tagline
        AlphaAnimation tagAnim = new AlphaAnimation(0f, 1f);
        tagAnim.setDuration(600);
        tagAnim.setStartOffset(800);
        tagAnim.setFillAfter(true);
        tagline.startAnimation(tagAnim);

        new Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);
            boolean onboardingDone = prefs.getBoolean("onboarding_completed", false);
            Intent intent;
            if (onboardingDone) {
                intent = new Intent(this, DashboardActivity.class);
            } else {
                intent = new Intent(this, OnboardingActivity.class);
            }
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2500);
    }
}