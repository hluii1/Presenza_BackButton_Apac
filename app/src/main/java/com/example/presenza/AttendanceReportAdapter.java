package com.example.presenza;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AttendanceReportAdapter extends RecyclerView.Adapter<AttendanceReportAdapter.ViewHolder> {

    // The context of the calling activity.
    private final Context context;
    // The list of all students in the class.
    private final List<DatabaseManager.StudentData> students;
    // The list of attendance details for the specific log being displayed.
    private final List<DatabaseManager.AttendanceDetail> attendanceDetails;

    // Constructor to initialize the adapter with the context and data.
    public AttendanceReportAdapter(Context context, List<DatabaseManager.StudentData> students, List<DatabaseManager.AttendanceDetail> attendanceDetails) {
        this.context = context;
        this.students = students;
        this.attendanceDetails = attendanceDetails;
    }

    // Inflates the layout for each item in the RecyclerView.
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance_report, parent, false);
        return new ViewHolder(view);
    }

    // Binds the data to the views in each item of the RecyclerView.
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Get the student for the current position.
        DatabaseManager.StudentData student = students.get(position);
        holder.studentName.setText(student.name);
        holder.studentId.setText(student.number);

        // Find the attendance status for the current student and update the UI accordingly.
        for (DatabaseManager.AttendanceDetail detail : attendanceDetails) {
            if (detail.studentFkId == student.id) {
                if (detail.status == 1) {
                    holder.status.setText("Present");
                    holder.status.setTextColor(ContextCompat.getColor(context, R.color.green));
                } else {
                    holder.status.setText("Absent");
                    holder.status.setTextColor(ContextCompat.getColor(context, R.color.red));
                }
                break;
            }
        }
    }

    // Returns the total number of items in the list.
    @Override
    public int getItemCount() {
        return students.size();
    }

    // Holds the views for each item in the RecyclerView.
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView studentName, studentId, status;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            studentName = itemView.findViewById(R.id.text_student_name);
            studentId = itemView.findViewById(R.id.text_student_id);
            status = itemView.findViewById(R.id.text_status);
        }
    }
}
