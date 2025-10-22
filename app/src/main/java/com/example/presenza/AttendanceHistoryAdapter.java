package com.example.presenza;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AttendanceHistoryAdapter extends RecyclerView.Adapter<AttendanceHistoryAdapter.ViewHolder> {

    // The context of the calling activity.
    private final Context context;
    // The list of attendance logs to be displayed.
    private final List<DatabaseManager.AttendanceLogHeader> attendanceLogHeaders;

    // Constructor to initialize the adapter with the context and data.
    public AttendanceHistoryAdapter(Context context, List<DatabaseManager.AttendanceLogHeader> attendanceLogHeaders) {
        this.context = context;
        this.attendanceLogHeaders = attendanceLogHeaders;
    }

    // Inflates the layout for each item in the RecyclerView.
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance_history, parent, false);
        return new ViewHolder(view);
    }

    // Binds the data to the views in each item of the RecyclerView.
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Get the attendance log for the current position.
        DatabaseManager.AttendanceLogHeader log = attendanceLogHeaders.get(position);
        holder.date.setText(log.date);

        // Calculate the number of present and absent students for the log.
        DatabaseManager dbManager = new DatabaseManager(context);
        List<DatabaseManager.AttendanceDetail> details = dbManager.getAttendanceDetailsForLog(log.id);
        int presentCount = 0;
        int absentCount = 0;
        for (DatabaseManager.AttendanceDetail detail : details) {
            if (detail.status == 1) {
                presentCount++;
            } else {
                absentCount++;
            }
        }
        holder.presentCount.setText(String.format("%d Present", presentCount));
        holder.absentCount.setText(String.format("%d Absent", absentCount));

        // Set a click listener to open the detailed attendance report for the selected log.
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AttendanceReportActivity.class);
            intent.putExtra("LOG_ID", log.id);
            intent.putExtra("CLASS_ID", log.classFkId);
            context.startActivity(intent);
        });
    }

    // Returns the total number of items in the list.
    @Override
    public int getItemCount() {
        return attendanceLogHeaders.size();
    }

    // Holds the views for each item in the RecyclerView.
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView date, presentCount, absentCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.text_date);
            presentCount = itemView.findViewById(R.id.text_present_count);
            absentCount = itemView.findViewById(R.id.text_absent_count);
        }
    }
}
