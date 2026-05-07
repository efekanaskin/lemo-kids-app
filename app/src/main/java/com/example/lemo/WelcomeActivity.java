package com.example.lemo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class WelcomeActivity extends AppCompatActivity {
    private static final String TAG = "WelcomeActivity";
    private MaterialButton signUpButton, loginButton;
    private FirebaseAuth mAuth;
    private boolean isFinishing = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting WelcomeActivity");
        
        try {
            setContentView(R.layout.activity_welcome);
            mAuth = FirebaseAuth.getInstance();

            // Delay the auth check to ensure the activity is fully created
            mainHandler.postDelayed(this::checkAuthAndSetup, 100);
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing WelcomeActivity", e);
            finish();
        }
    }

    private void checkAuthAndSetup() {
        try {
            if (mAuth.getCurrentUser() != null) {
                Log.d(TAG, "checkAuthAndSetup: User is logged in, going to MainActivity");
                navigateToMain();
            } else {
                Log.d(TAG, "checkAuthAndSetup: No user logged in, setting up welcome screen");
                setupButtons();
            }
        } catch (Exception e) {
            Log.e(TAG, "checkAuthAndSetup: Error checking auth", e);
            setupButtons();
        }
    }

    private void setupButtons() {
        try {
            signUpButton = findViewById(R.id.signUpButton);
            loginButton = findViewById(R.id.loginButton);

            if (signUpButton != null) {
                signUpButton.setOnClickListener(v -> {
                    if (!isFinishing) {
                        Log.d(TAG, "Sign Up button clicked");
                        navigateToSignUp();
                    }
                });
            }

            if (loginButton != null) {
                loginButton.setOnClickListener(v -> {
                    if (!isFinishing) {
                        Log.d(TAG, "Login button clicked");
                        navigateToLogin();
                    }
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "setupButtons: Error setting up buttons", e);
        }
    }

    private void navigateToSignUp() {
        if (!isFinishing) {
            try {
                Intent intent = new Intent(WelcomeActivity.this, SignUpActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                Log.e(TAG, "navigateToSignUp: Error navigating to SignUp", e);
            }
        }
    }

    private void navigateToLogin() {
        if (!isFinishing) {
            try {
                Intent intent = new Intent(WelcomeActivity.this, LoginActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                Log.e(TAG, "navigateToLogin: Error navigating to Login", e);
            }
        }
    }

    private void navigateToMain() {
        if (!isFinishing) {
            try {
                isFinishing = true;
                Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } catch (Exception e) {
                Log.e(TAG, "navigateToMain: Error navigating to Main", e);
                isFinishing = false;
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: Activity started");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Activity resumed");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Activity paused");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: Activity stopped");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Cleaning up WelcomeActivity");
        mainHandler.removeCallbacksAndMessages(null);
    }
} 