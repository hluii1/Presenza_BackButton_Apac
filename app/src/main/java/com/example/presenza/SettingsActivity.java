package com.example.presenza;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import com.example.presenza.DatabaseManager.ClassData;
import com.example.presenza.DatabaseManager.StudentData;
import com.example.presenza.DatabaseManager.AttendanceLogHeader;
import com.example.presenza.DatabaseManager.AttendanceDetail;

public class SettingsActivity extends AppCompatActivity {

    private Button buttonBackupData;
    private Button buttonRestoreData;
    private Button buttonClearAllData;
    private Button buttonLogout;

    private DatabaseManager dbManager;

    private ActivityResultLauncher<Intent> backupLauncher;
    private ActivityResultLauncher<Intent> restoreLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.icon_back_button).setOnClickListener(v -> finish());

        dbManager = new DatabaseManager(this);

        backupLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        performBackupWrite(uri);
                    }
                });

        restoreLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        performRestore(uri);
                    }
                });

        buttonBackupData = findViewById(R.id.button_backup_data);
        buttonRestoreData = findViewById(R.id.button_restore_data);
        buttonClearAllData = findViewById(R.id.button_clear_all_data);
        buttonLogout = findViewById(R.id.button_logout);

        findViewById(R.id.icon_back_button).setOnClickListener(v -> finish());

        buttonBackupData.setOnClickListener(v -> startFileCreationIntent());
        buttonRestoreData.setOnClickListener(v -> startRestoreProcess());
        buttonClearAllData.setOnClickListener(v -> confirmClearAllData());
        buttonLogout.setOnClickListener(v -> logoutUser());
    }

    private void startFileCreationIntent() {
        String fileName = "presenza_backup_" + System.currentTimeMillis() + ".csv";
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, fileName);
        backupLauncher.launch(intent);
    }

    private void performBackupWrite(Uri uri) {
        // ... (existing backup logic)
    }

    private void startRestoreProcess() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        restoreLauncher.launch(intent);
    }

    private void performRestore(Uri uri) {
        try (InputStream inputStream = getContentResolver().openInputStream(uri);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            List<ClassData> classes = new ArrayList<>();
            List<StudentData> students = new ArrayList<>();
            List<AttendanceLogHeader> attendanceLogs = new ArrayList<>();
            List<AttendanceDetail> attendanceDetails = new ArrayList<>();

            String line;
            String currentSection = "";
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("--- ")) {
                    currentSection = line;
                    continue;
                }
                if (line.trim().isEmpty() || line.contains("ID,Subject,ClassName") || line.contains("ID,Class_FK_ID,Name,Student_Number") ||
                    line.contains("Class_FK_ID,Date,Note") || line.contains("Log_FK_ID,Student_FK_ID,Status")) {
                    continue; // Skip headers
                }

                String[] values = line.split(",");
                switch (currentSection) {
                    case "--- CLASSES ---":
                        classes.add(new ClassData(Long.parseLong(values[0]), values[1], values[2]));
                        break;
                    case "--- STUDENTS ---":
                        students.add(new StudentData(Long.parseLong(values[0]), values[2], values[3], "", "", Long.parseLong(values[1])));
                        break;
                    case "--- ATTENDANCE LOGS ---":
                        attendanceLogs.add(new AttendanceLogHeader(Long.parseLong(values[0]), values[1], values[2].replace("\"\"", "\"")));
                        break;
                    case "--- ATTENDANCE DETAILS ---":
                        attendanceDetails.add(new AttendanceDetail(Long.parseLong(values[0]), Long.parseLong(values[1]), Integer.parseInt(values[2])));
                        break;
                }
            }

            dbManager.open();
            dbManager.deleteAllRecords(); // Clear existing data
            dbManager.insertRestoredClasses(classes);
            dbManager.insertRestoredStudents(students);
            dbManager.insertRestoredAttendanceLogs(attendanceLogs);
            dbManager.insertRestoredAttendanceDetails(attendanceDetails);
            dbManager.close();

            Toast.makeText(this, "Data restored successfully!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SettingsActivity.this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();

        } catch (IOException e) {
            Log.e("RESTORE_ERROR", "Error reading file: " + e.getMessage());
            Toast.makeText(this, "Error reading backup file.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmClearAllData() {
        new AlertDialog.Builder(this)
                .setTitle("WARNING: Clear All Data")
                .setMessage("Are you absolutely sure you want to permanently delete ALL classes, students, and attendance records? This action cannot be undone.")
                .setPositiveButton("DELETE ALL", (dialog, which) -> clearAllData())
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void clearAllData() {
        dbManager.deleteAllRecords();
        Toast.makeText(SettingsActivity.this, "All Presenza data has been permanently cleared!", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(SettingsActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void logoutUser() {
        new SessionManager(this).clearSession();
        Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
