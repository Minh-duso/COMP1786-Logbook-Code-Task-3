package com.example.contactdatabases;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "contact_details"; // <-- KHÔNG có .db
    private static final String TABLE_NAME = "contacts";

    private static final String ID_COLUMN_NAME = "person_id";
    private static final String NAME_COLUMN_NAME = "name";
    private static final String DOB_COLUMN_NAME = "dob";
    private static final String EMAIL_COLUMN_NAME = "email";
    private static final String AVATAR_COLUMN_NAME = "avatar";
    private SQLiteDatabase database;

    // ✅ có cột avatar
    private static final String DATABASE_CREATE_QUERY =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    ID_COLUMN_NAME + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    NAME_COLUMN_NAME + " TEXT, " +
                    DOB_COLUMN_NAME + " TEXT, " +
                    EMAIL_COLUMN_NAME + " TEXT, " +
                    AVATAR_COLUMN_NAME + " TEXT);";

    public DatabaseHelper(Context context) {
        // Tăng version lên 2 để buộc Android rebuild DB
        super(context, DATABASE_NAME, null, 2);
        database = getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(DATABASE_CREATE_QUERY);
        Log.d("DatabaseHelper", "✅ Created table with avatar column");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
        Log.w(this.getClass().getName(),
                TABLE_NAME + " upgraded to version " + newVersion + " - recreated with avatar");
    }

    public long insertDetails(String name, String dob, String email, String avatar) {
        ContentValues rowValues = new ContentValues();
        rowValues.put(NAME_COLUMN_NAME, name);
        rowValues.put(DOB_COLUMN_NAME, dob);
        rowValues.put(EMAIL_COLUMN_NAME, email);
        rowValues.put(AVATAR_COLUMN_NAME, avatar);
        return database.insertOrThrow(TABLE_NAME, null, rowValues);
    }

    public String[][] getAllDetailsArray() {
        Cursor results = database.query(
                TABLE_NAME,
                new String[]{NAME_COLUMN_NAME, DOB_COLUMN_NAME, EMAIL_COLUMN_NAME, AVATAR_COLUMN_NAME},
                null, null, null, null, NAME_COLUMN_NAME);

        int count = results.getCount();
        String[][] data = new String[count][4];
        int i = 0;

        if (results.moveToFirst()) {
            do {
                data[i][0] = results.getString(0);
                data[i][1] = results.getString(1);
                data[i][2] = results.getString(2);
                data[i][3] = results.getString(3);
                i++;
            } while (results.moveToNext());
        }

        results.close();
        return data;
    }

    public boolean deleteContactByEmail(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NAME, EMAIL_COLUMN_NAME + "=?", new String[]{email});
        db.close();
        return rows > 0;
    }
}
