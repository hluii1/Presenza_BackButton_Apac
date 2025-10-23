package com.example.presenza;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class ClassEditingActivity extends AppCompatActivity {

    private DatabaseManager dbManager;
    private long classId = -1;

    private EditText subjectEditText;
    private EditText classNameEditText;
    private Button editStudentsButton;
    private Button viewAttendanceButton;
    private TextView deleteClassText;
    private Button saveChangesButton;

    private String currentSubject = "";
    private String currentClassName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_editing);

        dbManager = new DatabaseManager(this);
        classId = getIntent().getLongExtra("CLASS_ID", -1);

        if (classId == -1) {
            Toast.makeText(this, "Error: Class details missing for editing.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        subjectEditText = findViewById(R.id.edit_text_subject);
        classNameEditText = findViewById(R.id.edit_text_class_name);
        editStudentsButton = findViewById(R.id.button_edit_students);
        viewAttendanceButton = findViewById(R.id.button_view_attendance);
        deleteClassText = findViewById(R.id.text_delete_class);
        saveChangesButton = findViewById(R.id.button_save_changes);

        findViewById(R.id.icon_back_button).setOnClickListener(v -> finish());

        findViewById(R.id.icon_back_button).setOnClickListener(v -> finish());

        loadClassData(classId);

        editStudentsButton.setOnClickListener(v -> {
            Intent studentIntent = new Intent(ClassEditingActivity.this, AddStudentsActivity.class);
            studentIntent.putExtra("CLASS_ID", classId);
            studentIntent.putExtra("IS_EDITING", true);
            studentIntent.putExtra("SUBJECT_NAME", currentSubject);
            studentIntent.putExtra("CLASS_NAME", currentClassName);
            startActivity(studentIntent);
        });

        viewAttendanceButton.setOnClickListener(v -> {
            Intent attendanceIntent = new Intent(ClassEditingActivity.this, AttendanceHistoryActivity.class);
            attendanceIntent.putExtra("CLASS_ID", classId);
            startActivity(attendanceIntent);
        });

        saveChangesButton.setOnClickListener(v -> {
            String newSubject = subjectEditText.getText().toString().trim();
            String newClassName = classNameEditText.getText().toString().trim();

            if (newSubject.isEmpty() || newClassName.isEmpty()) {
                Toast.makeText(this, "Subject and Class Name cannot be empty.", Toast.LENGTH_SHORT).show();
            } else {
                updateClassData(newSubject, newClassName);
            }
        });

        deleteClassText.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void loadClassData(long id) {
        DatabaseManager.ClassData classData = dbManager.getClassById(id);
        if (classData != null) {
            currentSubject = classData.subject;
            currentClassName = classData.className;
            subjectEditText.setText(currentSubject);
            classNameEditText.setText(currentClassName);
        } else {
            Toast.makeText(this, "Failed to load class data.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void updateClassData(String newSubject, String newClassName) {
        boolean success = dbManager.updateClass(classId, newSubject, newClassName);
        if (success) {
            Toast.makeText(this, "Changes saved for: " + newSubject + " - " + newClassName, Toast.LENGTH_LONG).show();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                startActivity(new Intent(ClassEditingActivity.this, DashboardActivity.class));
                finish();
            }, 1500);
        } else {
            Toast.makeText(this, "Error saving changes. Class may already exist.", Toast.LENGTH_LONG).show();
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Class")
                .setMessage("Are you sure you want to delete the class " + currentSubject + " - " + currentClassName + "? This will delete all associated attendance and student data permanently.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    performDeleteClass();
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void performDeleteClass() {
        boolean success = dbManager.deleteClass(classId);
        if (success) {
            Toast.makeText(this, currentSubject + " - " + currentClassName + " has been permanently deleted.", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Error deleting class.", Toast.LENGTH_LONG).show();
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(ClassEditingActivity.this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }, 1500);
    }
}
