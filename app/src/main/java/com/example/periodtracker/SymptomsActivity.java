package com.example.periodtracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SymptomsActivity extends AppCompatActivity {

    CheckBox cbCramps, cbHeadache, cbMoodSwings, cbFatigue, cbBloating, cbBackPain;
    Button saveBtn;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_symptoms);

        db = new DatabaseHelper(this);

        cbCramps = findViewById(R.id.cbCramps);
        cbHeadache = findViewById(R.id.cbHeadache);
        cbMoodSwings = findViewById(R.id.cbMoodSwings);
        cbFatigue = findViewById(R.id.cbFatigue);
        cbBloating = findViewById(R.id.cbBloating);
        cbBackPain = findViewById(R.id.cbBackPain);
        saveBtn = findViewById(R.id.saveSymptomsBtn);

        saveBtn.setOnClickListener(v -> {
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            db.insertSymptoms(today,
                    cbCramps.isChecked(),
                    cbHeadache.isChecked(),
                    cbMoodSwings.isChecked(),
                    cbFatigue.isChecked(),
                    cbBloating.isChecked(),
                    cbBackPain.isChecked());
            Toast.makeText(this, "Symptoms saved for today! ✓", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}