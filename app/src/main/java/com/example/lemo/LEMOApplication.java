package com.example.lemo;

import android.app.Application;
import android.util.Log;

import com.google.firebase.FirebaseApp;

public class LEMOApplication extends Application {
    private static final String TAG = "LEMOApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: Initializing application");
        
        try {
            // Initialize Firebase
            FirebaseApp.initializeApp(this);
            Log.d(TAG, "onCreate: Firebase initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing Firebase", e);
        }
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        Log.d(TAG, "onTerminate: Application terminating");
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        Log.d(TAG, "onLowMemory: Low memory warning");
    }
} 