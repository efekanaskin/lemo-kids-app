package com.example.lemo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {
    private static final String TAG = "SignUpActivity";
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private TextInputLayout nameLayout, emailLayout, passwordLayout;
    private TextInputEditText nameInput, emailInput, passwordInput;
    private MaterialButton signUpButton;
    private TextView loginPrompt;
    private ImageView selectedAvatar;
    private TextView avatarWarning;
    private String selectedAvatarName = null;
    private boolean isSigningUp = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting SignUpActivity");
        setContentView(R.layout.activity_signup);

        try {
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();

            nameLayout = findViewById(R.id.nameLayout);
            emailLayout = findViewById(R.id.emailLayout);
            passwordLayout = findViewById(R.id.passwordLayout);
            nameInput = findViewById(R.id.nameInput);
            emailInput = findViewById(R.id.emailInput);
            passwordInput = findViewById(R.id.passwordInput);
            signUpButton = findViewById(R.id.signUpButton);
            loginPrompt = findViewById(R.id.loginPrompt);
            selectedAvatar = findViewById(R.id.selectedAvatar);
            avatarWarning = findViewById(R.id.avatarWarning);

            // Set initial avatar preview to avatar_0
            selectedAvatar.setImageResource(R.drawable.avatar_0);

            // Add back button to top left
            ImageView backButton = findViewById(R.id.backButton);
            backButton.setOnClickListener(v -> {
                startActivity(new Intent(SignUpActivity.this, WelcomeActivity.class));
                finish();
            });

            setupAvatarSelection();
            setupClickListeners();
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing SignUpActivity", e);
            Toast.makeText(this, "Error initializing sign up screen", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupAvatarSelection() {
        int[] avatarIds = { R.id.avatar1, R.id.avatar2, R.id.avatar3, R.id.avatar4, R.id.avatar5, R.id.avatar6, R.id.avatar7, R.id.avatar8 };
        String[] avatarNames = { "avatar_1", "avatar_2", "avatar_3", "avatar_4", "avatar_5", "avatar_6", "avatar_7", "avatar_8" };
        int[] avatarDrawables = { R.drawable.avatar_1, R.drawable.avatar_2, R.drawable.avatar_3, R.drawable.avatar_4, R.drawable.avatar_5, R.drawable.avatar_6, R.drawable.avatar_7, R.drawable.avatar_8 };

        for (int i = 0; i < avatarIds.length; i++) {
            ImageView avatarView = findViewById(avatarIds[i]);
            int avatarDrawable = avatarDrawables[i];
            String avatarName = avatarNames[i];
            avatarView.setOnClickListener(v -> {
                selectedAvatarName = avatarName;
                selectedAvatar.setImageResource(avatarDrawable);
                avatarWarning.setVisibility(View.GONE);
                findViewById(R.id.chooseAvatarText).setVisibility(View.GONE);
            });
        }
    }

    private void setupClickListeners() {
        signUpButton.setOnClickListener(v -> {
            if (!isSigningUp) {
                signUp();
            }
        });

        loginPrompt.setOnClickListener(v -> {
            if (!isSigningUp) {
                navigateToLogin();
            }
        });
    }

    private void navigateToLogin() {
        try {
            startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            finish();
        } catch (Exception e) {
            Log.e(TAG, "navigateToLogin: Error navigating to Login", e);
            Toast.makeText(this, "Error navigating to login", Toast.LENGTH_SHORT).show();
        }
    }

    private void signUp() {
        if (selectedAvatarName == null) {
            avatarWarning.setVisibility(View.VISIBLE);
            return;
        }

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // Reset errors
        nameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);

        // Validate inputs
        if (name.isEmpty()) {
            nameLayout.setError("Name is required");
            return;
        }

        if (email.isEmpty()) {
            emailLayout.setError("Email is required");
            return;
        }

        if (password.isEmpty()) {
            passwordLayout.setError("Password is required");
            return;
        }

        if (password.length() < 6) {
            passwordLayout.setError("Password must be at least 6 characters");
            return;
        }

        isSigningUp = true;
        signUpButton.setEnabled(false);
        loginPrompt.setEnabled(false);

        Log.d(TAG, "Starting Firebase sign up...");
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, task -> {
                if (task.isSuccessful()) {
                    Log.d(TAG, "Firebase sign up successful");
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        // Create user data
                        Map<String, Object> userData = new HashMap<>();
                        userData.put("name", name);
                        userData.put("email", email);
                        userData.put("avatar", selectedAvatarName);
                        userData.put("points", 0);
                        userData.put("level", 0);

                        Log.d(TAG, "Saving user data to database...");
                        // Save to database
                        mDatabase.child("users").child(user.getUid()).setValue(userData)
                            .addOnSuccessListener(aVoid -> {
                                Log.d(TAG, "User data saved successfully, confirming data...");
                                // Read the data back to confirm it's available
                                mDatabase.child("users").child(user.getUid()).addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                                        if (snapshot.exists()) {
                                            Log.d(TAG, "User data confirmed in database, navigating to main");
                                            Toast.makeText(SignUpActivity.this, "Sign up successful!", Toast.LENGTH_SHORT).show();
                                            // Remove the delay and navigate immediately
                                            navigateToMain();
                                        } else {
                                            Log.e(TAG, "User data not found after write!");
                                            showError("Sign up failed: Data not found after write.");
                                            resetSignUpState();
                                        }
                                    }
                                    @Override
                                    public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                                        Log.e(TAG, "Error confirming user data", error.toException());
                                        showError("Sign up failed: Could not confirm data.");
                                        resetSignUpState();
                                    }
                                });
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error saving user data", e);
                                showError("Failed to save user data");
                                resetSignUpState();
                            });
                    } else {
                        Log.e(TAG, "FirebaseUser is null after sign up");
                        showError("Sign up failed: User is null");
                        resetSignUpState();
                    }
                } else {
                    Log.e(TAG, "Sign up failed", task.getException());
                    showError("Sign up failed: " + task.getException().getMessage());
                    resetSignUpState();
                }
            });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void navigateToMain() {
        try {
            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "navigateToMain: Error navigating to MainActivity", e);
            Toast.makeText(this, "Error navigating to main screen", Toast.LENGTH_SHORT).show();
            resetSignUpState();
        }
    }

    private void resetSignUpState() {
        isSigningUp = false;
        signUpButton.setEnabled(true);
        loginPrompt.setEnabled(true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Cleaning up SignUpActivity");
    }
} 