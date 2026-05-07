package com.example.lemo.games;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.lemo.R;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SimilarImagesGameActivity extends BaseGameActivity {
    private static final String TAG = "SimilarImagesGameActivity";
    private static final int[] IMAGE_PAIRS = {
        R.drawable.f_fruit_1, R.drawable.f_fruit_2,
        R.drawable.f_animal_1, R.drawable.f_animal_2,
        R.drawable.f_toy_1, R.drawable.f_toy_2
    };

    private ImageView backButton;
    private TextView instructionText;
    private MaterialCardView[] imageCards;
    private ImageView[] images;
    private List<Integer> remainingImages;
    private int firstSelectedIndex = -1;
    private Random random;
    private int matchedPairs = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_similar_images_game);

        try {
            // Initialize views
            initializeViews();
            setupClickListeners();

            // Initialize variables
            random = new Random();
            remainingImages = new ArrayList<>();
            currentTries = 0;
            matchedPairs = 0;
            updateTriesDisplay();

            // Start the game
            initializeGame();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing game", e);
            showErrorDialog("Failed to initialize game. Please try again.");
        }
    }

    private void initializeViews() {
        backButton = findViewById(R.id.backButton);
        instructionText = findViewById(R.id.instructionText);

        imageCards = new MaterialCardView[] {
            findViewById(R.id.imageCard1),
            findViewById(R.id.imageCard2),
            findViewById(R.id.imageCard3),
            findViewById(R.id.imageCard4),
            findViewById(R.id.imageCard5),
            findViewById(R.id.imageCard6)
        };

        images = new ImageView[] {
            findViewById(R.id.image1),
            findViewById(R.id.image2),
            findViewById(R.id.image3),
            findViewById(R.id.image4),
            findViewById(R.id.image5),
            findViewById(R.id.image6)
        };
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());

        for (int i = 0; i < imageCards.length; i++) {
            final int index = i;
            imageCards[i].setOnClickListener(v -> onImageClick(index));
        }
    }

    private void onImageClick(int index) {
        try {
            // Ignore clicks on invisible cards
            if (imageCards[index].getVisibility() == View.INVISIBLE) {
                return;
            }

            if (firstSelectedIndex == -1) {
                // First selection
                firstSelectedIndex = index;
                imageCards[index].setStrokeColor(getColorStateList(R.color.radio_button_checked));
                imageCards[index].setStrokeWidth(4);
            } else if (firstSelectedIndex != index) {
                // Second selection
                int firstImage = remainingImages.get(firstSelectedIndex);
                int secondImage = remainingImages.get(index);
                
                // Check if images are from the same pair
                boolean isCorrect = false;
                if (firstImage % 2 == 0) {
                    isCorrect = secondImage == firstImage + 1;
                } else {
                    isCorrect = secondImage == firstImage - 1;
                }

                if (isCorrect) {
                    // Correct match
                    imageCards[firstSelectedIndex].setVisibility(View.INVISIBLE);
                    imageCards[index].setVisibility(View.INVISIBLE);
                    matchedPairs++;
                    
                    // Check if all pairs are matched
                    if (matchedPairs == 3) {
                        onGameSuccess();
                    }
                } else {
                    // Wrong match
                    incrementTries();
                    int remainingTries = MAX_TRIES - currentTries;
                    if (remainingTries <= 0) {
                        showGameOverDialogWithMessage("Game Over! Try again to improve your matching skills!");
                    } else {
                        String triesText = remainingTries == 1 ? "try" : "tries";
                        Toast.makeText(this, "Wrong match! " + remainingTries + " " + triesText + " remaining", 
                            Toast.LENGTH_SHORT).show();
                    }
                }
                
                // Reset selection
                imageCards[firstSelectedIndex].setStrokeColor(getColorStateList(R.color.outline));
                imageCards[firstSelectedIndex].setStrokeWidth(1);
                firstSelectedIndex = -1;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error handling image click", e);
            showErrorDialog("An error occurred. Please try again.");
        }
    }

    @Override
    protected void initializeGame() {
        try {
            // Reset game state
            currentTries = 0;
            matchedPairs = 0;
            updateTriesDisplay();
            firstSelectedIndex = -1;
            
            // Initialize remaining images
            remainingImages.clear();
            for (int i = 0; i < IMAGE_PAIRS.length; i++) {
                remainingImages.add(i);
            }
            Collections.shuffle(remainingImages, random);

            // Show all images
            for (int i = 0; i < imageCards.length; i++) {
                imageCards[i].setVisibility(View.VISIBLE);
                imageCards[i].setStrokeColor(getColorStateList(R.color.outline));
                imageCards[i].setStrokeWidth(1);
                try {
                    images[i].setImageResource(IMAGE_PAIRS[remainingImages.get(i)]);
                } catch (Exception e) {
                    Log.e(TAG, "Error setting image resource", e);
                    showErrorDialog("Failed to load images. Please try again.");
                    return;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing game", e);
            showErrorDialog("Failed to initialize game. Please try again.");
        }
    }

    @Override
    protected void checkAnswer() {
        // Not used in this game as answers are checked immediately on image click
    }

    @Override
    protected void resetGame() {
        initializeGame();
    }

    private void showGameOverDialogWithMessage(String message) {
        new AlertDialog.Builder(this, R.style.AlertDialogTheme)
            .setTitle("Game Over")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Return to Games", (dialog, which) -> finish())
            .setNegativeButton("Try Again", (dialog, which) -> recreate())
            .show();
    }

    private void showErrorDialog(String message) {
        new AlertDialog.Builder(this, R.style.AlertDialogTheme)
            .setTitle("Error")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("OK", (dialog, which) -> finish())
            .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
} 