package com.example.presenza;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.presenza.DatabaseManager.AttendanceDetail;
import com.example.presenza.DatabaseManager.AttendanceLogHeader;
import com.example.presenza.DatabaseManager.ClassData;
import com.example.presenza.DatabaseManager.StudentData;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TakeAttendanceActivity extends AppCompatActivity {

    private DatabaseManager dbManager;
    private long currentClassId = -1;
    private Calendar currentAttendanceDate;
    private String dailyNote = "";
    private boolean hasUnsavedChanges = false;

    private TextView classHeaderTextView;
    private TextView textDate;
    private LinearLayout studentListContainer;
    private Button buttonFinishAttendance;
    private TextView textPresentCount;

    private List<AttendanceStudent> attendanceList = new ArrayList<>();

    private static class AttendanceStudent {
        public StudentData student;
        public int status; // 1=Present, 2=Absent

        public AttendanceStudent(StudentData student) {
            this.student = student;
            this.status = 1;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_attendance);

        dbManager = new DatabaseManager(this);
        currentAttendanceDate = Calendar.getInstance();

        classHeaderTextView = findViewById(R.id.text_class_header);
        textDate = findViewById(R.id.text_current_date);
        studentListContainer = findViewById(R.id.student_list_container);
        buttonFinishAttendance = findViewById(R.id.button_finish_attendance);
        textPresentCount = findViewById(R.id.text_present_count);

        findViewById(R.id.icon_back_button).setOnClickListener(v -> onBackPressed());

        Intent intent = getIntent();
        currentClassId = intent.getLongExtra("CLASS_ID", -1);

        if (currentClassId == -1) {
            Toast.makeText(this, "Error: Class ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ClassData classData = dbManager.getClassById(currentClassId);
        if (classData != null) {
            classHeaderTextView.setText(String.format(Locale.getDefault(), "%s - %s", classData.subject, classData.className));
        } else {
            classHeaderTextView.setText("Attendance"); // Fallback
        }

        setupDate();
        loadAttendanceForDate(currentAttendanceDate);

        buttonFinishAttendance.setOnClickListener(v -> showFinishConfirmationDialog());
        findViewById(R.id.button_edit_daily_notes).setOnClickListener(v -> showNotesDialog());
        findViewById(R.id.icon_prev_day).setOnClickListener(v -> navigateToDate(-1));
        findViewById(R.id.icon_next_day).setOnClickListener(v -> navigateToDate(1));
        findViewById(R.id.button_reset_attendance).setOnClickListener(v -> showResetConfirmationDialog());

    }


    private void setupDate() {
        SimpleDateFormat displaySdf = new SimpleDateFormat("EEE | MMM dd yyyy", Locale.getDefault());
        String currentDate = displaySdf.format(currentAttendanceDate.getTime()).toUpperCase(Locale.getDefault());
        textDate.setText(currentDate);

        ImageView nextDayIcon = findViewById(R.id.icon_next_day);
        Calendar today = Calendar.getInstance();
        resetTime(today);
        resetTime(currentAttendanceDate);

        nextDayIcon.setEnabled(!currentAttendanceDate.equals(today));
        nextDayIcon.setAlpha(currentAttendanceDate.equals(today) ? 0.3f : 1.0f);
    }

    private void resetTime(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    private void navigateToDate(int dayOffset) {
        Runnable navigationAction = () -> {
            currentAttendanceDate.add(Calendar.DAY_OF_YEAR, dayOffset);
            setupDate();
            loadAttendanceForDate(currentAttendanceDate);
        };

        if (hasUnsavedChanges) {
            showUnsavedChangesDialog(navigationAction);
        } else {
            navigationAction.run();
        }
    }

    private void loadAttendanceForDate(Calendar date) {
        List<StudentData> dbStudents = dbManager.getStudentsByClassId(currentClassId);
        if (dbStudents.isEmpty()) {
            Toast.makeText(this, "No students found for this class.", Toast.LENGTH_LONG).show();
            return;
        }

        attendanceList.clear();
        for (StudentData student : dbStudents) {
            attendanceList.add(new AttendanceStudent(student));
        }

        String dateString = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date.getTime());
        AttendanceLogHeader logHeader = dbManager.getAttendanceLog(currentClassId, dateString);

        if (logHeader != null) {
            dailyNote = logHeader.note;
            List<AttendanceDetail> details = dbManager.getAttendanceDetailsForLog(logHeader.id);
            for (AttendanceStudent attStudent : attendanceList) {
                for (AttendanceDetail detail : details) {
                    if (attStudent.student.id == detail.studentFkId) {
                        attStudent.status = detail.status;
                        break;
                    }
                }
            }
        } else {
            dailyNote = "";
        }

        drawStudentList();
        updateAttendanceCount();
        hasUnsavedChanges = false;
    }

    private void resetAttendanceStatusToDefault() {
        for (AttendanceStudent student : attendanceList) {
            student.status = 1;
        }
        drawStudentList();
        updateAttendanceCount();
        hasUnsavedChanges = true;
        Toast.makeText(this, "Attendance reset to 'Present'.", Toast.LENGTH_SHORT).show();
    }

    private void drawStudentList() {
        studentListContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < attendanceList.size(); i++) {
            AttendanceStudent attStudent = attendanceList.get(i);
            View studentRow = inflater.inflate(R.layout.student_attendance_row, studentListContainer, false);
            studentRow.setTag(i);

            TextView textName = studentRow.findViewById(R.id.text_student_name);
            TextView textNumber = studentRow.findViewById(R.id.text_student_id);
            ImageView iconPresent = studentRow.findViewById(R.id.icon_present);
            ImageView iconAbsent = studentRow.findViewById(R.id.icon_absent);

            textName.setText(attStudent.student.name);
            textNumber.setText(attStudent.student.number);
            updateVisualStatus(iconPresent, iconAbsent, attStudent.status);

            iconPresent.setOnClickListener(v -> {
                setAttendanceStatus((int) studentRow.getTag(), 1, iconPresent, iconAbsent);
            });

            iconAbsent.setOnClickListener(v -> {
                setAttendanceStatus((int) studentRow.getTag(), 2, iconPresent, iconAbsent);
            });

            studentListContainer.addView(studentRow);
        }
    }

    private void setAttendanceStatus(int index, int newStatus, ImageView iconPresent, ImageView iconAbsent) {
        AttendanceStudent student = attendanceList.get(index);
        if (student.status != newStatus) {
            student.status = newStatus;
            updateVisualStatus(iconPresent, iconAbsent, newStatus);
            updateAttendanceCount();
            hasUnsavedChanges = true;
        }
    }

    private void updateVisualStatus(ImageView iconPresent, ImageView iconAbsent, int status) {
        iconPresent.setAlpha(status == 1 ? 1.0f : 0.3f);
        iconAbsent.setAlpha(status == 2 ? 1.0f : 0.3f);
    }

    private void updateAttendanceCount() {
        int presentCount = 0;
        for (AttendanceStudent student : attendanceList) {
            if (student.status == 1) {
                presentCount++;
            }
        }
        textPresentCount.setText(String.format(Locale.getDefault(), "%d/%d Present", presentCount, attendanceList.size()));
    }

    private void saveAndFinish() {
        saveAttendanceLog(this::finish);
    }

    private void saveAttendanceLog(Runnable onSaveComplete) {
        if (attendanceList.isEmpty()) {
            if (onSaveComplete != null) onSaveComplete.run();
            return;
        }

        String dateString = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(currentAttendanceDate.getTime());
        AttendanceLogHeader logHeader = dbManager.getAttendanceLog(currentClassId, dateString);
        if (logHeader == null) {
            logHeader = new AttendanceLogHeader(currentClassId, dateString, dailyNote);
        } else {
            logHeader.note = dailyNote;
        }

        List<AttendanceDetail> detailsList = new ArrayList<>();
        for (AttendanceStudent student : attendanceList) {
            detailsList.add(new AttendanceDetail(logHeader.id, student.student.id, student.status));
        }

        long logId = dbManager.saveAttendanceLog(logHeader, detailsList);
        if (logId > 0) {
            Toast.makeText(this, "Attendance saved.", Toast.LENGTH_SHORT).show();
            hasUnsavedChanges = false;
            if (onSaveComplete != null) {
                new Handler(Looper.getMainLooper()).postDelayed(onSaveComplete, 1500);
            }
        } else {
            Toast.makeText(this, "Failed to save attendance.", Toast.LENGTH_LONG).show();
        }
    }

    private void showNotesDialog() {
        final EditText input = new EditText(this);
        input.setText(dailyNote);
        input.setHint("Type your daily notes here...");
        new AlertDialog.Builder(this)
                .setTitle("Edit Daily Notes")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    dailyNote = input.getText().toString().trim();
                    hasUnsavedChanges = true;
                    Toast.makeText(this, "Note saved.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        if (hasUnsavedChanges) {
            showUnsavedChangesDialog(super::onBackPressed);
        } else {
            super.onBackPressed();
        }
    }

    private void showUnsavedChangesDialog(Runnable onDiscard) {
        new AlertDialog.Builder(this)
                .setTitle("Unsaved Changes")
                .setMessage("You have unsaved changes. What would you like to do?")
                .setPositiveButton("Save Changes", (dialog, which) -> saveAttendanceLog(onDiscard))
                .setNegativeButton("Discard", (dialog, which) -> onDiscard.run())
                .setNeutralButton("Cancel", null)
                .show();
    }
    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Reset")
                .setMessage("Are you sure you want to reset all students' attendance to 'Present'? This action cannot be undone.")
                .setPositiveButton("Reset", (dialog, which) -> {
                    resetAttendanceStatusToDefault();
                    Toast.makeText(this, "Attendance has been reset.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
        }
    private void showFinishConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Finish Attendance")
                .setMessage("Are you sure you want to finish and save today's attendance?")
                .setPositiveButton("Yes", (dialog, which) -> saveAndFinish())
                .setNegativeButton("No", null)
                .show();
    }

}
