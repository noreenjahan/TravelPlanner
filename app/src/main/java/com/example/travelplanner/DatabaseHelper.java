package com.example.travelplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "travel.db";
    private static final int DB_VERSION = 3;
    private static final String TABLE = "trips";
    private static final String USERS = "users";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "destination TEXT, "
                + "start_date TEXT, "
                + "end_date TEXT, "
                + "budget INTEGER)");
        createUsersTable(db);
        createChecklistTable(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createUsersTable(db); // keeps existing trips
        }
        if (oldVersion < 3) {
            createChecklistTable(db);
        }

    }

    private void createUsersTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + USERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT, "
                + "email TEXT UNIQUE, "
                + "password TEXT)");
    }

    // ---------- USERS ----------
    private static final String CHECKLIST = "checklist";
    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM " + USERS + " WHERE email=?",
                new String[]{email.toLowerCase()});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public boolean registerUser(String name, String email, String password) {
        if (emailExists(email)) return false;
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email.toLowerCase());
        values.put("password", password);
        return getWritableDatabase().insert(USERS, null, values) != -1;
    }

    public boolean checkPassword(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM " + USERS + " WHERE email=? AND password=?",
                new String[]{email.toLowerCase(), password});
        boolean ok = c.moveToFirst();
        c.close();
        return ok;
    }

    public boolean updatePassword(String email, String newPassword) {
        ContentValues values = new ContentValues();
        values.put("password", newPassword);
        return getWritableDatabase().update(USERS, values, "email=?",
                new String[]{email.toLowerCase()}) > 0;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT name FROM " + USERS + " WHERE email=?",
                new String[]{email.toLowerCase()});
        String name = c.moveToFirst() ? c.getString(0) : "";
        c.close();
        return name;
    }

    // ---------- TRIPS ----------

    public long addTrip(String destination, String start, String end, int budget) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("destination", destination);
        values.put("start_date", start);
        values.put("end_date", end);
        values.put("budget", budget);
        return db.insert(TABLE, null, values);
    }

    public List<Trip> getAllTrips() {
        List<Trip> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY start_date ASC", null);
        while (c.moveToNext()) {
            list.add(new Trip(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("destination")),
                    c.getString(c.getColumnIndexOrThrow("start_date")),
                    c.getString(c.getColumnIndexOrThrow("end_date")),
                    c.getInt(c.getColumnIndexOrThrow("budget"))));
        }
        c.close();
        return list;
    }

    public int updateTrip(int id, String destination, String start, String end, int budget) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("destination", destination);
        values.put("start_date", start);
        values.put("end_date", end);
        values.put("budget", budget);
        return db.update(TABLE, values, "id=?", new String[]{String.valueOf(id)});
    }

    public int deleteTrip(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE, "id=?", new String[]{String.valueOf(id)});
    }
    // Replaces all local trips with the given list (keeps the cloud ids)
    public void replaceAllTrips(List<Trip> trips) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, null, null);
        for (Trip t : trips) {
            ContentValues values = new ContentValues();
            values.put("id", t.getId());
            values.put("destination", t.getDestination());
            values.put("start_date", t.getStartDate());
            values.put("end_date", t.getEndDate());
            values.put("budget", t.getBudget());
            db.insert(TABLE, null, values);
        }
    }
    private void createChecklistTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + CHECKLIST + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "item TEXT, "
                + "done INTEGER DEFAULT 0)");
    }

    public void addChecklistItem(String item) {
        ContentValues values = new ContentValues();
        values.put("item", item);
        values.put("done", 0);
        getWritableDatabase().insert(CHECKLIST, null, values);
    }

    public List<ChecklistItem> getChecklist() {
        List<ChecklistItem> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, item, done FROM " + CHECKLIST + " ORDER BY done ASC, id ASC", null);
        while (c.moveToNext()) {
            list.add(new ChecklistItem(c.getInt(0), c.getString(1), c.getInt(2) == 1));
        }
        c.close();
        return list;
    }

    public void setChecklistDone(int id, boolean done) {
        ContentValues values = new ContentValues();
        values.put("done", done ? 1 : 0);
        getWritableDatabase().update(CHECKLIST, values, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteChecklistItem(int id) {
        getWritableDatabase().delete(CHECKLIST, "id=?", new String[]{String.valueOf(id)});
    }

}