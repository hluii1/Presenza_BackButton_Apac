package com.example.presenza;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudentManagementAdapter extends RecyclerView.Adapter<StudentManagementAdapter.ViewHolder> {

    private final Context context;
    private final List<DatabaseManager.StudentData> students;
    private final DatabaseManager dbManager;

    public StudentManagementAdapter(Context context, List<DatabaseManager.StudentData> students) {
        this.context = context;
        this.students = students;
        this.dbManager = new DatabaseManager(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student_management, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DatabaseManager.StudentData student = students.get(position);
        holder.studentName.setText(student.name);
        holder.studentId.setText(student.number);

        holder.editButton.setOnClickListener(v -> showEditStudentDialog(student, position));
        holder.deleteButton.setOnClickListener(v -> showDeleteConfirmationDialog(student, position));
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    private void showEditStudentDialog(DatabaseManager.StudentData student, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit Student");

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_edit_student, null);
        builder.setView(view);

        EditText editName = view.findViewById(R.id.edit_text_student_name);
        EditText editId = view.findViewById(R.id.edit_text_student_id);

        editName.setText(student.name);
        editId.setText(student.number);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = editName.getText().toString().trim();
            String newId = editId.getText().toString().trim();

            if (newName.isEmpty() || newId.isEmpty()) {
                Toast.makeText(context, "Name and ID cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            student.name = newName;
            student.number = newId;
            dbManager.updateStudent(student);
            notifyItemChanged(position);
            Toast.makeText(context, "Student updated", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void showDeleteConfirmationDialog(DatabaseManager.StudentData student, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete this student? All associated attendance records will be lost.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbManager.deleteStudent(student.id);
                    students.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, students.size());
                    Toast.makeText(context, "Student deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView studentName, studentId;
        ImageView editButton, deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            studentName = itemView.findViewById(R.id.text_student_name);
            studentId = itemView.findViewById(R.id.text_student_id);
            editButton = itemView.findViewById(R.id.button_edit_student);
            deleteButton = itemView.findViewById(R.id.button_delete_student);
        }
    }
}
