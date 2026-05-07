package com.example.lemo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";
    private FirebaseAuth mAuth;
    private TextInputEditText emailInput, passwordInput;
    private MaterialButton loginButton;
    private TextView signUpPrompt;
    private boolean isProcessing = false;
    private Handler mainHandler;
    private boolean isActivityActive = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting LoginActivity");
        setContentView(R.layout.activity_login);

        try {
            mainHandler = new Handler(Looper.getMainLooper());
            mAuth = FirebaseAuth.getInstance();

            emailInput = findViewById(R.id.emailInput);
            passwordInput = findViewById(R.id.passwordInput);
            loginButton = findViewById(R.id.loginButton);
            signUpPrompt = findViewById(R.id.signUpPrompt);

            ImageView backButton = findViewById(R.id.backButton);
            backButton.setOnClickListener(v -> {
                startActivity(new Intent(LoginActivity.this, WelcomeActivity.class));
                finish();
            });

            setupClickListeners();
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing LoginActivity", e);
            Toast.makeText(this, "Error initializing login screen", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        isActivityActive = true;
        Log.d(TAG, "onStart: Activity is active");
    }

    @Override
    protected void onStop() {
        super.onStop();
        isActivityActive = false;
        Log.d(TAG, "onStop: Activity is inactive");
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(v -> {
            if (!isProcessing && isActivityActive) {
                login();
            }
        });

        signUpPrompt.setOnClickListener(v -> {
            if (!isProcessing && isActivityActive) {
                navigateToSignUp();
            }
        });
    }

    private void navigateToSignUp() {
        try {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "navigateToSignUp: Error navigating to SignUp", e);
            showToast("Error navigating to sign up");
        }
    }

    private void login() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showToast("Please fill in all fields");
            return;
        }

        if (!isActivityActive) {
            Log.w(TAG, "login: Activity is not active, aborting login");
            return;
        }

        isProcessing = true;
        loginButton.setEnabled(false);
        loginButton.setText("Logging in...");

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (!isActivityActive) {
                        Log.w(TAG, "login: Activity is not active, aborting login completion");
                        return;
                    }

                    if (task.isSuccessful()) {
                        Log.d(TAG, "login: Authentication successful");
                        navigateToMain();
                    } else {
                        Log.e(TAG, "login: Authentication failed", task.getException());
                        handleLoginError(task.getException());
                    }
                });
    }

    private void navigateToMain() {
        if (!isActivityActive) {
            Log.w(TAG, "navigateToMain: Activity is not active, aborting navigation");
            return;
        }

        try {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "navigateToMain: Error navigating to MainActivity", e);
            showToast("Error navigating to main screen");
            resetLoginState();
        }
    }

    private void handleLoginError(Exception exception) {
        if (!isActivityActive) {
            Log.w(TAG, "handleLoginError: Activity is not active, aborting error handling");
            return;
        }

        String errorMessage = exception != null ? exception.getMessage() : "Unknown error";
        Log.e(TAG, "handleLoginError: " + errorMessage);

        if (errorMessage != null) {
            if (errorMessage.contains("no user record")) {
                showToast("No account found with this email");
            } else if (errorMessage.contains("password is invalid")) {
                showToast("Incorrect password");
            } else if (errorMessage.contains("badly formatted")) {
                showToast("Invalid email format");
            } else {
                showToast("Login failed: " + errorMessage);
            }
        } else {
            showToast("Login failed. Please try again.");
        }
        resetLoginState();
    }

    private void resetLoginState() {
        if (!isActivityActive) {
            Log.w(TAG, "resetLoginState: Activity is not active, aborting state reset");
            return;
        }

        mainHandler.post(() -> {
            isProcessing = false;
            loginButton.setEnabled(true);
            loginButton.setText("Login");
        });
    }

    private void showToast(String message) {
        if (!isActivityActive) {
            Log.w(TAG, "showToast: Activity is not active, aborting toast");
            return;
        }

        mainHandler.post(() -> Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isActivityActive = false;
        Log.d(TAG, "onDestroy: Cleaning up LoginActivity");
    }
} 