package com.example.presenza;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ClassCreationActivity extends AppCompatActivity {

    private EditText subjectEditText;
    private EditText classNameEditText;
    private Button addStudentsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_creation);

        subjectEditText = findViewById(R.id.edit_text_subject);
        classNameEditText = findViewById(R.id.edit_text_class_name);
        addStudentsButton = findViewById(R.id.button_add_students);

        findViewById(R.id.icon_back_button).setOnClickListener(v -> finish());

        addStudentsButton.setOnClickListener(v -> {
            String subject = subjectEditText.getText().toString().trim();
            String className = classNameEditText.getText().toString().trim();

            if (subject.isEmpty() || className.isEmpty()) {
                Toast.makeText(ClassCreationActivity.this, "Please fill in both Subject and Class Name.", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(ClassCreationActivity.this, AddStudentsActivity.class);
                intent.putExtra("SUBJECT_NAME", subject);
                intent.putExtra("CLASS_NAME", className);
                startActivity(intent);
            }
        });
    }
}
