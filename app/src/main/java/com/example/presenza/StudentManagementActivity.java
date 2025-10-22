package com.example.presenza;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class StudentManagementActivity extends AppCompatActivity {

    private DatabaseManager dbManager;
    private long classId;
    private List<DatabaseManager.StudentData> students;
    private StudentManagementAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_management);

        dbManager = new DatabaseManager(this);
        classId = getIntent().getLongExtra("CLASS_ID", -1);

        if (classId == -1) {
            finish();
            return;
        }

        students = dbManager.getStudentsByClassId(classId);

        RecyclerView recyclerView = findViewById(R.id.student_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentManagementAdapter(this, students);
        recyclerView.setAdapter(adapter);

        MaterialButton addStudentButton = findViewById(R.id.button_add_student);
        addStudentButton.setOnClickListener(v -> showAddStudentDialog());
    }

    private void showAddStudentDialog() {
        // Similar to the edit dialog, but for adding a new student
        // For simplicity, we'll reuse the edit dialog layout
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Add Student");

        View view = getLayoutInflater().inflate(R.layout.dialog_edit_student, null);
        builder.setView(view);

        EditText editName = view.findViewById(R.id.edit_text_student_name);
        EditText editId = view.findViewById(R.id.edit_text_student_id);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = editName.getText().toString().trim();
            String studentId = editId.getText().toString().trim();
            if (name.isEmpty() || studentId.isEmpty()) {
                Toast.makeText(this, "Name and ID cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            long newId = dbManager.addStudent(classId, name, studentId);
            if (newId != -1) {
                students.add(new DatabaseManager.StudentData(newId, name, studentId, classId));
                adapter.notifyItemInserted(students.size() - 1);
                Toast.makeText(this, "Student added", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }
}
