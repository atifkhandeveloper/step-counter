package com.myspps.stepcounter.DB;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;


public class MySQLiteHelper extends SQLiteOpenHelper {
    public static final String COLUMN_CALORIES = "calories";
    public static final String COLUMN_DAY_OF_MONTH = "dayofmonth";
    public static final String COLUMN_DAY_OF_WEEK = "dayofweek";
    public static final String COLUMN_DAY_OF_YEAR = "dayofyear";
    public static final String COLUMN_DISTENCE = "distence";
    public static final String COLUMN_HOURS = "hours";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_MINUTS = "minutes";
    public static final String COLUMN_MONTH = "month";
    public static final String COLUMN_STEPS = "steps";
    public static final String COLUMN_STEPS_FOR_WEEKVIEW = "forweekviewsteps";
    public static final String COLUMN_WEEK = "week";
    public static final String COLUMN_YRAR = "year";
    private static final String DATABASE_CREATE = "create table Dite(_id INTEGER primary key autoincrement, minutes INTEGER not null,hours INTEGER not null,dayofweek INTEGER not null,dayofmonth INTEGER not null,week INTEGER not null,month INTEGER not null,year INTEGER not null,steps INTEGER not null,calories REAL  null,distence REAL  not null , forweekviewsteps INTEGER not null,dayofyear INTEGER not null);";
    private static final String DATABASE_NAME = "PEDO.db";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_DITE = "Dite";

    @Override 
    public void onOpen(SQLiteDatabase sQLiteDatabase) {
        super.onOpen(sQLiteDatabase);
        sQLiteDatabase.disableWriteAheadLogging();
    }

    public MySQLiteHelper(Context context) {
        super(context, DATABASE_NAME, (SQLiteDatabase.CursorFactory) null, 1);
    }

    @Override 
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL(DATABASE_CREATE);
    }

    @Override 
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        String name = MySQLiteHelper.class.getName();
        Log.w(name, "Upgrading database from version " + i + " to " + i2 + ", which will destroy all old data");
    }
}
