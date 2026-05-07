package com.example.lemo.games;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.app.AlertDialog;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lemo.R;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ClockGameActivity extends BaseGameActivity {
    private static final String TAG = "ClockGameActivity";
    private static final int QUESTIONS_PER_GAME = 4;
    private static final int MINUTES_INTERVAL = 5; // Only use multiples of 5 for minutes

    private ImageView hourHand;
    private ImageView minuteHand;
    private GridLayout optionsGrid;
    private RadioButton[] optionButtons;
    private MaterialCardView[] optionCards;
    private int currentQuestion = 0;
    private int correctAnswerIndex = 0;
    private Random random = new Random();

    private static class TimeOption {
        int hour;
        int minute;
        String formattedTime;

        TimeOption(int hour, int minute, String formattedTime) {
            this.hour = hour;
            this.minute = minute;
            this.formattedTime = formattedTime;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clock_game);

        // Initialize views
        hourHand = findViewById(R.id.hourHand);
        minuteHand = findViewById(R.id.minuteHand);
        optionsGrid = findViewById(R.id.optionsGrid);
        optionButtons = new RadioButton[] {
            findViewById(R.id.option1),
            findViewById(R.id.option2),
            findViewById(R.id.option3),
            findViewById(R.id.option4)
        };
        optionCards = new MaterialCardView[] {
            findViewById(R.id.option1Card),
            findViewById(R.id.option2Card),
            findViewById(R.id.option3Card),
            findViewById(R.id.option4Card)
        };
        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        // Set up clock hands after layout measurement
        hourHand.post(() -> {
            hourHand.setPivotX(0); // Left edge
            hourHand.setPivotY(hourHand.getHeight() / 2f); // Vertical center
        });

        minuteHand.post(() -> {
            minuteHand.setPivotX(0); // Left edge
            minuteHand.setPivotY(minuteHand.getHeight() / 2f); // Vertical center
        });

        // Set up radio group behavior
        for (RadioButton button : optionButtons) {
            button.setOnClickListener(v -> {
                // Uncheck other buttons
                for (RadioButton otherButton : optionButtons) {
                    if (otherButton != button) {
                        otherButton.setChecked(false);
                    }
                }
                button.setChecked(true);
            });
        }

        // Set up submit button
        submitButton = findViewById(R.id.submitButton);
        submitButton.setOnClickListener(v -> checkAnswer());

        // Initialize the game
        initializeGame();
        // Initialize tries display
        updateTriesDisplay();
    }

    @Override
    protected void initializeGame() {
        currentQuestion = 0;
        currentTries = 0;
        updateTriesDisplay();
        generateNewQuestion();
    }

    @Override
    protected void checkAnswer() {
        int selectedIndex = -1;
        for (int i = 0; i < optionButtons.length; i++) {
            if (optionButtons[i].isChecked()) {
                selectedIndex = i;
                break;
            }
        }

        if (selectedIndex == -1) {
            // No option selected
            return;
        }

        boolean isCorrect = selectedIndex == correctAnswerIndex;
        Log.d(TAG, "Answer checked - isCorrect: " + isCorrect);

        if (isCorrect) {
            currentQuestion++;
            if (currentQuestion >= QUESTIONS_PER_GAME) {
                onGameSuccess();
            } else {
                generateNewQuestion();
            }
        } else {
            incrementTries();
            int remainingTries = MAX_TRIES - currentTries;
            if (remainingTries <= 0) {
                // Show dialog with correct answer for final wrong attempt
                String correctTime = optionButtons[correctAnswerIndex].getText().toString();
                showGameOverDialogWithMessage("The correct time was: " + correctTime);
            } else {
                String triesText = remainingTries == 1 ? "try" : "tries";
                Toast.makeText(this, "Try again! " + remainingTries + " " + triesText + " remaining", 
                    Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void resetGame() {
        currentQuestion = 0;
        currentTries = 0;
        updateTriesDisplay();
        // Reset all option buttons
        for (RadioButton button : optionButtons) {
            button.setChecked(false);
        }
        for (MaterialCardView card : optionCards) {
            card.setCardBackgroundColor(getColor(android.R.color.white));
        }
        generateNewQuestion();
    }

    private void generateNewQuestion() {
        // Generate random time
        int hour = random.nextInt(12) + 1; // 1-12
        int minute = (random.nextInt(12) * MINUTES_INTERVAL); // 0-55 in steps of 5

        // Generate options first using the original time values
        List<TimeOption> options = generateOptions(hour, minute);
        correctAnswerIndex = random.nextInt(4);

        // Shuffle options but keep track of correct answer
        TimeOption correctOption = options.get(0);
        Collections.shuffle(options);
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i) == correctOption) {
                correctAnswerIndex = i;
                break;
            }
        }

        // Set option texts and reset states
        for (int i = 0; i < optionButtons.length; i++) {
            TimeOption option = options.get(i);
            optionButtons[i].setText(option.formattedTime);
            optionButtons[i].setChecked(false);
            optionCards[i].setCardBackgroundColor(getColor(android.R.color.white));
        }

        // Set clock hands after generating options
        setClockHands(hour, minute);
    }

    @Override
    protected void updateTriesDisplay() {
        TextView triesTextView = findViewById(R.id.triesTextView);
        triesTextView.setText(getString(R.string.tries_remaining, MAX_TRIES - currentTries));
    }

    private void setClockHands(int hour, int minute) {
        // Calculate hour hand angle (each hour is 30 degrees, plus minute contribution)
        float hourDegrees = (hour * 30f) + (minute / 60f * 30f);
        // Adjust for 0 degrees at 12 o'clock (subtract 90 degrees from 3 o'clock position)
        hourDegrees = hourDegrees - 90;
        if (hourDegrees < 0) hourDegrees += 360;
        
        // Calculate minute hand angle (each minute is 6 degrees)
        float minuteDegrees = minute * 6f;
        // Adjust for 0 degrees at 12 o'clock
        minuteDegrees = minuteDegrees - 90;
        if (minuteDegrees < 0) minuteDegrees += 360;

        // Apply rotations
        hourHand.setRotation(hourDegrees);
        minuteHand.setRotation(minuteDegrees);
    }

    private List<TimeOption> generateOptions(int correctHour, int correctMinute) {
        List<TimeOption> options = new ArrayList<>();
        
        // Add correct option
        options.add(new TimeOption(correctHour, correctMinute, formatTime(correctHour, correctMinute)));

        // Generate option with same hour but different minute
        int differentMinute;
        do {
            differentMinute = (random.nextInt(12) * MINUTES_INTERVAL);
        } while (differentMinute == correctMinute);
        options.add(new TimeOption(correctHour, differentMinute, formatTime(correctHour, differentMinute)));

        // Generate option with different hour but same minute
        int differentHour;
        do {
            differentHour = random.nextInt(12) + 1;
        } while (differentHour == correctHour);
        options.add(new TimeOption(differentHour, correctMinute, formatTime(differentHour, correctMinute)));

        // Generate option with both different
        int differentHour2;
        int differentMinute2;
        do {
            differentHour2 = random.nextInt(12) + 1;
            differentMinute2 = (random.nextInt(12) * MINUTES_INTERVAL);
        } while ((differentHour2 == correctHour && differentMinute2 == correctMinute) ||
                 (differentHour2 == differentHour && differentMinute2 == differentMinute));
        options.add(new TimeOption(differentHour2, differentMinute2, formatTime(differentHour2, differentMinute2)));

        return options;
    }

    private String formatTime(int hour, int minute) {
        if (minute == 0) {
            return getString(R.string.time_oclock, hour);
        } else if (minute == 30) {
            return getString(R.string.time_half_past, hour);
        } else if (minute == 15) {
            return getString(R.string.time_quarter_past, hour);
        } else if (minute == 45) {
            return getString(R.string.time_quarter_to, hour + 1);
        } else if (minute < 30) {
            return getString(R.string.time_past, minute, hour);
        } else {
            return getString(R.string.time_to, 60 - minute, hour + 1);
        }
    }

    // Show dialog with custom message for final wrong attempt
    private void showGameOverDialogWithMessage(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Game Over")
               .setMessage(message)
               .setCancelable(false)
               .setPositiveButton("Return to Games", (dialog, which) -> finish())
               .setNegativeButton("Try Again", (dialog, which) -> recreate())
               .show();
    }

    // Override to use default message for success case
    @Override
    protected void showGameOverDialog(boolean success) {
        if (success) {
            super.showGameOverDialog(true);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
} 