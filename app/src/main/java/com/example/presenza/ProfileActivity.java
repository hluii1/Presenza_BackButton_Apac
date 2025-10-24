package com.example.presenza;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.util.Log;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "UserProfilePrefs";
    private static final String KEY_USER_NAME = "UserName";
    private static final String KEY_PROFILE_URI = "ProfilePhotoUri";

    private static final int PERMISSION_REQUEST_CODE = 1001;

    private CircleImageView imageProfilePicture;
    private TextView textUserName;
    private TextView textUserEmail;

    private ActivityResultLauncher<String> imagePickerLauncher;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);

        imageProfilePicture = findViewById(R.id.image_profile_picture);
        textUserName = findViewById(R.id.text_user_name);
        textUserEmail = findViewById(R.id.text_user_email);
        ImageView iconEditName = findViewById(R.id.icon_edit_name);
        Button changePasswordButton = findViewById(R.id.button_change_password);

        findViewById(R.id.icon_back_button).setOnClickListener(v -> finish());
        findViewById(R.id.button_logout).setOnClickListener(v -> showLogoutConfirmation());

        setupImagePickerLauncher();
        loadProfileData();

        iconEditName.setOnClickListener(v -> showEditNameDialog());
        imageProfilePicture.setOnClickListener(v -> checkAndRequestPermission());
        changePasswordButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChangePasswordActivity.class);
            startActivity(intent);
        });
    }

    private void setupImagePickerLauncher() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        saveProfilePhotoUri(uri);
                        displayProfilePhoto(uri);
                    }
                }
        );
    }

    private void checkAndRequestPermission() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            showPhotoEditOption();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showPhotoEditOption();
            } else {
                Toast.makeText(this, "Permission denied. Cannot select a photo from the gallery.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedName = prefs.getString(KEY_USER_NAME, "");
        if (TextUtils.isEmpty(savedName)) {
            textUserName.setText("[Tap icon to enter name]");
        } else {
            textUserName.setText(savedName);
        }

        textUserEmail.setText(sessionManager.getEmail());

        String uriString = prefs.getString(KEY_PROFILE_URI, null);
        if (uriString != null) {
            displayProfilePhoto(Uri.parse(uriString));
        }
    }

    private void displayProfilePhoto(Uri uri) {
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException e) {
            Log.e("ProfileActivity", "Failed to persist URI permission", e);
        }

        Glide.with(this)
                .load(uri)
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(imageProfilePicture);
    }

    private void saveProfilePhotoUri(Uri uri) {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        editor.putString(KEY_PROFILE_URI, uri.toString());
        editor.apply();
    }

    private void showPhotoEditOption() {
        new AlertDialog.Builder(this)
                .setTitle("Change Profile Photo")
                .setMessage("Do you want to upload a new photo from your gallery?")
                .setPositiveButton("Yes, Upload", (dialog, which) -> imagePickerLauncher.launch("image/*"))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditNameDialog() {
        final EditText input = new EditText(this);
        input.setHint("Enter your name");
        String currentName = textUserName.getText().toString();
        if (!currentName.equals("[Tap icon to enter name]")) {
            input.setText(currentName);
        }

        new AlertDialog.Builder(this)
                .setTitle("Edit Your Name")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!TextUtils.isEmpty(newName)) {
                        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
                        editor.putString(KEY_USER_NAME, newName);
                        editor.apply();
                        textUserName.setText(newName);
                        Toast.makeText(this, "Name updated!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Name cannot be empty.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void handleLogout() {
        sessionManager.clearSession();
        Intent loginIntent = new Intent(ProfileActivity.this, LoginActivity.class);
        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(loginIntent);
        finish();
    }
    private void showLogoutConfirmation() {
            new AlertDialog.Builder(this)
            .setTitle("Confirm Logout")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Logout", (dialog, which) -> handleLogout())
            .setNegativeButton("Cancel", null)
            .show();
    }
}

