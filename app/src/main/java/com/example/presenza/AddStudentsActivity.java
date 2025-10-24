package com.example.presenza;

import androidx.appcompat.app.AppCompatActivity;


import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;


import com.example.presenza.DatabaseManager.StudentData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AddStudentsActivity extends AppCompatActivity {

    private DatabaseManager dbManager;

    private EditText editTextStudentData;
    private Button buttonSaveFinish;
    private Button buttonDoneEditing;
    private Button buttonSortById;
    private Button buttonSortByFirstName;
    private Button buttonSortByLastName;
    private TextView classDetailsText;

    private String classSubject;
    private String className;
    private long classId = -1;
    private boolean isEditing = false;

    private static class StudentLine {
        String id, firstName, middleName, lastName, fullName;

        StudentLine(String id, String firstName, String middleName, String lastName) {
            this.id = id;
            this.firstName = firstName;
            this.middleName = middleName;
            this.lastName = lastName;

            StringBuilder sb = new StringBuilder();
            if (!TextUtils.isEmpty(firstName)) sb.append(firstName);
            if (!TextUtils.isEmpty(middleName)) sb.append(" ").append(middleName);
            if (!TextUtils.isEmpty(lastName)) sb.append(" ").append(lastName);
            this.fullName = sb.toString().trim();
        }

        StudentLine(StudentData dbStudent) {
            this.id = dbStudent.number;
            this.fullName = dbStudent.name;

            String[] nameParts = this.fullName.split("\\s+");
            this.firstName = nameParts.length > 0 ? nameParts[0] : "";
            if (nameParts.length > 1) {
                this.lastName = nameParts[nameParts.length - 1];
                if (nameParts.length > 2) {
                    StringBuilder mb = new StringBuilder();
                    for (int i = 1; i < nameParts.length - 1; i++) {
                        mb.append(nameParts[i]).append(" ");
                    }
                    this.middleName = mb.toString().trim();
                } else {
                    this.middleName = "";
                }
            } else {
                this.lastName = "";
                this.middleName = "";
            }
        }
    }

    private List<StudentLine> studentLineList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_students);

        dbManager = new DatabaseManager(this);
        Intent intent = getIntent();
        classSubject = intent.getStringExtra("SUBJECT_NAME");
        className = intent.getStringExtra("CLASS_NAME");
        classId = intent.getLongExtra("CLASS_ID", -1);
        isEditing = intent.getBooleanExtra("IS_EDITING", false);

        editTextStudentData = findViewById(R.id.edit_text_student_data);
        buttonSaveFinish = findViewById(R.id.button_save_students);
        buttonDoneEditing = findViewById(R.id.button_done_editing);
        classDetailsText = findViewById(R.id.text_class_details);
        buttonSortById = findViewById(R.id.button_sort_id);
        buttonSortByFirstName = findViewById(R.id.button_sort_first_name);
        buttonSortByLastName = findViewById(R.id.button_sort_last_name);

        findViewById(R.id.icon_back_button).setOnClickListener(v -> finish());


        findViewById(R.id.icon_back_button).setOnClickListener(v -> {
            if (!TextUtils.isEmpty(editTextStudentData.getText().toString().trim())) {
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Discard Changes?")
                        .setMessage("You might have unsaved student data. Please check carefully before going back. Do you really want to go back?")
                        .setPositiveButton("Yes", (dialog, which) -> finish())
                        .setNegativeButton("No", null)
                        .show();
            } else {
                finish();
            }
        });


        setupUIMode();

        if (isEditing && classId != -1) {
            loadExistingStudents();
        }

        buttonSortById.setOnClickListener(v -> sortAndRefreshData("ID"));
        buttonSortByFirstName.setOnClickListener(v -> sortAndRefreshData("FIRST_NAME"));
        buttonSortByLastName.setOnClickListener(v -> sortAndRefreshData("LAST_NAME"));

        buttonSaveFinish.setOnClickListener(v -> {
            parseInputData();
            saveAndNavigate(true);
        });

        buttonDoneEditing.setOnClickListener(v -> {
            parseInputData();
            saveAndNavigate(true);
        });

    }



    private void setupUIMode() {
        TextView instructions = findViewById(R.id.text_instructions);
        TextView example = findViewById(R.id.text_example);
        instructions.setText("Enter student data below. Each line must be formatted as:\nStudent ID, First Name, Middle Name, Last Name");
        example.setText("Example: 2023001, John, Michael, Doe\n(Middle name can be left empty: 2023002, Mary, , Johnson)");

        if (isEditing) {
            classDetailsText.setText(String.format("Editing Roster for: %s - %s", classSubject, className));
            buttonSaveFinish.setVisibility(View.GONE);
            buttonDoneEditing.setVisibility(View.VISIBLE);
        } else {
            classDetailsText.setText(String.format("Adding Students for: %s - %s", classSubject, className));
            buttonSaveFinish.setVisibility(View.VISIBLE);
            buttonDoneEditing.setVisibility(View.GONE);
        }
    }

    private void loadExistingStudents() {
        List<StudentData> existingStudents = dbManager.getStudentsByClassId(classId);
        if (existingStudents.isEmpty()) {
            return;
        }
        for (StudentData student : existingStudents) {
            studentLineList.add(new StudentLine(student));
        }
        refreshEditTextFromList();
        Toast.makeText(this, existingStudents.size() + " students loaded.", Toast.LENGTH_SHORT).show();
    }

    private void parseInputData() {
        studentLineList.clear();
        String fullInput = editTextStudentData.getText().toString().trim();
        if (TextUtils.isEmpty(fullInput)) return;

        String[] lines = fullInput.split("\\n");
        for (String line : lines) {
            String trimmedLine = line.trim();
            if (trimmedLine.isEmpty()) continue;

            String[] parts = trimmedLine.split(",", -1);
            if (parts.length < 4) {
                Log.w("AddStudentsActivity", "Skipping malformed line (expected 4 parts): " + trimmedLine);
                continue;
            }

            String studentId = parts[0].trim();
            String firstName = parts[1].trim();
            String middleName = parts[2].trim();
            String lastName = parts[3].trim();

            if (studentId.isEmpty() || (firstName.isEmpty() && lastName.isEmpty())) continue;

            studentLineList.add(new StudentLine(studentId, firstName, middleName, lastName));
        }
    }

    private void sortAndRefreshData(String sortBy) {
        parseInputData();
        if (studentLineList.isEmpty()) {
            Toast.makeText(this, "No student data to sort.", Toast.LENGTH_SHORT).show();
            return;
        }

        Comparator<StudentLine> comparator;
        switch (sortBy) {
            case "ID":
                comparator = Comparator.comparing(s -> s.id);
                break;
            case "FIRST_NAME":
                comparator = Comparator.comparing(s -> s.firstName);
                break;
            case "LAST_NAME":
                comparator = Comparator.comparing(s -> s.lastName);
                break;
            default:
                return;
        }

        Collections.sort(studentLineList, comparator);
        Toast.makeText(this, "Sorted by " + sortBy.replace("_", " ").toLowerCase(), Toast.LENGTH_SHORT).show();

        refreshEditTextFromList();
    }

    private void refreshEditTextFromList() {
        StringBuilder sb = new StringBuilder();
        for (StudentLine student : studentLineList) {
            sb.append(student.id).append(", ")
                    .append(student.firstName).append(", ")
                    .append(student.middleName).append(", ")
                    .append(student.lastName).append("\n");
        }
        editTextStudentData.setText(sb.toString().trim());
        editTextStudentData.setSelection(editTextStudentData.getText().length());
    }

    private void saveAndNavigate(boolean shouldFinish) {
        parseInputData();
        if (studentLineList.isEmpty()) {
            Toast.makeText(this, "No students to save.", Toast.LENGTH_LONG).show();
            return;
        }

        List<StudentData> studentsToSave = new ArrayList<>();
        for (StudentLine line : studentLineList) {
            studentsToSave.add(new StudentData(-1, line.fullName, line.id, line.firstName, line.lastName, classId));
        }

        if (isEditing) {
            dbManager.deleteAllStudentsInClass(classId);
            dbManager.insertNewStudents(classId, studentsToSave);
            Toast.makeText(this, "Roster for " + classSubject + " updated successfully!", Toast.LENGTH_LONG).show();
            if (shouldFinish) {
                new Handler(Looper.getMainLooper()).postDelayed(this::finish, 1500);
            }
        } else {
            long newClassId = dbManager.insertClass(classSubject, className);
            if (newClassId > 0) {
                for (StudentData student : studentsToSave) {
                    student.classFkId = newClassId;
                }
                dbManager.insertNewStudents(newClassId, studentsToSave);
                Toast.makeText(this, "Class and " + studentsToSave.size() + " students saved!", Toast.LENGTH_LONG).show();
                
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    Intent dashboardIntent = new Intent(AddStudentsActivity.this, DashboardActivity.class);
                    dashboardIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(dashboardIntent);
                    finish();
                }, 1500);

            } else {
                Toast.makeText(this, "Error saving class. Class name/subject combination might already exist.", Toast.LENGTH_LONG).show();
            }
        }
    }


}

