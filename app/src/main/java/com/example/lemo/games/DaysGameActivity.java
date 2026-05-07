package com.example.lemo.games;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.lemo.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class DaysGameActivity extends BaseGameActivity {
    private static final String[] LABELS = {
        "First day of the week",
        "Second day of the week",
        "Third day of the week",
        "Fourth day of the week",
        "Fifth day of the week",
        "Sixth day of the week",
        "Seventh day of the week"
    };
    private static final int MAX_LIVES = 3;
    private static final int ARROW_SIZE = 96;
    private static final int ARROW_MARGIN = 48;
    private static final String GAME_OVER_MESSAGE = "Game Over! Try again to learn the days of the week!";
    private static final int DAYS_COUNT = 7;

    private ImageView backButton;
    private ImageView arrowIndicator;
    private TextView[] labels;
    private ImageView[] dayImages;
    private ImageView[] dayButtons;
    private List<Integer> filledLines;
    private int currentTargetLine;
    private Random random;
    private FrameLayout[] frames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_days_game);

        // Initialize views
        initializeViews();
        setupClickListeners();

        // Initialize game state
        random = new Random();
        filledLines = new ArrayList<>(DAYS_COUNT);
        currentTries = 0;
        updateTriesDisplay();

        // Start the game immediately
        initializeGame();
    }

    private void initializeViews() {
        backButton = findViewById(R.id.backButton);
        arrowIndicator = findViewById(R.id.arrowIndicator);
        triesTextView = findViewById(R.id.triesTextView);

        // Initialize arrays
        labels = new TextView[DAYS_COUNT];
        dayImages = new ImageView[DAYS_COUNT];
        dayButtons = new ImageView[DAYS_COUNT];
        frames = new FrameLayout[DAYS_COUNT];

        // Initialize views in a single loop
        labels[0] = findViewById(R.id.label1);
        labels[1] = findViewById(R.id.label2);
        labels[2] = findViewById(R.id.label3);
        labels[3] = findViewById(R.id.label4);
        labels[4] = findViewById(R.id.label5);
        labels[5] = findViewById(R.id.label6);
        labels[6] = findViewById(R.id.label7);

        dayImages[0] = findViewById(R.id.image1);
        dayImages[1] = findViewById(R.id.image2);
        dayImages[2] = findViewById(R.id.image3);
        dayImages[3] = findViewById(R.id.image4);
        dayImages[4] = findViewById(R.id.image5);
        dayImages[5] = findViewById(R.id.image6);
        dayImages[6] = findViewById(R.id.image7);

        frames[0] = findViewById(R.id.frame1);
        frames[1] = findViewById(R.id.frame2);
        frames[2] = findViewById(R.id.frame3);
        frames[3] = findViewById(R.id.frame4);
        frames[4] = findViewById(R.id.frame5);
        frames[5] = findViewById(R.id.frame6);
        frames[6] = findViewById(R.id.frame7);

        // Set initial label text
        for (int i = 0; i < DAYS_COUNT; i++) {
            labels[i].setText(LABELS[i]);
        }

        // Initialize day buttons
        dayButtons[0] = findViewById(R.id.btnMonday);
        dayButtons[1] = findViewById(R.id.btnTuesday);
        dayButtons[2] = findViewById(R.id.btnWednesday);
        dayButtons[3] = findViewById(R.id.btnThursday);
        dayButtons[4] = findViewById(R.id.btnFriday);
        dayButtons[5] = findViewById(R.id.btnSaturday);
        dayButtons[6] = findViewById(R.id.btnSunday);

        // Rotate arrow to point horizontally (270 degrees)
        arrowIndicator.setRotation(270);
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());

        // Set up day button click listeners
        for (int i = 0; i < dayButtons.length; i++) {
            final int dayIndex = i;
            dayButtons[i].setOnClickListener(v -> onDayButtonClick(dayIndex));
        }
    }

    private void onDayButtonClick(int dayIndex) {
        if (currentTargetLine == -1) return;

        boolean isCorrect = dayIndex == currentTargetLine;

        if (isCorrect) {
            // Move the image from bottom to top
            moveImageToTop(dayIndex);
            filledLines.add(currentTargetLine);

            // Check if all lines are filled
            if (filledLines.size() == DAYS_COUNT) {
                onGameSuccess();
            } else {
                // Move arrow to next unfilled line
                moveArrowToNextLine();
            }
        } else {
            incrementTries();
            int remainingTries = MAX_LIVES - currentTries;
            if (remainingTries <= 0) {
                showGameOverDialogWithMessage(GAME_OVER_MESSAGE);
            } else {
                String triesText = remainingTries == 1 ? "try" : "tries";
                Toast.makeText(this, "Wrong! You have " + remainingTries + " " + triesText + " left.", 
                    Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void moveImageToTop(int dayIndex) {
        // Hide the button at the bottom
        dayButtons[dayIndex].setVisibility(View.GONE);
        
        // Show and set the image at the top
        ImageView targetImage = dayImages[currentTargetLine];
        int resourceId = getDayImageResourceId(dayIndex);
        targetImage.setImageResource(resourceId);
        targetImage.setVisibility(View.VISIBLE);
    }

    private int getDayImageResourceId(int dayIndex) {
        switch (dayIndex) {
            case 0: return R.drawable.d_monday;
            case 1: return R.drawable.d_tuesday;
            case 2: return R.drawable.d_wednesday;
            case 3: return R.drawable.d_thursday;
            case 4: return R.drawable.d_friday;
            case 5: return R.drawable.d_saturday;
            case 6: return R.drawable.d_sunday;
            default: return 0;
        }
    }

    private void moveArrowToNextLine() {
        List<Integer> unfilledLines = new ArrayList<>();
        for (int i = 0; i < DAYS_COUNT; i++) {
            if (!filledLines.contains(i)) {
                unfilledLines.add(i);
            }
        }

        if (!unfilledLines.isEmpty()) {
            int randomIndex = random.nextInt(unfilledLines.size());
            currentTargetLine = unfilledLines.get(randomIndex);
            updateArrowPosition();
        } else {
            currentTargetLine = -1;
        }
    }

    private void updateArrowPosition() {
        if (currentTargetLine == -1) return;

        FrameLayout targetFrame = frames[currentTargetLine];
        if (targetFrame != null) {
            // Remove arrow from its current parent
            ViewGroup arrowParent = (ViewGroup) arrowIndicator.getParent();
            if (arrowParent != null) {
                arrowParent.removeView(arrowIndicator);
            }
            
            // Add arrow to the target frame
            FrameLayout.LayoutParams arrowParams = new FrameLayout.LayoutParams(
                ARROW_SIZE,
                ARROW_SIZE
            );
            arrowParams.gravity = android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START;
            arrowParams.setMarginStart(ARROW_MARGIN);
            targetFrame.addView(arrowIndicator, arrowParams);
            
            // Make sure the arrow is visible
            arrowIndicator.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void initializeGame() {
        // Reset game state
        filledLines.clear();
        currentTries = 0;
        updateTriesDisplay();

        // Reset all labels and images
        for (int i = 0; i < DAYS_COUNT; i++) {
            labels[i].setText(LABELS[i]);
            dayImages[i].setVisibility(View.GONE);
            dayButtons[i].setVisibility(View.VISIBLE);
        }

        // Randomize the order of day buttons
        randomizeDayButtons();

        // Start with a random line
        currentTargetLine = random.nextInt(DAYS_COUNT);
        updateArrowPosition();
    }

    private void randomizeDayButtons() {
        // Create a list of indices
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < DAYS_COUNT; i++) {
            indices.add(i);
        }
        
        // Shuffle the indices
        Collections.shuffle(indices, random);
        
        // Get the parent containers
        ViewGroup firstRow = (ViewGroup) dayButtons[0].getParent();
        ViewGroup secondRow = (ViewGroup) dayButtons[3].getParent();
        
        // Remove all buttons from their parents
        for (ImageView button : dayButtons) {
            ((ViewGroup) button.getParent()).removeView(button);
        }
        
        // Add buttons back in random order
        for (int i = 0; i < DAYS_COUNT; i++) {
            int index = indices.get(i);
            if (i < 3) {
                firstRow.addView(dayButtons[index]);
            } else {
                secondRow.addView(dayButtons[index]);
            }
        }
    }

    @Override
    protected void checkAnswer() {
        // Not used in this game as answers are checked immediately on button click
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