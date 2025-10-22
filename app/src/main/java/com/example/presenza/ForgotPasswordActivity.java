package com.example.presenza;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.security.SecureRandom;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText emailEditText;
    private Button resetButton;
    private TextView backToLoginText;
    private LinearLayout tempPasswordContainer;
    private TextView temporaryPasswordTextView;
    private ImageView copyPasswordButton;

    private DatabaseManager dbManager;

    private static final String CHAR_LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String CHAR_UPPER = CHAR_LOWER.toUpperCase();
    private static final String NUMBER = "0123456789";
    private static final String OTHER_CHAR = "!@#$%^&*_+-=";
    private static final String PASSWORD_ALLOW_BASE = CHAR_LOWER + CHAR_UPPER + NUMBER + OTHER_CHAR;
    private static final SecureRandom random = new SecureRandom();

    private String generateTemporaryPassword(int length) {
        if (length < 1) throw new IllegalArgumentException();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int randomCharIndex = random.nextInt(PASSWORD_ALLOW_BASE.length());
            sb.append(PASSWORD_ALLOW_BASE.charAt(randomCharIndex));
        }
        return sb.toString();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        dbManager = new DatabaseManager(this);

        emailEditText = findViewById(R.id.edit_text_email_account);
        resetButton = findViewById(R.id.button_reset_password);
        backToLoginText = findViewById(R.id.text_back_to_login);
        tempPasswordContainer = findViewById(R.id.temp_password_container);
        temporaryPasswordTextView = findViewById(R.id.text_temporary_password);
        copyPasswordButton = findViewById(R.id.button_copy_password);

        resetButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your registered email.", Toast.LENGTH_SHORT).show();
            } 
            else if (dbManager.isEmailRegistered(email)) {
                String tempPassword = generateTemporaryPassword(10);

                if (dbManager.updateUserPassword(email, tempPassword)) {
                    temporaryPasswordTextView.setText(tempPassword);

                    tempPasswordContainer.setVisibility(View.VISIBLE);
                    resetButton.setVisibility(View.GONE);
                    emailEditText.setVisibility(View.GONE);

                    Toast.makeText(this, "Temporary password generated and updated! Use it to log in.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Failed to update password. Try again.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Email not found. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });

        copyPasswordButton.setOnClickListener(v -> {
            String tempPassword = temporaryPasswordTextView.getText().toString();

            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Temporary Password", tempPassword);

            if (clipboard != null) {
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Password copied to clipboard!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to copy password.", Toast.LENGTH_SHORT).show();
            }
        });

        backToLoginText.setOnClickListener(v -> {
            startActivity(new Intent(ForgotPasswordActivity.this, LoginActivity.class));
            finish();
        });
    }
}
