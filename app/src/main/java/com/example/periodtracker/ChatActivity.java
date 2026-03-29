package com.example.periodtracker;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {

    private LinearLayout chatContainer;
    private EditText chatInput;
    private ScrollView chatScrollView;
    private DatabaseHelper db;
    private boolean isAwaitingCycleLength = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        db = new DatabaseHelper(this);
        chatContainer = findViewById(R.id.chatContainer);
        chatInput = findViewById(R.id.chatInput);
        chatScrollView = findViewById(R.id.chatScrollView);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnSend).setOnClickListener(v -> {
            String message = chatInput.getText().toString().trim();
            if (!message.isEmpty()) {
                addMessage(message, true);
                chatInput.setText("");
                generateBotResponse(message);
            }
        });

        // Welcome message
        new Handler().postDelayed(() -> {
            int count = db.getPeriodCount();
            if (count == 0) {
                addMessage("Hi there, I'm your personal health assistant 🌸. It looks like we're just getting started! Whenever you're ready, simply let me know 'my period started today', and I'll take care of the tracking for you. I'm here to support you. ✨", false);
            } else {
                addMessage("Welcome back! I'm here to support you 🌸. You can ask me about your cycle, check your predictions (like 'when is my next period'), or log a new cycle. How can I help you feel your best today? ✨", false);
            }
        }, 500);
    }

    private void addMessage(String text, boolean isUser) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(15);
        textView.setPadding(36, 24, 36, 24);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = 20;

        if (isUser) {
            textView.setTextColor(0xFFFFFFFF);
            textView.setBackgroundResource(R.drawable.btn_primary_bg);
            params.gravity = Gravity.END;
            params.leftMargin = 100;
        } else {
            textView.setTextColor(0xFF2D2D3A);
            textView.setBackgroundResource(R.drawable.card_bg);
            textView.setElevation(4f);
            params.gravity = Gravity.START;
            params.rightMargin = 100;
        }

        textView.setLayoutParams(params);
        chatContainer.addView(textView);

        // Scroll to bottom
        chatScrollView.post(() -> chatScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void generateBotResponse(String input) {
        input = input.toLowerCase();
        String response = "";

        if (isAwaitingCycleLength) {
            try {
                int cycleLength = Integer.parseInt(input);
                if (cycleLength > 15 && cycleLength < 45) {
                    SharedPreferences prefs = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);
                    prefs.edit().putInt("default_cycle_length", cycleLength).apply();
                    
                    String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                    db.insertPeriod(today, cycleLength);
                    
                    Calendar nextCal = Calendar.getInstance();
                    nextCal.add(Calendar.DAY_OF_MONTH, cycleLength);
                    String nextDateStr = new SimpleDateFormat("dd MMM", Locale.getDefault()).format(nextCal.getTime());
                    
                    response = "Got it! I've logged your period starting today cycle length of " + cycleLength + " days. Your next period is predicted around " + nextDateStr + ". I'll track it from now on! 💖";
                    isAwaitingCycleLength = false;
                } else {
                    response = "That cycle length seems a bit unusual. Please enter a valid number of days (usually between 21 and 35).";
                }
            } catch (NumberFormatException e) {
                response = "Please just reply with a number (for example: 28). How many days is your usual cycle?";
            }
        } 
        else if (input.contains("started") || input.contains("got my period") || input.contains("start period")) {
            int count = db.getPeriodCount();
            if (count == 0) {
                response = "Okay, I will log your period starting today! Since this is the first time, could you tell me your average cycle length in days? (Usually 28)";
                isAwaitingCycleLength = true;
            } else {
                SharedPreferences prefs = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);
                int cycleLength = prefs.getInt("default_cycle_length", 28);
                
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                db.insertPeriod(today, cycleLength);
                
                Calendar nextCal = Calendar.getInstance();
                nextCal.add(Calendar.DAY_OF_MONTH, cycleLength);
                String nextDateStr = new SimpleDateFormat("dd MMM", Locale.getDefault()).format(nextCal.getTime());
                
                response = "All logged! Period started today. I predict your next cycle will start around " + nextDateStr + ". Drink lots of water and rest well! 🍵";
            }
        }
        else if (input.contains("next") && (input.contains("period") || input.contains("cycle"))) {
            Cursor cursor = db.getLastPeriod();
            if (cursor != null && cursor.moveToFirst()) {
                try {
                    String lastDate = cursor.getString(cursor.getColumnIndexOrThrow("start_date"));
                    int cycleLength = cursor.getInt(cursor.getColumnIndexOrThrow("cycle_length"));

                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    Date lastPeriod = sdf.parse(lastDate);

                    Calendar nextCal = Calendar.getInstance();
                    nextCal.setTime(lastPeriod);
                    nextCal.add(Calendar.DAY_OF_MONTH, cycleLength);

                    String nextDateStr = new SimpleDateFormat("dd MMM", Locale.getDefault()).format(nextCal.getTime());
                    response = "Based on your logs, your next period should start around " + nextDateStr + ".";
                } catch (Exception e) {
                    response = "I had trouble reading your data, sorry about that!";
                }
                cursor.close();
            } else {
                response = "You haven't logged any periods yet. You can just tell me 'my period started today' and I'll log it for you!";
            }
        }
        else if (input.contains("hello") || input.contains("hi") || input.contains("hey")) {
            response = "Hi there! How are you feeling today?";
        } else if (input.contains("cramp") || input.contains("pain") || input.contains("hurt")) {
            response = "I'm sorry you're in pain 😣. For cramps, trying a heating pad on your lower belly, taking a warm bath, or gentle stretching can help. Over-the-counter pain relievers like ibuprofen might also work.";
        } else if (input.contains("late") || input.contains("missed")) {
            response = "A late period can be caused by many factors: stress, changes in weight, sleep changes, or hormonal imbalances. If it's more than a week late, you might want to take a pregnancy test or consult your doctor.";
        } else if (input.contains("mood") || input.contains("sad") || input.contains("angry")) {
            response = "Mood swings are very common due to hormonal changes in your cycle. Remember to be kind to yourself! Getting enough sleep, light exercise, and eating balanced meals can help stabilize your mood. 💖";
        } else if (input.contains("heavy") || input.contains("bleed")) {
            response = "If your flow is much heavier than your usual pattern, making you change pads/tampons every hour, or lasts longer than 7 days, it's best to consult a healthcare professional. Stay hydrated!";
        } else if (input.contains("thank")) {
            response = "You're very welcome! If you have any more questions, feel free to ask. Take care! ✨";
        } else {
            response = "I'm still learning! You can ask me 'when is my next period' or tell me 'my period started today'.";
        }

        // Add a slight delay to simulate typing
        String finalResponse = response;
        new Handler().postDelayed(() -> addMessage(finalResponse, false), 800);
    }
}
