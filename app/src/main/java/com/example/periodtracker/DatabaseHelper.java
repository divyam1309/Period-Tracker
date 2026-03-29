package com.example.periodtracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "periodtracker.db";
    public static final int DB_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE period_data(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "start_date TEXT," +
                "cycle_length INTEGER)");

        db.execSQL("CREATE TABLE symptoms(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "date TEXT," +
                "cramps INTEGER DEFAULT 0," +
                "headache INTEGER DEFAULT 0," +
                "mood_swings INTEGER DEFAULT 0," +
                "fatigue INTEGER DEFAULT 0," +
                "bloating INTEGER DEFAULT 0," +
                "back_pain INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE notes(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "date TEXT," +
                "note_text TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS period_data");
        db.execSQL("DROP TABLE IF EXISTS symptoms");
        db.execSQL("DROP TABLE IF EXISTS notes");
        onCreate(db);
    }

    // ---- Period Methods ----
    public long insertPeriod(String startDate, int cycleLength) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("start_date", startDate);
        values.put("cycle_length", cycleLength);
        return db.insert("period_data", null, values);
    }

    public Cursor getAllPeriods() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM period_data ORDER BY start_date DESC", null);
    }

    public Cursor getLastPeriod() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM period_data ORDER BY start_date DESC LIMIT 1", null);
    }

    public int getPeriodCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM period_data", null);
        c.moveToFirst();
        int count = c.getInt(0);
        c.close();
        return count;
    }

    public double getAverageCycleLength() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT AVG(cycle_length) FROM period_data", null);
        c.moveToFirst();
        double avg = c.getDouble(0);
        c.close();
        return avg;
    }

    public void deletePeriod(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("period_data", "id=?", new String[]{String.valueOf(id)});
    }

    // ---- Symptom Methods ----
    public long insertSymptoms(String date, boolean cramps, boolean headache,
                               boolean moodSwings, boolean fatigue, boolean bloating, boolean backPain) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("date", date);
        v.put("cramps", cramps ? 1 : 0);
        v.put("headache", headache ? 1 : 0);
        v.put("mood_swings", moodSwings ? 1 : 0);
        v.put("fatigue", fatigue ? 1 : 0);
        v.put("bloating", bloating ? 1 : 0);
        v.put("back_pain", backPain ? 1 : 0);
        return db.insert("symptoms", null, v);
    }

    public Cursor getAllSymptoms() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM symptoms ORDER BY date DESC", null);
    }

    // ---- Notes Methods ----
    public long insertNote(String date, String noteText) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("date", date);
        v.put("note_text", noteText);
        return db.insert("notes", null, v);
    }

    public Cursor getAllNotes() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM notes ORDER BY date DESC", null);
    }

    public void deleteNote(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("notes", "id=?", new String[]{String.valueOf(id)});
    }
}