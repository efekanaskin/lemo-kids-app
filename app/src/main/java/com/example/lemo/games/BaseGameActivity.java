package com.example.lemo.games;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lemo.MainActivity;
import com.example.lemo.ProfileFragment;
import com.example.lemo.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public abstract class BaseGameActivity extends AppCompatActivity {
    private static final String TAG = "BaseGameActivity";
    protected static final int MAX_TRIES = 3;
    protected static final int POINTS_PER_SUCCESS = 1;

    protected FirebaseAuth mAuth;
    protected DatabaseReference mDatabase;
    protected int currentTries = 0;
    protected TextView triesTextView;
    protected MaterialButton submitButton;
    protected boolean isGameActive = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
    }

    @Override
    protected void onStart() {
        super.onStart();
        isGameActive = true;
    }

    @Override
    protected void onStop() {
        super.onStop();
        isGameActive = false;
    }

    protected void incrementTries() {
        if (!isGameActive) return;
        
        currentTries++;
        updateTriesDisplay();
        
        if (currentTries >= MAX_TRIES) {
            showGameOverDialog(false);
        }
    }

    protected void updateTriesDisplay() {
        if (triesTextView != null) {
            triesTextView.setText(getString(R.string.tries_remaining, MAX_TRIES - currentTries));
        }
    }

    protected void onGameSuccess() {
        if (!isGameActive) return;
        
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userPath = "users/" + currentUser.getUid();
            
            // Get current date for lastUpdated
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            
            // Update both total points and daily points
            mDatabase.child(userPath).get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    Integer currentPoints = snapshot.child("points").getValue(Integer.class);
                    Integer currentDailyPoints = snapshot.child("dailyPoints").getValue(Integer.class);
                    String lastUpdated = snapshot.child("lastUpdated").getValue(String.class);
                    
                    // Initialize points if null
                    int newPoints = (currentPoints != null ? currentPoints : 0) + POINTS_PER_SUCCESS;
                    int newDailyPoints = (currentDailyPoints != null ? currentDailyPoints : 0) + POINTS_PER_SUCCESS;
                    
                    // If it's a new day, reset daily points
                    if (lastUpdated == null || !lastUpdated.equals(today)) {
                        newDailyPoints = POINTS_PER_SUCCESS;
                    }
                    
                    // Update points in database
                    mDatabase.child(userPath).updateChildren(Map.of(
                        "points", newPoints,
                        "dailyPoints", newDailyPoints,
                        "lastUpdated", today
                    ));
                }
            });
        }
        
        showGameOverDialog(true);
    }

    protected void showGameOverDialog(boolean success) {
        if (!isGameActive) return;
        
        String title = success ? "Congratulations!" : "Game Over";
        String message = success ? 
            "You've earned " + POINTS_PER_SUCCESS + " point!" :
            "You've run out of tries. Try to work on this topic more and try again!";
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title)
               .setMessage(message)
               .setCancelable(false)
               .setPositiveButton("Return to Games", (dialog, which) -> finish());
        
        // Add Play Again button for both success and failure cases
        builder.setNegativeButton("Play Again", (dialog, which) -> recreate());
        
        builder.show();
    }

    // Abstract methods that must be implemented by specific games
    protected abstract void initializeGame();
    protected abstract void checkAnswer();
    protected abstract void resetGame();
} 