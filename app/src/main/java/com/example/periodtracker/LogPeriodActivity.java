package com.example.periodtracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class LogPeriodActivity extends AppCompatActivity {

    EditText cycleLength;
    TextView selectedDateText;
    Button saveBtn, pickDateBtn;
    DatabaseHelper db;
    String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_period);

        selectedDateText = findViewById(R.id.selectedDateText);
        cycleLength = findViewById(R.id.cycleLength);
        saveBtn = findViewById(R.id.saveBtn);
        pickDateBtn = findViewById(R.id.pickDateBtn);

        db = new DatabaseHelper(this);

        pickDateBtn.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                Calendar picked = Calendar.getInstance();
                picked.set(year, month, day);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                selectedDate = sdf.format(picked.getTime());
                selectedDateText.setText("Selected: " + selectedDate);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        saveBtn.setOnClickListener(v -> {
            String cycleLenStr = cycleLength.getText().toString().trim();

            if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Please select a start date", Toast.LENGTH_SHORT).show();
                return;
            }
            if (cycleLenStr.isEmpty()) {
                Toast.makeText(this, "Please enter cycle length", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int cycle = Integer.parseInt(cycleLenStr);
                if (cycle < 15 || cycle > 60) {
                    Toast.makeText(this, "Cycle length should be between 15-60 days", Toast.LENGTH_SHORT).show();
                    return;
                }
                db.insertPeriod(selectedDate, cycle);
                Toast.makeText(this, "Period logged successfully! ✓", Toast.LENGTH_SHORT).show();
                finish();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Enter a valid number", Toast.LENGTH_SHORT).show();
            }
        });
    }
}