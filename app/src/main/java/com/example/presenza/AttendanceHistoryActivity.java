package com.example.presenza;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AttendanceHistoryActivity extends AppCompatActivity {

    // Manages all database operations for the activity.
    private DatabaseManager dbManager;
    // The ID of the class whose history is being displayed.
    private long classId;

    // Initializes the activity, sets up views, and fetches data.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_history);

        // Initialize the database manager and get the class ID from the intent.
        dbManager = new DatabaseManager(this);
        classId = getIntent().getLongExtra("CLASS_ID", -1);

        // If the class ID is not valid, close the activity.
        if (classId == -1) {
            finish();
            return;
        }

        // Fetches class details and sets the header text.
        DatabaseManager.ClassData classData = dbManager.getClassById(classId);
        TextView classInfo = findViewById(R.id.text_class_info);
        classInfo.setText(String.format("%s - %s", classData.subject, classData.className));

        findViewById(R.id.icon_back_button).setOnClickListener(v -> finish());

        // Sets up the RecyclerView to display the list of attendance logs.
        RecyclerView recyclerView = findViewById(R.id.history_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetches all attendance logs and filters them to show only the logs for the current class.
        List<DatabaseManager.AttendanceLogHeader> logHeaders = dbManager.getAllAttendanceLogs();
        logHeaders.removeIf(log -> log.classFkId != classId);

        // Creates and sets the adapter for the RecyclerView.
        AttendanceHistoryAdapter adapter = new AttendanceHistoryAdapter(this, logHeaders);
        recyclerView.setAdapter(adapter);
    }
}
