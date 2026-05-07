package com.example.lemo;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {
    private static final String TAG = "ProfileFragment";
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private ImageView profileAvatar;
    private TextView profileName;
    private MaterialButton signOutButton;
    private ImageView settingsButton;
    private ProgressBar levelProgressBar;
    private TextView levelText;
    private TextView pointsToNextLevelText;

    // Local state for editing
    private String currentAvatarName = "avatar_1";
    private String originalAvatarName = "avatar_1";
    private String currentName = "";
    private String originalName = "";
    private int currentPoints = 0;
    private int currentLevel = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: ProfileFragment created");
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Initialize views
        profileAvatar = view.findViewById(R.id.profileAvatar);
        profileName = view.findViewById(R.id.profileName);
        signOutButton = view.findViewById(R.id.signOutButton);
        settingsButton = view.findViewById(R.id.settingsButton);
        levelProgressBar = view.findViewById(R.id.levelProgressBar);
        levelText = view.findViewById(R.id.levelText);
        pointsToNextLevelText = view.findViewById(R.id.pointsToNextLevelText);

        // Load user data
        loadUserData();

        // Set up click listeners
        settingsButton.setOnClickListener(v -> showSettingsDialog());
        signOutButton.setOnClickListener(v -> signOut());

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated: ProfileFragment created");
        // Remove the toast message
        // Toast.makeText(getContext(), "ProfileFragment created", Toast.LENGTH_SHORT).show();

        // Load user data
        loadUserData();

        // Set up click listeners
        settingsButton.setOnClickListener(v -> showSettingsDialog());
        signOutButton.setOnClickListener(v -> signOut());
    }

    private void loadUserData() {
        Log.d(TAG, "loadUserData: called");
        FirebaseUser currentUser = mAuth.getCurrentUser();
        Log.d(TAG, "Current user: " + (currentUser != null ? currentUser.getUid() : "null"));
        if (currentUser != null && isAdded()) {
            try {
                String userPath = "users/" + currentUser.getUid();
                Log.d(TAG, "Attaching listener to path: " + userPath);
                mDatabase.child("users").child(currentUser.getUid())
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (!isAdded()) return;
                            
                            Log.d(TAG, "onDataChange: snapshot=" + snapshot);
                            if (snapshot.exists()) {
                                String name = snapshot.child("name").getValue(String.class);
                                String avatarName = snapshot.child("avatar").getValue(String.class);
                                Integer points = snapshot.child("points").getValue(Integer.class);
                                Integer level = snapshot.child("level").getValue(Integer.class);

                                Log.d(TAG, "ProfileFragment: Loaded from DB: name=" + name + ", avatar=" + avatarName);

                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() -> {
                                        if (!isAdded()) return;
                                        
                                        int avatarResId = getAvatarResourceId(avatarName);

                                        profileName.setText((name != null && !name.isEmpty()) ? name : "No Name");
                                        profileAvatar.setImageResource(avatarResId);

                                        // Update points and level
                                        currentPoints = points != null ? points : 0;
                                        currentLevel = level != null ? level : 0;
                                        updateProgressBar();

                                        originalName = (name != null) ? name : "";
                                        originalAvatarName = (avatarName != null) ? avatarName : "avatar_1";
                                        currentName = originalName;
                                        currentAvatarName = originalAvatarName;
                                    });
                                }
                            } else {
                                Log.d(TAG, "ProfileFragment: No user data found in DB for this user.");
                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() -> {
                                        if (!isAdded()) return;
                                        profileName.setText("No Name");
                                        profileAvatar.setImageResource(R.drawable.avatar_1);
                                        currentPoints = 0;
                                        currentLevel = 0;
                                        updateProgressBar();
                                    });
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Log.e(TAG, "Error loading user data", error.toException());
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Error loading profile data", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
            } catch (Exception e) {
                Log.e(TAG, "Exception attaching listener", e);
            }
        }
    }

    private void updateProgressBar() {
        if (!isAdded()) return;
        
        int progress = currentPoints % 10;
        levelProgressBar.setProgress(progress);
        levelText.setText(getString(R.string.level_format, currentLevel));
        
        int pointsToNextLevel = 10 - progress;
        if (pointsToNextLevel == 10) {
            pointsToNextLevelText.setText(R.string.points_to_level_up_full);
        } else {
            pointsToNextLevelText.setText(getString(R.string.points_to_level_up, pointsToNextLevel));
        }
    }

    // Method to be called when a game is completed
    public void addPoints(int points) {
        if (!isAdded()) return;

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            final int newPoints = currentPoints + points;
            final int newLevel = currentLevel + (newPoints / 10);
            final int remainingPoints = newPoints % 10;

            Map<String, Object> updates = new HashMap<>();
            updates.put("points", remainingPoints);
            updates.put("level", newLevel);

            mDatabase.child("users").child(currentUser.getUid())
                .updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            currentPoints = remainingPoints;
                            currentLevel = newLevel;
                            updateProgressBar();
                        });
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating points", e);
                    if (getContext() != null) {
                        Toast.makeText(getContext(), R.string.failed_to_update_points, Toast.LENGTH_SHORT).show();
                    }
                });
        }
    }

    private void showSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_profile_settings, null);
        builder.setView(dialogView);

        // Initialize dialog views
        ImageView selectedAvatar = dialogView.findViewById(R.id.selectedAvatar);
        TextInputEditText nameInput = dialogView.findViewById(R.id.nameInput);
        MaterialButton saveChangesButton = dialogView.findViewById(R.id.saveChangesButton);
        ImageView closeButton = dialogView.findViewById(R.id.closeButton);

        AlertDialog dialog = builder.create();

        // Set up close button
        closeButton.setOnClickListener(v -> dialog.dismiss());

        // Set current values
        int avatarResId = getAvatarResourceId(currentAvatarName);
        selectedAvatar.setImageResource(avatarResId);
        nameInput.setText(currentName);

        // Set up avatar selection
        int[] avatarIds = {
            R.id.avatar1, R.id.avatar2, R.id.avatar3, R.id.avatar4,
            R.id.avatar5, R.id.avatar6, R.id.avatar7, R.id.avatar8
        };
        int[] avatarDrawables = {
            R.drawable.avatar_1, R.drawable.avatar_2, R.drawable.avatar_3, R.drawable.avatar_4,
            R.drawable.avatar_5, R.drawable.avatar_6, R.drawable.avatar_7, R.drawable.avatar_8
        };
        String[] avatarNames = {
            "avatar_1", "avatar_2", "avatar_3", "avatar_4",
            "avatar_5", "avatar_6", "avatar_7", "avatar_8"
        };

        for (int i = 0; i < avatarIds.length; i++) {
            ImageView avatarView = dialogView.findViewById(avatarIds[i]);
            int avatarDrawable = avatarDrawables[i];
            String avatarName = avatarNames[i];
            avatarView.setOnClickListener(v -> {
                currentAvatarName = avatarName;
                selectedAvatar.setImageResource(avatarDrawable);
            });
        }

        // Set up save button
        saveChangesButton.setOnClickListener(v -> {
            String newName = nameInput.getText() != null ? nameInput.getText().toString().trim() : "";
            if (!newName.isEmpty()) {
                currentName = newName;
                saveProfileChanges(dialog);
            }
        });

        dialog.show();
    }

    private int getAvatarResourceId(@Nullable String avatarName) {
        if (avatarName == null) {
            return R.drawable.avatar_1;
        }
        
        switch (avatarName) {
            case "avatar_2": return R.drawable.avatar_2;
            case "avatar_3": return R.drawable.avatar_3;
            case "avatar_4": return R.drawable.avatar_4;
            case "avatar_5": return R.drawable.avatar_5;
            case "avatar_6": return R.drawable.avatar_6;
            case "avatar_7": return R.drawable.avatar_7;
            case "avatar_8": return R.drawable.avatar_8;
            default: return R.drawable.avatar_1;
        }
    }

    private void saveProfileChanges(AlertDialog dialog) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            Map<String, Object> updates = new HashMap<>();
            updates.put("name", currentName);
            updates.put("avatar", currentAvatarName);

            mDatabase.child("users").child(currentUser.getUid())
                .updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    originalName = currentName;
                    originalAvatarName = currentAvatarName;
                    profileName.setText(currentName);
                    profileAvatar.setImageResource(getAvatarResourceId(currentAvatarName));
                    Toast.makeText(getContext(), R.string.profile_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating profile", e);
                    Toast.makeText(getContext(), R.string.failed_to_update_profile, Toast.LENGTH_SHORT).show();
                });
        }
    }

    private void signOut() {
        new AlertDialog.Builder(requireContext())
            .setTitle(R.string.sign_out)
            .setMessage(R.string.sign_out_confirmation)
            .setPositiveButton(R.string.yes, (dialog, which) -> {
                mAuth.signOut();
                startActivity(new Intent(getActivity(), WelcomeActivity.class));
                requireActivity().finish();
            })
            .setNegativeButton(R.string.no, null)
            .show();
    }
} 