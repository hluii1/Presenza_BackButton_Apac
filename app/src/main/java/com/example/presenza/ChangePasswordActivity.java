package com.example.presenza;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText editTextNewPassword;
    private EditText editTextConfirmPassword;
    private Button buttonUpdatePassword;

    // ADDED: Database Manager instance
    private DatabaseManager dbManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        // ADDED: Initialize Database Manager
        dbManager = new DatabaseManager(this);

        // Initialize Views
        editTextNewPassword = findViewById(R.id.edit_text_new_password);
        editTextConfirmPassword = findViewById(R.id.edit_text_confirm_password);
        buttonUpdatePassword = findViewById(R.id.button_update_password);

        // Set up Listener
        buttonUpdatePassword.setOnClickListener(v -> showUpdatePasswordConfirmation());

    }

    private void showUpdatePasswordConfirmation() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirm Password Update")
                .setMessage("Are you sure you want to update your password?")
                .setPositiveButton("Yes", (dialog, which) -> attemptPasswordChange())
                .setNegativeButton("No", null)
                .show();
    }


    /**
     * Handles validation and the attempt to change the password.
     */
    private void attemptPasswordChange() {
        // Reset errors
        editTextNewPassword.setError(null);
        editTextConfirmPassword.setError(null);

        String newPassword = editTextNewPassword.getText().toString();
        String confirmPassword = editTextConfirmPassword.getText().toString();

        boolean cancel = false;
        View focusView = null;

        // Check for a valid new password.
        if (TextUtils.isEmpty(newPassword) || newPassword.length() < 6) {
            editTextNewPassword.setError("Password must be at least 6 characters long.");
            focusView = editTextNewPassword;
            cancel = true;
        }

        // Check if passwords match.
        if (!newPassword.equals(confirmPassword)) {
            editTextConfirmPassword.setError("Passwords do not match.");
            focusView = editTextConfirmPassword;
            cancel = true;
        }

        if (cancel) {
            // There was an error; don't attempt to save and focus the view.
            if (focusView != null) {
                focusView.requestFocus();
            }
        } else {
            // All checks passed, proceed with password change logic
            performPasswordUpdate(newPassword);
        }
    }

    /**
     * **MODIFIED LOGIC:** Updates the user's password in the database
     * using the email stored in SharedPreferences.
     * @param newPassword The validated new password.
     */
    private void performPasswordUpdate(String newPassword) {
        // 1. Get the email of the currently logged-in user from the session
        String currentUserEmail = getCurrentUserEmail();

        if (currentUserEmail.equals("SESSION_ERROR")) {
            Toast.makeText(this, "Error: Cannot identify the logged-in user. Please log in again.", Toast.LENGTH_LONG).show();
            return;
        }

        // 2. Update the password in the database
        // This relies on you having a working updateUserPassword(email, newPassword) method in DatabaseManager
        if (dbManager.updateUserPassword(currentUserEmail, newPassword)) {
            Toast.makeText(this, "Password successfully updated! You can now log in with your new password.", Toast.LENGTH_LONG).show();
            // Finish the activity to return to SettingsActivity
            finish();
        } else {
            Toast.makeText(this, "Failed to update password in the database. Try again.", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * **IMPLEMENTATION:** Retrieves the email of the current logged-in user
     * from SharedPreferences (where it was saved during login).
     */
    private String getCurrentUserEmail() {
        SharedPreferences prefs = getSharedPreferences("PresenzaPrefs", Context.MODE_PRIVATE);
        // Returns the stored email or "SESSION_ERROR" if not found.
        return prefs.getString("CURRENT_USER_EMAIL", "SESSION_ERROR");
    }
}
