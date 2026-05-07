package com.example.lemo;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.lemo.games.ClockGameActivity;
import com.example.lemo.games.MemoryGameActivity;
import com.example.lemo.games.DaysGameActivity;
import com.example.lemo.games.SeasonsGameActivity;
import com.example.lemo.games.PrepositionsGameActivity;
import com.example.lemo.games.SimilarImagesGameActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private static final String TAG = "HomeFragment";
    private TextView welcomeText;
    private TextView pointsText;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        welcomeText = view.findViewById(R.id.welcomeText);
        pointsText = view.findViewById(R.id.pointsText);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Load user data
        loadUserData();

        // Setup games grid
        GridLayout gamesGrid = view.findViewById(R.id.gamesGrid);
        addGameCard(gamesGrid, R.drawable.ic_clock_game, "Clock Game", "Learn to tell time!", ClockGameActivity.class);
        addGameCard(gamesGrid, R.drawable.ic_memory_game, "Memory Game", "Test your memory with numbers!", MemoryGameActivity.class);
        addGameCard(gamesGrid, R.drawable.ic_days_game, "Days Game", "Learn the days of the week!", DaysGameActivity.class);
        addGameCard(gamesGrid, R.drawable.ic_seasons_game, "Seasons Game", "Learn about the four seasons!", SeasonsGameActivity.class);
        addGameCard(gamesGrid, R.drawable.ic_prepositions_game, "Prepositions Game", "Learn about positions and directions!", PrepositionsGameActivity.class);
        addGameCard(gamesGrid, R.drawable.ic_similar_images_game, "Similar Images Game", "Find and match similar images!", SimilarImagesGameActivity.class);
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userPath = "users/" + currentUser.getUid();
            mDatabase.child(userPath).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!isAdded()) return;

                    if (snapshot.exists()) {
                        String name = snapshot.child("name").getValue(String.class);
                        Integer totalPoints = snapshot.child("points").getValue(Integer.class);
                        String lastUpdated = snapshot.child("lastUpdated").getValue(String.class);
                        Integer dailyPoints = snapshot.child("dailyPoints").getValue(Integer.class);

                        // Update welcome message
                        welcomeText.setText("Welcome " + (name != null ? name : "User") + "!");

                        // Check if points were earned today
                        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                        if (lastUpdated != null && lastUpdated.equals(today)) {
                            // Points were earned today
                            int pointsEarned = dailyPoints != null ? dailyPoints : 0;
                            if (pointsEarned < 10) {
                                pointsText.setText("You earned " + pointsEarned + (pointsEarned == 1 ? " point" : " points") + " today.\nKeep going!");
                            } else {
                                pointsText.setText("You earned " + pointsEarned + (pointsEarned == 1 ? " point" : " points") + " today.\nGreat job!");
                            }
                        } else {
                            // No points earned today or it's a new day
                            if (dailyPoints != null && dailyPoints > 0) {
                                // Reset daily points for the new day
                                mDatabase.child(userPath).child("dailyPoints").setValue(0);
                            }
                            pointsText.setText("You haven't earned any points today.\nStart playing!");
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // Handle error
                }
            });
        }
    }

    private void addGameCard(GridLayout grid, int iconResId, String title, String description, Class<?> gameActivity) {
        // Create card container
        MaterialCardView card = new MaterialCardView(requireContext());
        GridLayout.LayoutParams cardParams = new GridLayout.LayoutParams();
        
        // Calculate card width to be 45% of screen width (leaving 10% for margins)
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int padding = getResources().getDimensionPixelSize(R.dimen.game_card_margin) * 2;
        int availableWidth = screenWidth - padding;
        int cardWidth = (int) (availableWidth * 0.45);
        int cardHeight = (int) (cardWidth * 1.25); // Maintain aspect ratio
        
        cardParams.width = cardWidth;
        cardParams.height = cardHeight;
        cardParams.setMargins(
            getResources().getDimensionPixelSize(R.dimen.game_card_margin),
            getResources().getDimensionPixelSize(R.dimen.game_card_margin),
            getResources().getDimensionPixelSize(R.dimen.game_card_margin),
            getResources().getDimensionPixelSize(R.dimen.game_card_margin)
        );
        
        // Set column specification to ensure proper distribution
        cardParams.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, GridLayout.FILL);
        
        card.setLayoutParams(cardParams);
        card.setCardElevation(getResources().getDimensionPixelSize(R.dimen.game_card_elevation));
        card.setRadius(getResources().getDimensionPixelSize(R.dimen.game_card_corner_radius));
        card.setCardBackgroundColor(getResources().getColor(R.color.card_background, null));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), gameActivity);
            startActivity(intent);
        });

        // Create card content layout
        View cardContent = getLayoutInflater().inflate(R.layout.item_game_card, card, false);
        
        // Set game icon
        ImageView gameIcon = cardContent.findViewById(R.id.gameIcon);
        gameIcon.setImageResource(iconResId);
        
        // Set game title
        TextView gameTitle = cardContent.findViewById(R.id.gameTitle);
        gameTitle.setText(title);
        
        // Set game description
        TextView gameDescription = cardContent.findViewById(R.id.gameDescription);
        gameDescription.setText(description);

        card.addView(cardContent);
        grid.addView(card);
    }
} 