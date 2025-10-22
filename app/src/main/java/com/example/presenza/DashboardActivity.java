package com.example.presenza;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.presenza.DatabaseManager.ClassData;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    // Manages all database operations for the activity.
    private DatabaseManager dbManager;
    // UI elements for displaying the list of classes.
    private RecyclerView classRecyclerView;
    private ClassAdapter classAdapter;
    // The list of classes currently being displayed.
    private List<ClassData> classList = new ArrayList<>();

    // UI elements for various states and actions.
    private RelativeLayout emptyStateView;
    private EditText editTextSearch;
    private TextView textCurrentDate;
    private TextView noResultsView;
    private Button buttonAddClassExisting;
    private Spinner sortSpinner;

    // Initializes the activity, sets up views, and wires up event listeners.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize the database manager and find all UI elements by their IDs.
        dbManager = new DatabaseManager(this);
        emptyStateView = findViewById(R.id.empty_state_view);
        editTextSearch = findViewById(R.id.edit_text_search);
        textCurrentDate = findViewById(R.id.text_date);
        noResultsView = findViewById(R.id.text_no_results);
        buttonAddClassExisting = findViewById(R.id.button_add_class_existing);
        sortSpinner = findViewById(R.id.sort_spinner);

        // Sets up the RecyclerView to display the list of classes.
        classRecyclerView = findViewById(R.id.class_recycler_view);
        classRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        classAdapter = new ClassAdapter(this, classList, noResultsView);
        classRecyclerView.setAdapter(classAdapter);

        // Set up click listeners for the various buttons and icons.
        Button addClassButtonEmpty = findViewById(R.id.button_add_class_empty);
        addClassButtonEmpty.setOnClickListener(v -> navigateToClassCreation());
        buttonAddClassExisting.setOnClickListener(v -> navigateToClassCreation());

        ImageView iconProfile = findViewById(R.id.icon_profile);
        iconProfile.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, ProfileActivity.class)));

        ImageView iconSettings = findViewById(R.id.icon_settings);
        iconSettings.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, SettingsActivity.class)));

        // Display the current date and set up the sort spinner.
        displayCurrentDate();
        setupSortSpinner();

        // Set up a listener to filter the class list as the user types in the search bar.
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                classAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // Reloads the class list every time the activity is resumed.
    @Override
    protected void onResume() {
        super.onResume();
        loadClasses();
    }

    // Displays the current date in the header.
    private void displayCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault());
        String currentDate = "Today is " + sdf.format(new Date());
        textCurrentDate.setText(currentDate);
    }

    // Navigates to the ClassCreationActivity.
    private void navigateToClassCreation() {
        startActivity(new Intent(DashboardActivity.this, ClassCreationActivity.class));
    }

    // Sets up the spinner for sorting the class list.
    private void setupSortSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.sort_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(adapter);
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sortClasses(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    // Sorts the class list based on the selected sort type.
    private void sortClasses(int sortType) {
        if (sortType == 0) { // Recently Added
            Collections.sort(classList, (c1, c2) -> Long.compare(c2.id, c1.id));
        } else { // A-Z
            Collections.sort(classList, (c1, c2) -> c1.subject.compareToIgnoreCase(c2.subject));
        }
        classAdapter.notifyDataSetChanged();
    }

    // Loads all classes from the database and updates the UI.
    private void loadClasses() {
        List<ClassData> dbClasses = dbManager.getAllClasses();
        classList.clear();
        classList.addAll(dbClasses);
        classAdapter.updateFullList(dbClasses);
        sortClasses(sortSpinner.getSelectedItemPosition());

        // Toggle visibility of views based on whether the class list is empty.
        if (classList.isEmpty()) {
            emptyStateView.setVisibility(View.VISIBLE);
            classRecyclerView.setVisibility(View.GONE);
            buttonAddClassExisting.setVisibility(View.GONE);
            sortSpinner.setVisibility(View.GONE);
        } else {
            emptyStateView.setVisibility(View.GONE);
            classRecyclerView.setVisibility(View.VISIBLE);
            buttonAddClassExisting.setVisibility(View.VISIBLE);
            sortSpinner.setVisibility(View.VISIBLE);
        }
    }
}
