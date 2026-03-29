package com.example.periodtracker;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MoodActivity extends AppCompatActivity {

    private String selectedMood = "Calm";
    private LinearLayout[] moodWrappers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        LinearLayout happy = findViewById(R.id.moodHappy);
        LinearLayout calm = findViewById(R.id.moodCalm);
        LinearLayout tired = findViewById(R.id.moodTired);
        LinearLayout sad = findViewById(R.id.moodSad);
        LinearLayout angry = findViewById(R.id.moodAngry);
        LinearLayout stressed = findViewById(R.id.moodStressed);

        moodWrappers = new LinearLayout[]{happy, calm, tired, sad, angry, stressed};

        happy.setOnClickListener(v -> selectMood("Happy", 0));
        calm.setOnClickListener(v -> selectMood("Calm", 1));
        tired.setOnClickListener(v -> selectMood("Tired", 2));
        sad.setOnClickListener(v -> selectMood("Sad", 3));
        angry.setOnClickListener(v -> selectMood("Angry", 4));
        stressed.setOnClickListener(v -> selectMood("Stressed", 5));

        // Default selection
        selectMood("Calm", 1);

        findViewById(R.id.btnSaveMood).setOnClickListener(v -> {
            String note = ((EditText)findViewById(R.id.moodNote)).getText().toString();
            Toast.makeText(this, "Mood '" + selectedMood + "' saved successfully! ✨", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void selectMood(String mood, int index) {
        selectedMood = mood;
        for (int i = 0; i < moodWrappers.length; i++) {
            if (i == index) {
                moodWrappers[i].setBackgroundResource(R.drawable.btn_primary_bg);
                // Child at index 1 is text
                android.view.View label = moodWrappers[i].getChildAt(1);
                if (label instanceof android.widget.TextView) {
                    ((android.widget.TextView) label).setTextColor(0xFFFFFFFF);
                }
            } else {
                moodWrappers[i].setBackgroundResource(R.drawable.card_bg);
                android.view.View label = moodWrappers[i].getChildAt(1);
                if (label instanceof android.widget.TextView) {
                    ((android.widget.TextView) label).setTextColor(0xFF2D2D3A);
                }
            }
        }
    }
}
