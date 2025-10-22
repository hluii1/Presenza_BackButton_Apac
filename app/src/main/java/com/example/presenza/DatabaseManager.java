package com.example.presenza;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    // Helper class to manage database creation and version management.
    private DatabaseHelper dbHelper;
    // The database object.
    private SQLiteDatabase database;

    // Constructor to initialize the database helper.
    public DatabaseManager(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Data class to hold class information.
    public static class ClassData {
        public long id;
        public String subject;
        public String className;

        public ClassData(long id, String subject, String className) {
            this.id = id;
            this.subject = subject;
            this.className = className;
        }
    }

    // Data class to hold student information.
    public static class StudentData {
        public long id;
        public String name;
        public String number;
        public String firstName;
        public String lastName;
        public long classFkId;

        public StudentData(long id, String name, String number, String firstName, String lastName, long classFkId) {
            this.id = id;
            this.name = name;
            this.number = number;
            this.firstName = firstName;
            this.lastName = lastName;
            this.classFkId = classFkId;
        }

        public StudentData(long id, String name, String number, long classFkId) {
            this(id, name, number, "", "", classFkId);
        }
    }

    // Data class to hold attendance log header information.
    public static class AttendanceLogHeader {
        public long id;
        public long classFkId;
        public String date;
        public String note;

        public AttendanceLogHeader(long id, long classFkId, String date, String note) {
            this.id = id;
            this.classFkId = classFkId;
            this.date = date;
            this.note = note;
        }

        public AttendanceLogHeader(long classFkId, String date, String note) {
            this(-1, classFkId, date, note);
        }
    }

    // Data class to hold attendance detail information.
    public static class AttendanceDetail {
        public long studentFkId;
        public int status;
        public long logFkId;

        public AttendanceDetail(long logFkId, long studentFkId, int status) {
            this.logFkId = logFkId;
            this.studentFkId = studentFkId;
            this.status = status;
        }
    }

    // Opens the database for writing.
    public void open() {
        database = dbHelper.getWritableDatabase();
    }

    // Closes the database if it is open.
    public void close() {
        if (database != null && database.isOpen()) {
            dbHelper.close();
        }
    }

    // Registers a new user in the database.
    public long registerUser(String email, String password) {
        long newRowId = -1;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_EMAIL, email.trim());
        values.put(DatabaseHelper.COL_PASSWORD, password);
        try {
            newRowId = db.insert(DatabaseHelper.TABLE_USER, null, values);
        } finally {
            db.close();
        }
        return newRowId;
    }

    // Checks if the given email and password are valid.
    public boolean checkLoginCredentials(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        boolean isValid = false;
        try {
            cursor = db.query(DatabaseHelper.TABLE_USER, new String[]{DatabaseHelper.COL_USER_ID}, "email = ? AND password = ?", new String[]{email, password}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                isValid = true;
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return isValid;
    }

    // Checks if the given email is already registered.
    public boolean isEmailRegistered(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        boolean isRegistered = false;
        try {
            cursor = db.query(DatabaseHelper.TABLE_USER, new String[]{DatabaseHelper.COL_USER_ID}, "email = ?", new String[]{email}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                isRegistered = true;
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return isRegistered;
    }

    // Updates the password for a given email.
    public boolean updateUserPassword(String email, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_PASSWORD, newPassword);
        int rowsAffected = 0;
        try {
            rowsAffected = db.update(DatabaseHelper.TABLE_USER, values, "email = ?", new String[]{email});
        } finally {
            db.close();
        }
        return rowsAffected > 0;
    }

    // Inserts a new class into the database.
    public long insertClass(String subject, String className) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_SUBJECT, subject);
        values.put(DatabaseHelper.COL_CLASS_NAME, className);
        long classId = -1;
        try {
            classId = db.insert(DatabaseHelper.TABLE_CLASS, null, values);
        } finally {
            db.close();
        }
        return classId;
    }

    // Inserts a list of new students into the database.
    public void insertNewStudents(long classFkId, List<StudentData> studentList) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (StudentData student : studentList) {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_CLASS_FK, classFkId);
                values.put(DatabaseHelper.COL_STUDENT_NAME, student.name);
                values.put(DatabaseHelper.COL_STUDENT_NUMBER, student.number);
                values.put(DatabaseHelper.COL_FIRST_NAME, student.firstName);
                values.put(DatabaseHelper.COL_LAST_NAME, student.lastName);
                db.insert(DatabaseHelper.TABLE_STUDENT, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // Retrieves all classes from the database.
    public List<ClassData> getAllClasses() {
        List<ClassData> classList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_CLASS, new String[]{DatabaseHelper.COL_CLASS_ID, DatabaseHelper.COL_SUBJECT, DatabaseHelper.COL_CLASS_NAME}, null, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    classList.add(new ClassData(cursor.getLong(0), cursor.getString(1), cursor.getString(2)));
                } while (cursor.moveToNext());
            }
        } finally {
            db.close();
        }
        return classList;
    }

    // Retrieves all students from the database.
    public List<StudentData> getAllStudents() {
        List<StudentData> studentList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_STUDENT, new String[]{DatabaseHelper.COL_STUDENT_ID, DatabaseHelper.COL_STUDENT_NAME, DatabaseHelper.COL_STUDENT_NUMBER, DatabaseHelper.COL_CLASS_FK, DatabaseHelper.COL_FIRST_NAME, DatabaseHelper.COL_LAST_NAME}, null, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    studentList.add(new StudentData(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getString(4), cursor.getString(5), cursor.getLong(3)));
                } while (cursor.moveToNext());
            }
        } finally {
            db.close();
        }
        return studentList;
    }

    // Retrieves all attendance logs from the database.
    public List<AttendanceLogHeader> getAllAttendanceLogs() {
        List<AttendanceLogHeader> logList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_ATTENDANCE_LOG, new String[]{DatabaseHelper.COL_LOG_ID, DatabaseHelper.COL_LOG_CLASS_FK, DatabaseHelper.COL_DATE, DatabaseHelper.COL_NOTE}, null, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    logList.add(new AttendanceLogHeader(cursor.getLong(0), cursor.getLong(1), cursor.getString(2), cursor.getString(3)));
                } while (cursor.moveToNext());
            }
        } finally {
            db.close();
        }
        return logList;
    }

    // Retrieves all attendance details from the database.
    public List<AttendanceDetail> getAllAttendanceDetails() {
        List<AttendanceDetail> detailList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_ATTENDANCE_DETAIL, new String[]{DatabaseHelper.COL_LOG_FK, DatabaseHelper.COL_DETAIL_STUDENT_FK, DatabaseHelper.COL_STATUS}, null, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    detailList.add(new AttendanceDetail(cursor.getLong(0), cursor.getLong(1), cursor.getInt(2)));
                } while (cursor.moveToNext());
            }
        } finally {
            db.close();
        }
        return detailList;
    }

    // Retrieves a single class from the database by its ID.
    public ClassData getClassById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        ClassData classData = null;
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_CLASS, new String[]{DatabaseHelper.COL_CLASS_ID, DatabaseHelper.COL_SUBJECT, DatabaseHelper.COL_CLASS_NAME}, "class_id = ?", new String[]{String.valueOf(id)}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                classData = new ClassData(cursor.getLong(0), cursor.getString(1), cursor.getString(2));
            }
        } finally {
            db.close();
        }
        return classData;
    }

    // Retrieves a list of students for a given class ID.
    public List<StudentData> getStudentsByClassId(long classId) {
        List<StudentData> studentList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_STUDENT, new String[]{DatabaseHelper.COL_STUDENT_ID, DatabaseHelper.COL_STUDENT_NAME, DatabaseHelper.COL_STUDENT_NUMBER, DatabaseHelper.COL_CLASS_FK, DatabaseHelper.COL_FIRST_NAME, DatabaseHelper.COL_LAST_NAME}, "class_fk_id = ?", new String[]{String.valueOf(classId)}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    studentList.add(new StudentData(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getString(4), cursor.getString(5), cursor.getLong(3)));
                } while (cursor.moveToNext());
            }
        } finally {
            db.close();
        }
        return studentList;
    }

    // Updates a class in the database.
    public boolean updateClass(long id, String newSubject, String newClassName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_SUBJECT, newSubject);
        values.put(DatabaseHelper.COL_CLASS_NAME, newClassName);
        int rowsAffected = 0;
        try {
            rowsAffected = db.update(DatabaseHelper.TABLE_CLASS, values, "class_id = ?", new String[]{String.valueOf(id)});
        } finally {
            db.close();
        }
        return rowsAffected > 0;
    }

    // Deletes a class from the database.
    public boolean deleteClass(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted = 0;
        db.beginTransaction();
        try {
            rowsDeleted = db.delete(DatabaseHelper.TABLE_CLASS, "class_id = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
        return rowsDeleted > 0;
    }

    // Deletes all students in a given class.
    public boolean deleteAllStudentsInClass(long classId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted = 0;
        db.beginTransaction();
        try {
            rowsDeleted = db.delete(DatabaseHelper.TABLE_STUDENT, "class_fk_id = ?", new String[]{String.valueOf(classId)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
        return rowsDeleted > 0;
    }

    // Deletes all records from the database.
    public boolean deleteAllRecords() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(DatabaseHelper.TABLE_ATTENDANCE_DETAIL, null, null);
            db.delete(DatabaseHelper.TABLE_ATTENDANCE_LOG, null, null);
            db.delete(DatabaseHelper.TABLE_STUDENT, null, null);
            db.delete(DatabaseHelper.TABLE_CLASS, null, null);
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // Saves an attendance log to the database.
    public long saveAttendanceLog(AttendanceLogHeader logHeader, List<AttendanceDetail> detailsList) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long logId = logHeader.id;
        db.beginTransaction();
        try {
            if (logId <= 0) {
                try (Cursor cursor = db.query(DatabaseHelper.TABLE_ATTENDANCE_LOG, new String[]{DatabaseHelper.COL_LOG_ID}, "class_fk_id = ? AND attendance_date = ?", new String[]{String.valueOf(logHeader.classFkId), logHeader.date}, null, null, null)) {
                    if (cursor.moveToFirst()) {
                        logId = cursor.getLong(0);
                    }
                }
            }
            ContentValues logValues = new ContentValues();
            logValues.put(DatabaseHelper.COL_LOG_CLASS_FK, logHeader.classFkId);
            logValues.put(DatabaseHelper.COL_DATE, logHeader.date);
            logValues.put(DatabaseHelper.COL_NOTE, logHeader.note);
            if (logId > 0) {
                db.update(DatabaseHelper.TABLE_ATTENDANCE_LOG, logValues, "log_id = ?", new String[]{String.valueOf(logId)});
            } else {
                logId = db.insert(DatabaseHelper.TABLE_ATTENDANCE_LOG, null, logValues);
            }
            if (logId == -1) return -1;
            for (AttendanceDetail detail : detailsList) {
                ContentValues detailValues = new ContentValues();
                detailValues.put(DatabaseHelper.COL_LOG_FK, logId);
                detailValues.put(DatabaseHelper.COL_DETAIL_STUDENT_FK, detail.studentFkId);
                detailValues.put(DatabaseHelper.COL_STATUS, detail.status);
                db.insertWithOnConflict(DatabaseHelper.TABLE_ATTENDANCE_DETAIL, null, detailValues, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
        return logId;
    }

    // Retrieves a single attendance log from the database.
    public AttendanceLogHeader getAttendanceLog(long classId, String date) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        AttendanceLogHeader logHeader = null;
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_ATTENDANCE_LOG, new String[]{DatabaseHelper.COL_LOG_ID, DatabaseHelper.COL_LOG_CLASS_FK, DatabaseHelper.COL_DATE, DatabaseHelper.COL_NOTE}, "class_fk_id = ? AND attendance_date = ?", new String[]{String.valueOf(classId), date}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                logHeader = new AttendanceLogHeader(cursor.getLong(0), cursor.getLong(1), cursor.getString(2), cursor.getString(3));
            }
        } finally {
            db.close();
        }
        return logHeader;
    }

    // Retrieves a list of attendance details for a given log ID.
    public List<AttendanceDetail> getAttendanceDetailsForLog(long logId) {
        List<AttendanceDetail> detailsList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_ATTENDANCE_DETAIL, new String[]{DatabaseHelper.COL_DETAIL_STUDENT_FK, DatabaseHelper.COL_STATUS}, "log_fk_id = ?", new String[]{String.valueOf(logId)}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    detailsList.add(new AttendanceDetail(logId, cursor.getLong(0), cursor.getInt(1)));
                } while (cursor.moveToNext());
            }
        } finally {
            db.close();
        }
        return detailsList;
    }

    // Inserts a list of classes into the database.
    public void insertRestoredClasses(List<ClassData> classes) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (ClassData item : classes) {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_CLASS_ID, item.id);
                values.put(DatabaseHelper.COL_SUBJECT, item.subject);
                values.put(DatabaseHelper.COL_CLASS_NAME, item.className);
                db.insert(DatabaseHelper.TABLE_CLASS, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // Inserts a list of students into the database.
    public void insertRestoredStudents(List<StudentData> students) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (StudentData item : students) {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_STUDENT_ID, item.id);
                values.put(DatabaseHelper.COL_CLASS_FK, item.classFkId);
                values.put(DatabaseHelper.COL_STUDENT_NAME, item.name);
                values.put(DatabaseHelper.COL_STUDENT_NUMBER, item.number);
                db.insert(DatabaseHelper.TABLE_STUDENT, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // Inserts a list of attendance logs into the database.
    public void insertRestoredAttendanceLogs(List<AttendanceLogHeader> logs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (AttendanceLogHeader item : logs) {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_LOG_CLASS_FK, item.classFkId);
                values.put(DatabaseHelper.COL_DATE, item.date);
                values.put(DatabaseHelper.COL_NOTE, item.note);
                db.insert(DatabaseHelper.TABLE_ATTENDANCE_LOG, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // Inserts a list of attendance details into the database.
    public void insertRestoredAttendanceDetails(List<AttendanceDetail> details) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (AttendanceDetail item : details) {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_LOG_FK, item.logFkId);
                values.put(DatabaseHelper.COL_DETAIL_STUDENT_FK, item.studentFkId);
                values.put(DatabaseHelper.COL_STATUS, item.status);
                db.insert(DatabaseHelper.TABLE_ATTENDANCE_DETAIL, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // Adds a single student to the database.
    public long addStudent(long classId, String name, String studentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_CLASS_FK, classId);
        values.put(DatabaseHelper.COL_STUDENT_NAME, name);
        values.put(DatabaseHelper.COL_STUDENT_NUMBER, studentId);
        long newId = -1;
        try {
            newId = db.insert(DatabaseHelper.TABLE_STUDENT, null, values);
        } finally {
            db.close();
        }
        return newId;
    }

    // Updates a student in the database.
    public void updateStudent(StudentData student) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_STUDENT_NAME, student.name);
        values.put(DatabaseHelper.COL_STUDENT_NUMBER, student.number);
        try {
            db.update(DatabaseHelper.TABLE_STUDENT, values, "student_id = ?", new String[]{String.valueOf(student.id)});
        } finally {
            db.close();
        }
    }

    // Deletes a student from the database.
    public void deleteStudent(long studentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(DatabaseHelper.TABLE_ATTENDANCE_DETAIL, "student_fk_id = ?", new String[]{String.valueOf(studentId)});
            db.delete(DatabaseHelper.TABLE_STUDENT, "student_id = ?", new String[]{String.valueOf(studentId)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }
}
