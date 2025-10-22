package com.example.presenza;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText emailUsernameEditText;
    private EditText passwordEditText;
    private ImageView togglePasswordVisibility;
    private CheckBox rememberMeCheckbox;
    private Button loginButton;
    private TextView signUpPrompt;
    private TextView forgotPasswordLink;

    private boolean isPasswordVisible = false;

    private DatabaseManager dbManager;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbManager = new DatabaseManager(this);
        sessionManager = new SessionManager(this);

        emailUsernameEditText = findViewById(R.id.edit_text_email_username);
        passwordEditText = findViewById(R.id.edit_text_password);
        togglePasswordVisibility = findViewById(R.id.toggle_password_visibility);
        rememberMeCheckbox = findViewById(R.id.checkbox_remember_me);
        loginButton = findViewById(R.id.button_login);
        signUpPrompt = findViewById(R.id.text_signup_prompt);
        forgotPasswordLink = findViewById(R.id.text_forgot_password);

        prefillEmailIfAvailable();

        togglePasswordVisibility.setOnClickListener(v -> {
            if (isPasswordVisible) {
                passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                togglePasswordVisibility.setImageResource(R.drawable.ic_visibility_off);
            } else {
                passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                togglePasswordVisibility.setImageResource(R.drawable.ic_visibility);
            }
            passwordEditText.setSelection(passwordEditText.getText().length());
            isPasswordVisible = !isPasswordVisible;
        });

        String fullText = signUpPrompt.getText().toString();
        SpannableString spannableString = new SpannableString(fullText);
        ClickableSpan signUpClickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            }
        };
        int startIndex = fullText.indexOf("Sign up!");
        int endIndex = startIndex + "Sign up!".length();
        if (startIndex != -1) {
            spannableString.setSpan(signUpClickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        signUpPrompt.setText(spannableString);
        signUpPrompt.setMovementMethod(LinkMovementMethod.getInstance());

        forgotPasswordLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

        loginButton.setOnClickListener(v -> handleLogin());
    }

    private void prefillEmailIfAvailable() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("EMAIL_PREFILL")) {
            String prefillEmail = intent.getStringExtra("EMAIL_PREFILL");
            emailUsernameEditText.setText(prefillEmail);
            passwordEditText.requestFocus();
        }
    }

    private void handleLogin() {
        String email = emailUsernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        boolean rememberMe = rememberMeCheckbox.isChecked();

        if (email.isEmpty()) {
            emailUsernameEditText.setError("Email/Username is required");
            return;
        }
        if (password.isEmpty()) {
            passwordEditText.setError("Password is required");
            return;
        }

        boolean loginSuccess = dbManager.checkLoginCredentials(email, password);

        if (loginSuccess) {
            sessionManager.setLogin(true);
            sessionManager.saveEmail(email);

            Toast.makeText(this, "Login Successful! Welcome.", Toast.LENGTH_SHORT).show();

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Intent dashboardIntent = new Intent(LoginActivity.this, DashboardActivity.class);
                startActivity(dashboardIntent);
                finish();
            }, 1500);

        } else {
            Toast.makeText(this, "Invalid email or password.", Toast.LENGTH_LONG).show();
        }
    }
}
