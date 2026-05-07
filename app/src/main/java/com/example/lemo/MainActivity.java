package com.example.lemo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private FirebaseAuth mAuth;
    private boolean isFinishing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting MainActivity");
        
        try {
            setContentView(R.layout.activity_main);
            mAuth = FirebaseAuth.getInstance();

            // Check if user is logged in
            if (mAuth.getCurrentUser() == null) {
                Log.d(TAG, "onCreate: No user logged in, redirecting to WelcomeActivity");
                navigateToWelcome();
                return;
            }

            setupBottomNavigation();
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing MainActivity", e);
            navigateToWelcome();
        }
    }

    private void setupBottomNavigation() {
        try {
            BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                Fragment selectedFragment = null;
                int itemId = item.getItemId();

                if (itemId == R.id.navigation_home) {
                    selectedFragment = new HomeFragment();
                } else if (itemId == R.id.navigation_profile) {
                    selectedFragment = new ProfileFragment();
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragmentContainer, selectedFragment)
                            .commit();
                    return true;
                }
                return false;
            });

            // Set default fragment
            if (getSupportFragmentManager().findFragmentById(R.id.fragmentContainer) == null) {
                bottomNavigationView.setSelectedItemId(R.id.navigation_home);
            }
        } catch (Exception e) {
            Log.e(TAG, "setupBottomNavigation: Error setting up navigation", e);
        }
    }

    private void navigateToWelcome() {
        if (!isFinishing) {
            isFinishing = true;
            Intent intent = new Intent(MainActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: Checking authentication");
        try {
            if (mAuth.getCurrentUser() == null) {
                navigateToWelcome();
            }
        } catch (Exception e) {
            Log.e(TAG, "onStart: Error checking authentication", e);
            navigateToWelcome();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Cleaning up MainActivity");
    }
}