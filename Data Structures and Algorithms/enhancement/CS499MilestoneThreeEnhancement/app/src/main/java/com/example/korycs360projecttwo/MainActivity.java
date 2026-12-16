package com.example.korycs360projecttwo;

import android.os.Bundle;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
	// Load the single activity layout hosting navigation flow
        setContentView(R.layout.activity_main);

        // Hide the phone's navigation bar under normal use
        WindowInsetsController controller =
                getWindow().getDecorView().getWindowInsetsController();

        // Allow the navigation bar to reappear when a user swipes up
        if (controller != null) {
	    // Hiding navigation bar gives screens more usable space while still
	    // giving users the option to use it
            controller.hide(WindowInsets.Type.navigationBars());
            controller.setSystemBarsBehavior(
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            );
        }
    }
}

