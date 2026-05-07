package com.example.lemo.games;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.lemo.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SeasonsGameActivity extends BaseGameActivity {
    private static final String TAG = "SeasonsGameActivity";
    private static final String[] SEASONS = {"Summer", "Autumn", "Winter", "Spring"};
    private static final int[] SEASON_IMAGES = {
        R.drawable.s_summer,
        R.drawable.s_autumn,
        R.drawable.s_winter,
        R.drawable.s_spring
    };

    private ImageView backButton;
    private ImageView seasonImage;
    private View multipleChoiceContainer;
    private TextInputLayout textInputLayout;
    private MaterialButton[] optionButtons;
    private MaterialButton submitButton;
    private TextInputEditText seasonInput;
    private Random random;
    private List<Integer> remainingSeasons;
    private int currentSeasonIndex;
    private boolean isMultipleChoiceMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seasons_game);

        // Initialize views
        initializeViews();
        setupClickListeners();

        // Initialize variables
        random = new Random();
        remainingSeasons = new ArrayList<>();
        currentTries = 0;
        updateTriesDisplay();

        // Start the game
        initializeGame();
    }

    private void initializeViews() {
        backButton = findViewById(R.id.backButton);
        seasonImage = findViewById(R.id.seasonImage);
        multipleChoiceContainer = findViewById(R.id.multipleChoiceContainer);
        textInputLayout = findViewById(R.id.textInputLayout);
        submitButton = findViewById(R.id.submitButton);
        seasonInput = findViewById(R.id.seasonInput);

        optionButtons = new MaterialButton[] {
            findViewById(R.id.option1),
            findViewById(R.id.option2),
            findViewById(R.id.option3),
            findViewById(R.id.option4)
        };
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());
        submitButton.setOnClickListener(v -> checkAnswer());

        for (MaterialButton button : optionButtons) {
            button.setOnClickListener(v -> {
                // Uncheck other buttons
                for (MaterialButton otherButton : optionButtons) {
                    if (otherButton != button) {
                        otherButton.setStrokeColor(getColorStateList(R.color.outline));
                    }
                }
                // Highlight selected button
                button.setStrokeColor(getColorStateList(R.color.primary));
            });
        }
    }

    @Override
    protected void initializeGame() {
        // Reset game state
        currentTries = 0;
        updateTriesDisplay();
        
        // Initialize remaining seasons
        remainingSeasons.clear();
        for (int i = 0; i < SEASONS.length; i++) {
            remainingSeasons.add(i);
        }
        Collections.shuffle(remainingSeasons);

        // Start with multiple choice mode
        isMultipleChoiceMode = true;
        showNextSeason();
    }

    private void showNextSeason() {
        if (remainingSeasons.isEmpty()) {
            onGameSuccess();
            return;
        }

        // Get next season
        currentSeasonIndex = remainingSeasons.remove(0);
        seasonImage.setImageResource(SEASON_IMAGES[currentSeasonIndex]);

        // Toggle between multiple choice and text input
        isMultipleChoiceMode = !isMultipleChoiceMode;
        multipleChoiceContainer.setVisibility(isMultipleChoiceMode ? View.VISIBLE : View.GONE);
        textInputLayout.setVisibility(isMultipleChoiceMode ? View.GONE : View.VISIBLE);

        if (isMultipleChoiceMode) {
            setupMultipleChoice();
        } else {
            seasonInput.setText("");
        }
    }

    private void setupMultipleChoice() {
        // Create list of all seasons
        List<String> options = new ArrayList<>(Arrays.asList(SEASONS));
        // Remove the correct answer
        String correctAnswer = SEASONS[currentSeasonIndex];
        options.remove(correctAnswer);
        // Shuffle remaining options
        Collections.shuffle(options);
        // Add correct answer at random position
        int correctPosition = random.nextInt(4);
        options.add(correctPosition, correctAnswer);

        // Set button texts
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setText(options.get(i));
            optionButtons[i].setStrokeColor(getColorStateList(R.color.outline));
        }
    }

    @Override
    protected void checkAnswer() {
        boolean isCorrect = false;

        if (isMultipleChoiceMode) {
            // Check which button is selected
            for (MaterialButton button : optionButtons) {
                if (button.getStrokeColor().equals(getColorStateList(R.color.primary))) {
                    isCorrect = button.getText().toString().equals(SEASONS[currentSeasonIndex]);
                    break;
                }
            }
        } else {
            // Check text input
            String input = seasonInput.getText().toString().trim();
            isCorrect = input.equalsIgnoreCase(SEASONS[currentSeasonIndex]);
        }

        if (isCorrect) {
            showNextSeason();
        } else {
            incrementTries();
            int remainingTries = MAX_TRIES - currentTries;
            if (remainingTries <= 0) {
                showGameOverDialogWithMessage("The correct season was: " + SEASONS[currentSeasonIndex]);
            } else {
                String triesText = remainingTries == 1 ? "try" : "tries";
                Toast.makeText(this, "Try again! " + remainingTries + " " + triesText + " remaining", 
                    Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void resetGame() {
        initializeGame();
    }

    private void showGameOverDialogWithMessage(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Game Over")
               .setMessage(message)
               .setCancelable(false)
               .setPositiveButton("Return to Games", (dialog, which) -> finish())
               .setNegativeButton("Try Again", (dialog, which) -> recreate())
               .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
} 