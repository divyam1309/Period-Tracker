package com.example.periodtracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotesActivity extends AppCompatActivity {

    EditText noteInput;
    Button saveNoteBtn;
    LinearLayout notesContainer;
    TextView emptyText;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        db = new DatabaseHelper(this);
        noteInput = findViewById(R.id.noteInput);
        saveNoteBtn = findViewById(R.id.saveNoteBtn);
        notesContainer = findViewById(R.id.notesContainer);
        emptyText = findViewById(R.id.emptyNotesText);

        // Bottom navigation
        findViewById(R.id.navCycle).setOnClickListener(v -> navTo(DashboardActivity.class));
        findViewById(R.id.navCalendar).setOnClickListener(v -> navTo(CalendarActivity.class));
        findViewById(R.id.navReports).setOnClickListener(v -> navTo(StatisticsActivity.class));
        findViewById(R.id.fabAdd).setOnClickListener(v -> navTo(LogPeriodActivity.class));

        saveNoteBtn.setOnClickListener(v -> {
            String text = noteInput.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, "Please write a note first", Toast.LENGTH_SHORT).show();
                return;
            }
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            db.insertNote(today, text);
            noteInput.setText("");
            Toast.makeText(this, "Note saved! ✓", Toast.LENGTH_SHORT).show();
            loadNotes();
        });

        loadNotes();
    }

    private void navTo(Class<?> cls) {
        startActivity(new Intent(this, cls));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void loadNotes() {
        notesContainer.removeAllViews();
        Cursor cursor = db.getAllNotes();
        if (cursor != null && cursor.getCount() > 0) {
            emptyText.setVisibility(View.GONE);
            while (cursor.moveToNext()) {
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String text = cursor.getString(cursor.getColumnIndexOrThrow("note_text"));
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));

                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setBackgroundResource(R.drawable.card_bg);
                card.setElevation(8f);
                card.setPadding(48, 36, 48, 36);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                params.bottomMargin = 20;
                card.setLayoutParams(params);

                TextView dateLabel = new TextView(this);
                dateLabel.setText("📅 " + date);
                dateLabel.setTextSize(11);
                dateLabel.setTextColor(0xFF8E8E9A);
                card.addView(dateLabel);

                TextView noteText = new TextView(this);
                noteText.setText(text);
                noteText.setTextSize(14);
                noteText.setTextColor(0xFF2D2D3A);
                noteText.setPadding(0, 12, 0, 12);
                card.addView(noteText);

                TextView deleteBtn = new TextView(this);
                deleteBtn.setText("Delete");
                deleteBtn.setTextSize(12);
                deleteBtn.setTextColor(0xFFEC4899);
                deleteBtn.setGravity(Gravity.END);
                deleteBtn.setOnClickListener(v -> {
                    db.deleteNote(id);
                    loadNotes();
                });
                card.addView(deleteBtn);

                notesContainer.addView(card);
            }
            cursor.close();
        } else {
            emptyText.setVisibility(View.VISIBLE);
        }
    }
}