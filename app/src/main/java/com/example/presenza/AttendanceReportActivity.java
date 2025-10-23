package com.example.presenza;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AttendanceReportActivity extends AppCompatActivity {

    // Manages all database operations for the activity.
    private DatabaseManager dbManager;
    // The ID of the specific attendance log being displayed.
    private long logId;
    // The ID of the class to which the log belongs.
    private long classId;

    // Initializes the activity, sets up views, and fetches the report data.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_report);

        // Initialize the database manager and get the log and class IDs from the intent.
        dbManager = new DatabaseManager(this);
        logId = getIntent().getLongExtra("LOG_ID", -1);
        classId = getIntent().getLongExtra("CLASS_ID", -1);

        // If the required IDs are not found, close the activity.
        if (logId == -1 || classId == -1) {
            finish();
            return;
        }

        // Find the specific attendance log header to display its date.
        List<DatabaseManager.AttendanceLogHeader> logHeaders = dbManager.getAllAttendanceLogs();
        DatabaseManager.AttendanceLogHeader currentLog = null;
        for (DatabaseManager.AttendanceLogHeader log : logHeaders) {
            if (log.id == logId) {
                currentLog = log;
                break;
            }
        }

        // If the log is not found, close the activity.
        if (currentLog == null) {
            finish();
            return;
        }

        // Set the date in the header of the report.
        TextView reportDate = findViewById(R.id.text_report_date);
        reportDate.setText(currentLog.date);

        findViewById(R.id.icon_back_button).setOnClickListener(v -> finish());

        // Sets up the RecyclerView to display the list of students and their attendance status.
        RecyclerView recyclerView = findViewById(R.id.report_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetches the list of students for the class and the attendance details for the specific log.
        List<DatabaseManager.StudentData> students = dbManager.getStudentsByClassId(classId);
        List<DatabaseManager.AttendanceDetail> attendanceDetails = dbManager.getAttendanceDetailsForLog(logId);

        // Creates and sets the adapter for the RecyclerView.
        AttendanceReportAdapter adapter = new AttendanceReportAdapter(this, students, attendanceDetails);
        recyclerView.setAdapter(adapter);
    }
}
