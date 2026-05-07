package com.example.lemo.games;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;

import com.example.lemo.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MemoryGameActivity extends BaseGameActivity {
    private static final int[] SPEED_DELAYS = {3000, 1500, 750}; // Slow, Medium, Fast in milliseconds
    private static final int MAX_TRIES = 3;
    private static final String TAG = "MemoryGameActivity";

    private RadioGroup sequenceLengthGroup;
    private RadioGroup speedGroup;
    private RadioGroup modeGroup;
    private MaterialButton startButton;
    private MaterialButton submitButton;
    private TextView sequenceDisplay;
    private TextView triesTextView;
    private LinearLayout answerSlotsContainer;
    private FrameLayout numberPadContainer;
    private View gameDisplayCard;
    private ImageView backButton;

    private List<Integer> currentSequence;
    private List<Integer> userInput;
    private int currentTries;
    private int currentDigitIndex;
    private boolean isReverseMode;
    private Handler handler;
    private Random random;
    private GridLayout numberPad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memory_game);

        // Initialize views
        initializeViews();
        setupClickListeners();
        setupNumberPad();

        // Initialize variables
        handler = new Handler(Looper.getMainLooper());
        random = new Random();
        currentTries = 0;
        updateTriesDisplay();
    }

    private void initializeViews() {
        sequenceLengthGroup = findViewById(R.id.sequenceLengthGroup);
        speedGroup = findViewById(R.id.speedGroup);
        modeGroup = findViewById(R.id.modeGroup);
        startButton = findViewById(R.id.startButton);
        submitButton = findViewById(R.id.submitButton);
        sequenceDisplay = findViewById(R.id.sequenceDisplay);
        triesTextView = findViewById(R.id.triesTextView);
        answerSlotsContainer = findViewById(R.id.answerSlotsContainer);
        numberPadContainer = findViewById(R.id.numberPadContainer);
        gameDisplayCard = findViewById(R.id.gameDisplayCard);
        backButton = findViewById(R.id.backButton);

        // Set sequence display card background
        if (gameDisplayCard instanceof CardView) {
            ((CardView) gameDisplayCard).setCardBackgroundColor(getColor(R.color.card_background));
        }
    }

    private void setupClickListeners() {
        startButton.setOnClickListener(v -> startGame());
        submitButton.setOnClickListener(v -> checkAnswer());
        backButton.setOnClickListener(v -> finish());
    }

    private void setupNumberPad() {
        numberPad = new GridLayout(this);
        numberPad.setColumnCount(3);
        numberPad.setRowCount(4);
        numberPad.setUseDefaultMargins(true);

        // Create number buttons (1-9)
        for (int i = 1; i <= 9; i++) {
            MaterialButton button = createNumberButton(String.valueOf(i));
            numberPad.addView(button);
        }

        // Add clear button
        MaterialButton clearButton = createNumberButton("C");
        clearButton.setBackgroundTintList(getColorStateList(R.color.button_secondary));
        clearButton.setTextColor(getColor(R.color.text_primary));
        numberPad.addView(clearButton);

        // Add 0 button
        MaterialButton zeroButton = createNumberButton("0");
        numberPad.addView(zeroButton);

        // Add backspace button
        MaterialButton backspaceButton = createNumberButton("⌫");
        backspaceButton.setBackgroundTintList(getColorStateList(R.color.button_secondary));
        backspaceButton.setTextColor(getColor(R.color.text_primary));
        numberPad.addView(backspaceButton);

        // Add number pad to container
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER;
        numberPad.setLayoutParams(params);
        numberPadContainer.addView(numberPad);
    }

    private MaterialButton createNumberButton(String text) {
        MaterialButton button = new MaterialButton(this);
        button.setText(text);
        button.setTextSize(24);
        button.setCornerRadius(24);
        button.setPadding(0, 24, 0, 24);
        button.setBackgroundTintList(getColorStateList(R.color.surface));
        button.setTextColor(getColor(R.color.text_primary));
        button.setStrokeColor(getColorStateList(R.color.outline));
        button.setStrokeWidth(1);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        params.setMargins(8, 8, 8, 8);
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        button.setLayoutParams(params);

        button.setOnClickListener(v -> onNumberButtonClick(text));
        return button;
    }

    private void onNumberButtonClick(String input) {
        if (currentSequence == null || !numberPad.getChildAt(0).isEnabled()) return;

        switch (input) {
            case "C":
                userInput.clear();
                updateAnswerSlots();
                break;
            case "⌫":
                if (!userInput.isEmpty()) {
                    userInput.remove(userInput.size() - 1);
                    updateAnswerSlots();
                }
                break;
            default:
                if (userInput.size() < currentSequence.size()) {
                    userInput.add(Integer.parseInt(input));
                    updateAnswerSlots();
                }
                break;
        }
    }

    private void startGame() {
        // Get settings
        int sequenceLength = getSelectedSequenceLength();
        int speedDelay = getSelectedSpeedDelay();
        isReverseMode = modeGroup.getCheckedRadioButtonId() == R.id.modeReverse;

        // Generate sequence
        currentSequence = generateSequence(sequenceLength);
        userInput = new ArrayList<>();
        currentDigitIndex = 0;
        currentTries = 0; // Start at 0 since we'll increment on first try
        updateTriesDisplay();

        // Hide settings and show game UI
        findViewById(R.id.settingsCard).setVisibility(View.GONE);
        startButton.setVisibility(View.GONE);
        gameDisplayCard.setVisibility(View.VISIBLE);
        numberPadContainer.setVisibility(View.VISIBLE);
        submitButton.setVisibility(View.VISIBLE);

        // Disable number pad initially
        setNumberPadEnabled(false);

        // Setup answer slots
        setupAnswerSlots(sequenceLength);

        // Start displaying sequence
        displaySequence(speedDelay);
    }

    private int getSelectedSequenceLength() {
        int checkedId = sequenceLengthGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.length4) return 4;
        if (checkedId == R.id.length6) return 6;
        return 8;
    }

    private int getSelectedSpeedDelay() {
        int checkedId = speedGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.speedSlow) return SPEED_DELAYS[0];
        if (checkedId == R.id.speedMedium) return SPEED_DELAYS[1];
        return SPEED_DELAYS[2];
    }

    private List<Integer> generateSequence(int length) {
        List<Integer> sequence = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            sequence.add(random.nextInt(9) + 1); // Random number between 1 and 9
        }
        return sequence;
    }

    private void setupAnswerSlots(int length) {
        answerSlotsContainer.removeAllViews();
        answerSlotsContainer.setPadding(8, 16, 8, 8); // Reduced padding

        for (int i = 0; i < length; i++) {
            CardView slot = new CardView(this);
            slot.setRadius(8); // Reduced corner radius
            slot.setCardElevation(2); // Reduced elevation
            slot.setCardBackgroundColor(getColor(R.color.surface));

            TextView digit = new TextView(this);
            digit.setTextSize(30); // Reduced text size
            digit.setTextColor(getColor(R.color.text_primary));
            digit.setGravity(Gravity.CENTER);
            digit.setPadding(20, 20, 20, 20); // Reduced padding

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(4, 0, 4, 0); // Reduced margins
            slot.addView(digit, params);
            answerSlotsContainer.addView(slot, params);
        }
    }

    private void displaySequence(int delay) {
        sequenceDisplay.setVisibility(View.VISIBLE);
        sequenceDisplay.setPadding(24, 48, 24, 24); // Add more padding at the top
        currentDigitIndex = 0;
        displayNextDigit(delay);
    }

    private void displayNextDigit(int delay) {
        if (currentDigitIndex >= currentSequence.size()) {
            sequenceDisplay.setVisibility(View.INVISIBLE);
            // Enable number pad after sequence is complete
            setNumberPadEnabled(true);
            return;
        }

        int digit = currentSequence.get(currentDigitIndex);
        sequenceDisplay.setText(String.valueOf(digit));

        // Animate the digit
        sequenceDisplay.setScaleX(0.5f);
        sequenceDisplay.setScaleY(0.5f);
        sequenceDisplay.setAlpha(0f);

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(200);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            sequenceDisplay.setScaleX(0.5f + value * 0.5f);
            sequenceDisplay.setScaleY(0.5f + value * 0.5f);
            sequenceDisplay.setAlpha(value);
        });
        animator.start();

        currentDigitIndex++;
        handler.postDelayed(() -> displayNextDigit(delay), delay);
    }

    private void updateAnswerSlots() {
        for (int i = 0; i < answerSlotsContainer.getChildCount(); i++) {
            CardView slot = (CardView) answerSlotsContainer.getChildAt(i);
            TextView digit = (TextView) slot.getChildAt(0);
            if (i < userInput.size()) {
                digit.setText(String.valueOf(userInput.get(i)));
            } else {
                digit.setText("");
            }
        }
    }

    @Override
    protected void checkAnswer() {
        if (userInput.size() != currentSequence.size()) {
            Toast.makeText(this, "Please enter all digits", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Integer> expectedSequence = new ArrayList<>(currentSequence);
        if (isReverseMode) {
            Collections.reverse(expectedSequence);
        }

        boolean isCorrect = userInput.equals(expectedSequence);
        Log.d(TAG, "Answer checked - isCorrect: " + isCorrect);

        if (isCorrect) {
            onGameSuccess();
        } else {
            incrementTries();
            int remainingTries = MAX_TRIES - currentTries;
            if (remainingTries <= 0) {
                // Show the correct sequence in the dialog using StringBuilder
                StringBuilder sequenceBuilder = new StringBuilder("The correct sequence was: ");
                List<Integer> sequenceToShow = isReverseMode ? expectedSequence : currentSequence;
                for (int i = 0; i < sequenceToShow.size(); i++) {
                    sequenceBuilder.append(sequenceToShow.get(i));
                    if (i < sequenceToShow.size() - 1) {
                        sequenceBuilder.append(" ");
                    }
                }
                showGameOverDialogWithMessage(sequenceBuilder.toString());
            } else {
                String triesText = remainingTries == 1 ? "try" : "tries";
                Toast.makeText(this, "Try again! " + remainingTries + " " + triesText + " remaining", 
                    Toast.LENGTH_SHORT).show();
                userInput.clear();
                updateAnswerSlots();
            }
        }
    }

    @Override
    protected void resetGame() {
        // Show settings and hide game UI
        findViewById(R.id.settingsCard).setVisibility(View.VISIBLE);
        startButton.setVisibility(View.VISIBLE);
        gameDisplayCard.setVisibility(View.GONE);
        numberPadContainer.setVisibility(View.GONE);
        submitButton.setVisibility(View.GONE);
        currentTries = 0;
        updateTriesDisplay();
        // Reset number pad state
        setNumberPadEnabled(false);
        
        // Clear any existing game state
        currentSequence = null;
        userInput = new ArrayList<>();
        currentDigitIndex = 0;
        sequenceDisplay.setText("");
        answerSlotsContainer.removeAllViews();
    }

    @Override
    protected void updateTriesDisplay() {
        triesTextView.setText(getString(R.string.tries_remaining, MAX_TRIES - currentTries));
    }

    protected void onGameSuccess() {
        // Add points and update level
        super.onGameSuccess(); // This will handle points and show dialog
        resetGame();
    }

    protected void incrementTries() {
        currentTries++;
        updateTriesDisplay();
    }

    @Override
    protected void initializeGame() {
        // Reset game state
        currentSequence = null;
        userInput = new ArrayList<>();
        currentDigitIndex = 0;
        currentTries = 0;
        updateTriesDisplay();
        
        // Show settings and hide game UI
        findViewById(R.id.settingsCard).setVisibility(View.VISIBLE);
        startButton.setVisibility(View.VISIBLE);
        gameDisplayCard.setVisibility(View.GONE);
        numberPadContainer.setVisibility(View.GONE);
        submitButton.setVisibility(View.GONE);
        setNumberPadEnabled(false);
    }

    private void setNumberPadEnabled(boolean enabled) {
        for (int i = 0; i < numberPad.getChildCount(); i++) {
            View child = numberPad.getChildAt(i);
            if (child instanceof MaterialButton) {
                child.setEnabled(enabled);
                child.setAlpha(enabled ? 1.0f : 0.5f);
            }
        }
    }

    // Renamed to be more specific about its purpose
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
        super.showGameOverDialog(true); // Always true for success case
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
} 