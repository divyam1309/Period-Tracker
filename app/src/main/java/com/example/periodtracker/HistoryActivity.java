package com.example.periodtracker;

import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    LinearLayout historyContainer;
    TextView emptyText;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = new DatabaseHelper(this);
        historyContainer = findViewById(R.id.historyContainer);
        emptyText = findViewById(R.id.emptyText);

        loadHistory();
    }

    private void loadHistory() {
        Cursor cursor = db.getAllPeriods();
        if (cursor != null && cursor.getCount() > 0) {
            emptyText.setVisibility(View.GONE);
            int index = 0;
            while (cursor.moveToNext()) {
                String date = cursor.getString(cursor.getColumnIndexOrThrow("start_date"));
                int cycle = cursor.getInt(cursor.getColumnIndexOrThrow("cycle_length"));

                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setBackgroundResource(R.drawable.card_bg);
                card.setElevation(8f);
                card.setPadding(48, 40, 48, 40);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                params.bottomMargin = 24;
                card.setLayoutParams(params);

                LinearLayout headerRow = new LinearLayout(this);
                headerRow.setOrientation(LinearLayout.HORIZONTAL);
                headerRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView numLabel = new TextView(this);
                numLabel.setText("#" + (index + 1));
                numLabel.setTextSize(13);
                numLabel.setTextColor(0xFFA855F7); // Purple accent
                numLabel.setTypeface(null, android.graphics.Typeface.BOLD);
                headerRow.addView(numLabel);

                View spacer = new View(this);
                spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1));
                headerRow.addView(spacer);

                TextView dateLabel = new TextView(this);
                dateLabel.setText("📅 " + date);
                dateLabel.setTextSize(15);
                dateLabel.setTextColor(0xFF2D2D3A);
                dateLabel.setTypeface(null, android.graphics.Typeface.BOLD);
                headerRow.addView(dateLabel);

                card.addView(headerRow);

                TextView cycleLabel = new TextView(this);
                cycleLabel.setText("Cycle length: " + cycle + " days");
                cycleLabel.setTextSize(13);
                cycleLabel.setTextColor(0xFF8E8E9A);
                cycleLabel.setPadding(0, 12, 0, 0);
                card.addView(cycleLabel);

                historyContainer.addView(card);
                index++;
            }
            cursor.close();
        } else {
            emptyText.setVisibility(View.VISIBLE);
        }
    }
}