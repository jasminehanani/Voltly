package com.example.wattwise;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.Calendar;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "WattWise.db";
    private static final int DATABASE_VERSION = 3;

    private static final String TABLE_BILLS = "bills";

    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_YEAR = "year";
    private static final String COL_UNITS = "units";
    private static final String COL_TOTAL = "total_charges";
    private static final String COL_REBATE = "rebate";
    private static final String COL_FINAL = "final_cost";

    private static final String COL_CREATED = "created_at";
    private static final String COL_UPDATED = "updated_at";
    private static final String COL_UPDATE_COUNT = "update_count";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    private int getCurrentYear() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_YEAR + " INTEGER NOT NULL, " +
                COL_UNITS + " INTEGER, " +
                COL_TOTAL + " REAL, " +
                COL_REBATE + " INTEGER, " +
                COL_FINAL + " REAL, " +
                COL_CREATED + " INTEGER NOT NULL DEFAULT 0, " +
                COL_UPDATED + " INTEGER NOT NULL DEFAULT 0, " +
                COL_UPDATE_COUNT + " INTEGER NOT NULL DEFAULT 0)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        if (oldVersion < 2) {

            db.execSQL(
                    "ALTER TABLE " + TABLE_BILLS +
                            " ADD COLUMN " + COL_CREATED +
                            " INTEGER NOT NULL DEFAULT 0"
            );

            db.execSQL(
                    "ALTER TABLE " + TABLE_BILLS +
                            " ADD COLUMN " + COL_UPDATED +
                            " INTEGER NOT NULL DEFAULT 0"
            );

            db.execSQL(
                    "ALTER TABLE " + TABLE_BILLS +
                            " ADD COLUMN " + COL_UPDATE_COUNT +
                            " INTEGER NOT NULL DEFAULT 0"
            );

            long currentTime = System.currentTimeMillis();

            db.execSQL(
                    "UPDATE " + TABLE_BILLS +
                            " SET " + COL_CREATED + " = ?, " +
                            COL_UPDATED + " = ?, " +
                            COL_UPDATE_COUNT + " = 0",
                    new Object[]{currentTime, currentTime}
            );
        }

        if (oldVersion < 3) {

            int currentYear = getCurrentYear();

            db.execSQL(
                    "ALTER TABLE " + TABLE_BILLS +
                            " ADD COLUMN " + COL_YEAR +
                            " INTEGER NOT NULL DEFAULT " + currentYear
            );

            db.execSQL(
                    "UPDATE " + TABLE_BILLS +
                            " SET " + COL_YEAR + " = ?",
                    new Object[]{currentYear}
            );
        }
    }

    public boolean billExists(String month, int year) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_BILLS,
                new String[]{COL_ID},
                COL_MONTH + "=? AND " + COL_YEAR + "=?",
                new String[]{month, String.valueOf(year)},
                null,
                null,
                null
        );

        boolean exists = cursor.moveToFirst();

        cursor.close();

        return exists;
    }

    public boolean billExists(String month) {
        return billExists(month, getCurrentYear());
    }

    public long getBillUpdatedAt(String month, int year) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_BILLS,
                new String[]{COL_UPDATED},
                COL_MONTH + "=? AND " + COL_YEAR + "=?",
                new String[]{month, String.valueOf(year)},
                null,
                null,
                null
        );

        long updatedAt = 0;

        if (cursor.moveToFirst()) {
            updatedAt = cursor.getLong(0);
        }

        cursor.close();

        return updatedAt;
    }

    public long getBillUpdatedAt(String month) {
        return getBillUpdatedAt(month, getCurrentYear());
    }

    public long saveBill(
            String month,
            int year,
            int units,
            double totalCharges,
            int rebate,
            double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.query(
                TABLE_BILLS,
                new String[]{COL_ID, COL_UPDATE_COUNT},
                COL_MONTH + "=? AND " + COL_YEAR + "=?",
                new String[]{month, String.valueOf(year)},
                null,
                null,
                null
        );

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_YEAR, year);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        long currentTime = System.currentTimeMillis();
        long result;

        try {

            if (cursor.moveToFirst()) {

                int id = cursor.getInt(0);
                int updateCount = cursor.getInt(1);

                // Update existing bill
                values.put(COL_UPDATED, currentTime);
                values.put(COL_UPDATE_COUNT, updateCount + 1);

                result = db.update(
                        TABLE_BILLS,
                        values,
                        COL_ID + "=?",
                        new String[]{String.valueOf(id)}
                );

            } else {

                values.put(COL_CREATED, currentTime);
                values.put(COL_UPDATED, currentTime);
                values.put(COL_UPDATE_COUNT, 0);

                result = db.insert(
                        TABLE_BILLS,
                        null,
                        values
                );
            }

        } finally {
            cursor.close();
        }

        return result;
    }

    public long saveBill(
            String month,
            int units,
            double totalCharges,
            int rebate,
            double finalCost) {

        return saveBill(
                month,
                getCurrentYear(),
                units,
                totalCharges,
                rebate,
                finalCost
        );
    }

    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        String monthOrder =
                "CASE " + COL_MONTH +
                        " WHEN 'January' THEN 1" +
                        " WHEN 'February' THEN 2" +
                        " WHEN 'March' THEN 3" +
                        " WHEN 'April' THEN 4" +
                        " WHEN 'May' THEN 5" +
                        " WHEN 'June' THEN 6" +
                        " WHEN 'July' THEN 7" +
                        " WHEN 'August' THEN 8" +
                        " WHEN 'September' THEN 9" +
                        " WHEN 'October' THEN 10" +
                        " WHEN 'November' THEN 11" +
                        " WHEN 'December' THEN 12" +
                        " ELSE 13 END ASC";

        return db.query(
                TABLE_BILLS,
                null,
                null,
                null,
                null,
                null,
                COL_YEAR + " DESC, " + monthOrder
        );
    }

    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    public int getBillYear(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_BILLS,
                new String[]{COL_YEAR},
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        int year = getCurrentYear();

        if (cursor.moveToFirst()) {
            year = cursor.getInt(0);
        }

        cursor.close();

        return year;
    }

    public int updateBill(
            int id,
            String month,
            int year,
            int units,
            double totalCharges,
            int rebate,
            double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.query(
                TABLE_BILLS,
                new String[]{COL_UPDATE_COUNT},
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        int updateCount = 0;

        try {

            if (cursor.moveToFirst()) {
                updateCount = cursor.getInt(0);
            } else {
                return 0;
            }

        } finally {
            cursor.close();
        }

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_YEAR, year);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        values.put(COL_UPDATED, System.currentTimeMillis());
        values.put(COL_UPDATE_COUNT, updateCount + 1);

        return db.update(
                TABLE_BILLS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }

    public int updateBill(
            int id,
            String month,
            int units,
            double totalCharges,
            int rebate,
            double finalCost) {

        int existingYear = getBillYear(id);

        return updateBill(
                id,
                month,
                existingYear,
                units,
                totalCharges,
                rebate,
                finalCost
        );
    }

    public int deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_BILLS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }
}