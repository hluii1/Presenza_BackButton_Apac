package com.example.presenza;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.ClassViewHolder> {

    // The list of classes currently being displayed.
    private List<DatabaseManager.ClassData> classList;
    // A full, unfiltered list of all classes.
    private List<DatabaseManager.ClassData> classListFull;
    // The context of the calling activity.
    private Context context;
    // The view to be displayed when the search yields no results.
    private View noResultsView;

    // Constructor to initialize the adapter with the context and data.
    public ClassAdapter(Context context, List<DatabaseManager.ClassData> classList, View noResultsView) {
        this.context = context;
        this.classList = classList;
        this.classListFull = new ArrayList<>(classList);
        this.noResultsView = noResultsView;
    }

    // Inflates the layout for each item in the RecyclerView.
    @NonNull
    @Override
    public ClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_class, parent, false);
        return new ClassViewHolder(view);
    }

    // Binds the data to the views in each item of the RecyclerView.
    @Override
    public void onBindViewHolder(@NonNull ClassViewHolder holder, int position) {
        // Get the class for the current position.
        DatabaseManager.ClassData classData = classList.get(position);
        holder.subjectTextView.setText(classData.subject);
        holder.classNameTextView.setText(classData.className);

        // Set a click listener to open the attendance taking screen for the selected class.
        holder.classInfoLayout.setOnClickListener(v -> {
            Intent intent = new Intent(context, TakeAttendanceActivity.class);
            intent.putExtra("CLASS_ID", classData.id);
            context.startActivity(intent);
        });

        // Set a click listener to open the class editing screen for the selected class.
        holder.editButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, ClassEditingActivity.class);
            intent.putExtra("CLASS_ID", classData.id);
            context.startActivity(intent);
        });
    }

    // Returns the total number of items in the list.
    @Override
    public int getItemCount() {
        return classList.size();
    }

    // Filters the class list based on the user's search query.
    public void filter(String text) {
        classList.clear();
        if (text.isEmpty()) {
            classList.addAll(classListFull);
            noResultsView.setVisibility(View.GONE);
        } else {
            text = text.toLowerCase();
            for (DatabaseManager.ClassData item : classListFull) {
                if (item.subject.toLowerCase().contains(text) || item.className.toLowerCase().contains(text)) {
                    classList.add(item);
                }
            }
            noResultsView.setVisibility(classList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        notifyDataSetChanged();
    }

    // Updates the full list of classes when the data changes.
    public void updateFullList(List<DatabaseManager.ClassData> newFullList) {
        classListFull.clear();
        classListFull.addAll(newFullList);
    }

    // Holds the views for each item in the RecyclerView.
    static class ClassViewHolder extends RecyclerView.ViewHolder {
        TextView subjectTextView;
        TextView classNameTextView;
        LinearLayout classInfoLayout;
        ImageView editButton;

        public ClassViewHolder(@NonNull View itemView) {
            super(itemView);
            subjectTextView = itemView.findViewById(R.id.text_subject);
            classNameTextView = itemView.findViewById(R.id.text_class_name);
            classInfoLayout = itemView.findViewById(R.id.class_info_layout);
            editButton = itemView.findViewById(R.id.button_edit_class);
        }
    }
}
