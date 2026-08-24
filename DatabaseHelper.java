package com.example.inventoryapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Single access point for the app's SQLite database.
 *
 * Holds two persistent tables:
 *   users            - login credentials
 *   inventory_items  - the warehouse stock shown in the grid
 *
 * All screens go through this helper so the SQL lives in one place.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "stocktrack.db";
    private static final int DATABASE_VERSION = 1;

    // --- users table ---
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";

    // --- inventory_items table ---
    private static final String TABLE_ITEMS = "inventory_items";
    private static final String COL_ITEM_ID = "_id";
    private static final String COL_ITEM_NAME = "name";
    private static final String COL_ITEM_QUANTITY = "quantity";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /** Runs once, the first time the database file is created. */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Username is UNIQUE so the same account can't be created twice.
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_ITEMS + " (" +
                COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ITEM_NAME + " TEXT NOT NULL, " +
                COL_ITEM_QUANTITY + " INTEGER NOT NULL)");
    }

    /** Simple drop-and-recreate on version bump (no migrations needed for this project). */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    // ------------------------------------------------------------------
    // Users
    // ------------------------------------------------------------------

    /** Returns true if a row with this exact username + password exists. */
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{username, password},
                null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    /** Returns true if the username is already taken (used before creating an account). */
    public boolean userExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USERNAME + " = ?",
                new String[]{username},
                null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    /** Inserts a new account. Returns true on success. */
    public boolean addUser(String username, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        long newRowId = db.insert(TABLE_USERS, null, values);
        return newRowId != -1;
    }

    // ------------------------------------------------------------------
    // Inventory items
    // ------------------------------------------------------------------

    /** Reads every inventory row for display in the grid. */
    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_ITEMS,
                new String[]{COL_ITEM_ID, COL_ITEM_NAME, COL_ITEM_QUANTITY},
                null, null, null, null,
                COL_ITEM_NAME + " ASC");
        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ITEM_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_NAME));
            int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ITEM_QUANTITY));
            items.add(new InventoryItem(id, name, quantity));
        }
        cursor.close();
        return items;
    }

    /** Adds a new item. Returns the new row id, or -1 on failure. */
    public long addItem(String name, int quantity) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_NAME, name);
        values.put(COL_ITEM_QUANTITY, quantity);
        return db.insert(TABLE_ITEMS, null, values);
    }

    /** Updates the quantity of a single item (used by the +/- steppers). */
    public void updateQuantity(long id, int newQuantity) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_QUANTITY, newQuantity);
        db.update(TABLE_ITEMS, values,
                COL_ITEM_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    /** Removes an item from the inventory. */
    public void deleteItem(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_ITEMS,
                COL_ITEM_ID + " = ?",
                new String[]{String.valueOf(id)});
    }
}
