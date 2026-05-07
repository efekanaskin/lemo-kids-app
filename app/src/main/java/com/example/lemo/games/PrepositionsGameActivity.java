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

public class PrepositionsGameActivity extends BaseGameActivity {
    private static final String TAG = "PrepositionsGameActivity";
    private static final String[] PREPOSITIONS = {"right", "left", "inside", "between", "on", "behind", "front"};
    private static final int[] PREPOSITION_IMAGES = {
        R.drawable.p_right,
        R.drawable.p_left,
        R.drawable.p_inside,
        R.drawable.p_between,
        R.drawable.p_on,
        R.drawable.p_behind,
        R.drawable.p_front
    };

    private static final String[] PREPOSITION_PHRASES = {
        "Lemo is to the ... of the box",
        "Lemo is to the ... of the box",
        "Lemo is ... the box",
        "Lemo is ... the boxes",
        "Lemo is ... the box",
        "Lemo is ... the box",
        "Lemo is in ... of the box"
    };

    private ImageView backButton;
    private ImageView prepositionImage;
    private TextView questionText;
    private View multipleChoiceContainer;
    private TextInputLayout textInputLayout;
    private MaterialButton[] optionButtons;
    private MaterialButton submitButton;
    private TextInputEditText prepositionInput;
    private Random random;
    private List<Integer> remainingPrepositions;
    private int currentPrepositionIndex;
    private boolean isMultipleChoiceMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prepositions_game);

        // Initialize views
        initializeViews();
        setupClickListeners();

        // Initialize variables
        random = new Random();
        remainingPrepositions = new ArrayList<>();
        currentTries = 0;
        updateTriesDisplay();

        // Start the game
        initializeGame();
    }

    private void initializeViews() {
        backButton = findViewById(R.id.backButton);
        prepositionImage = findViewById(R.id.prepositionImage);
        questionText = findViewById(R.id.questionText);
        multipleChoiceContainer = findViewById(R.id.multipleChoiceContainer);
        textInputLayout = findViewById(R.id.textInputLayout);
        submitButton = findViewById(R.id.submitButton);
        prepositionInput = findViewById(R.id.prepositionInput);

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
        
        // Initialize remaining prepositions
        remainingPrepositions.clear();
        for (int i = 0; i < PREPOSITIONS.length; i++) {
            remainingPrepositions.add(i);
        }
        Collections.shuffle(remainingPrepositions);

        // Start with multiple choice mode
        isMultipleChoiceMode = true;
        showNextPreposition();
    }

    private void showNextPreposition() {
        if (remainingPrepositions.isEmpty()) {
            onGameSuccess();
            return;
        }

        // Get next preposition
        currentPrepositionIndex = remainingPrepositions.remove(0);
        prepositionImage.setImageResource(PREPOSITION_IMAGES[currentPrepositionIndex]);

        // Set question text
        questionText.setText(PREPOSITION_PHRASES[currentPrepositionIndex]);

        // Toggle between multiple choice and text input
        isMultipleChoiceMode = !isMultipleChoiceMode;
        multipleChoiceContainer.setVisibility(isMultipleChoiceMode ? View.VISIBLE : View.GONE);
        textInputLayout.setVisibility(isMultipleChoiceMode ? View.GONE : View.VISIBLE);

        if (isMultipleChoiceMode) {
            setupMultipleChoice();
        } else {
            prepositionInput.setText("");
        }
    }

    private void setupMultipleChoice() {
        // Create list of all prepositions
        List<String> options = new ArrayList<>(Arrays.asList(PREPOSITIONS));
        // Remove the correct answer
        String correctAnswer = PREPOSITIONS[currentPrepositionIndex];
        options.remove(correctAnswer);
        // Shuffle remaining options
        Collections.shuffle(options);
        // Add correct answer at random position
        int correctPosition = random.nextInt(4);
        options.add(correctPosition, correctAnswer);

        // Set button texts
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setText(options.get(i).toLowerCase());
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
                    isCorrect = button.getText().toString().equals(PREPOSITIONS[currentPrepositionIndex]);
                    break;
                }
            }
        } else {
            // Check text input
            String input = prepositionInput.getText().toString().trim();
            isCorrect = input.equalsIgnoreCase(PREPOSITIONS[currentPrepositionIndex]);
        }

        if (isCorrect) {
            showNextPreposition();
        } else {
            incrementTries();
            int remainingTries = MAX_TRIES - currentTries;
            if (remainingTries <= 0) {
                showGameOverDialogWithMessage("The correct preposition was: " + PREPOSITIONS[currentPrepositionIndex]);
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