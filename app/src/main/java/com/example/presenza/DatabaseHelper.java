package com.example.presenza;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {

    // The name of the database file.
    private static final String DATABASE_NAME = "PresenzaDB";
    // The version of the database.
    private static final int DATABASE_VERSION = 7;

    // The name of the table that stores class information.
    public static final String TABLE_CLASS = "classes";
    // The name of the column that stores the class ID.
    public static final String COL_CLASS_ID = "class_id";
    // The name of the column that stores the subject.
    public static final String COL_SUBJECT = "subject";
    // The name of the column that stores the class name.
    public static final String COL_CLASS_NAME = "class_name";

    // The name of the table that stores student information.
    public static final String TABLE_STUDENT = "students";
    // The name of the column that stores the student ID.
    public static final String COL_STUDENT_ID = "student_id";
    // The name of the column that stores the foreign key to the class table.
    public static final String COL_CLASS_FK = "class_fk_id";
    // The name of the column that stores the student's full name.
    public static final String COL_STUDENT_NAME = "student_name";
    // The name of the column that stores the student's number.
    public static final String COL_STUDENT_NUMBER = "student_number";
    // The name of the column that stores the student's first name.
    public static final String COL_FIRST_NAME = "first_name";
    // The name of the column that stores the student's last name.
    public static final String COL_LAST_NAME = "last_name";

    // The name of the table that stores user information.
    public static final String TABLE_USER = "users";
    // The name of the column that stores the user ID.
    public static final String COL_USER_ID = "user_id";
    // The name of the column that stores the user's email.
    public static final String COL_EMAIL = "email";
    // The name of the column that stores the user's password.
    public static final String COL_PASSWORD = "password";

    // The name of the table that stores attendance log information.
    public static final String TABLE_ATTENDANCE_LOG = "attendance_logs";
    // The name of the column that stores the log ID.
    public static final String COL_LOG_ID = "log_id";
    // The name of the column that stores the foreign key to the class table.
    public static final String COL_LOG_CLASS_FK = "class_fk_id";
    // The name of the column that stores the date of the attendance log.
    public static final String COL_DATE = "attendance_date";
    // The name of the column that stores the note for the attendance log.
    public static final String COL_NOTE = "note";

    // The name of the table that stores attendance detail information.
    public static final String TABLE_ATTENDANCE_DETAIL = "attendance_details";
    // The name of the column that stores the detail ID.
    public static final String COL_DETAIL_ID = "detail_id";
    // The name of the column that stores the foreign key to the attendance log table.
    public static final String COL_LOG_FK = "log_fk_id";
    // The name of the column that stores the foreign key to the student table.
    public static final String COL_DETAIL_STUDENT_FK = "student_fk_id";
    // The name of the column that stores the attendance status.
    public static final String COL_STATUS = "status";

    // SQL statement to create the class table.
    private static final String CREATE_CLASS_TABLE = "CREATE TABLE " + TABLE_CLASS + " (" +
            COL_CLASS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_SUBJECT + " TEXT NOT NULL, " +
            COL_CLASS_NAME + " TEXT NOT NULL UNIQUE" +
            ")";

    // SQL statement to create the student table.
    private static final String CREATE_STUDENT_TABLE = "CREATE TABLE " + TABLE_STUDENT + " (" +
            COL_STUDENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_CLASS_FK + " INTEGER NOT NULL, " +
            COL_STUDENT_NAME + " TEXT NOT NULL, " +
            COL_STUDENT_NUMBER + " TEXT, " +
            COL_FIRST_NAME + " TEXT, " +
            COL_LAST_NAME + " TEXT, " +
            "FOREIGN KEY (" + COL_CLASS_FK + ") REFERENCES " + TABLE_CLASS + "(" + COL_CLASS_ID + ")" +
            ")";

    // SQL statement to create the user table.
    private static final String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USER + " (" +
            COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_EMAIL + " TEXT UNIQUE NOT NULL, " +
            COL_PASSWORD + " TEXT NOT NULL" +
            ")";

    // SQL statement to create the attendance log table.
    private static final String CREATE_ATTENDANCE_LOG_TABLE = "CREATE TABLE " + TABLE_ATTENDANCE_LOG + " (" +
            COL_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_LOG_CLASS_FK + " INTEGER NOT NULL, " +
            COL_DATE + " TEXT NOT NULL, " +
            COL_NOTE + " TEXT, " +
            "UNIQUE (" + COL_LOG_CLASS_FK + ", " + COL_DATE + ") ON CONFLICT ABORT, " +
            "FOREIGN KEY (" + COL_LOG_CLASS_FK + ") REFERENCES " + TABLE_CLASS + "(" + COL_CLASS_ID + ")" +
            ")";

    // SQL statement to create the attendance detail table.
    private static final String CREATE_ATTENDANCE_DETAIL_TABLE = "CREATE TABLE " + TABLE_ATTENDANCE_DETAIL + " (" +
            COL_DETAIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_LOG_FK + " INTEGER NOT NULL, " +
            COL_DETAIL_STUDENT_FK + " INTEGER NOT NULL, " +
            COL_STATUS + " INTEGER NOT NULL, " +
            "UNIQUE (" + COL_LOG_FK + ", " + COL_DETAIL_STUDENT_FK + ") ON CONFLICT REPLACE, " +
            "FOREIGN KEY (" + COL_LOG_FK + ") REFERENCES " + TABLE_ATTENDANCE_LOG + "(" + COL_LOG_ID + "), " +
            "FOREIGN KEY (" + COL_DETAIL_STUDENT_FK + ") REFERENCES " + TABLE_STUDENT + "(" + COL_STUDENT_ID + ")" +
            ")";

    // Constructor for the database helper.
    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Called when the database is created for the first time.
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_CLASS_TABLE);
        db.execSQL(CREATE_STUDENT_TABLE);
        db.execSQL(CREATE_USER_TABLE);
        db.execSQL(CREATE_ATTENDANCE_LOG_TABLE);
        db.execSQL(CREATE_ATTENDANCE_DETAIL_TABLE);
    }

    // Called when the database needs to be upgraded.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 7) {
            // Add the new columns to the students table
            db.execSQL("ALTER TABLE " + TABLE_STUDENT + " ADD COLUMN " + COL_FIRST_NAME + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_STUDENT + " ADD COLUMN " + COL_LAST_NAME + " TEXT");

            // Add the new column to the attendance_logs table
            db.execSQL("ALTER TABLE " + TABLE_ATTENDANCE_LOG + " ADD COLUMN " + COL_NOTE + " TEXT");
        }
    }
}
