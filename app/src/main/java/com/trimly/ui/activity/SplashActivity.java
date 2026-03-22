package com.trimly.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.trimly.util.SessionManager;

/**
 * SplashActivity - Auto-login routing based on session state.
 * 
 * <p>Checks SessionManager.isLoggedIn() to determine initial navigation:
 * - Logged in: Navigate to MainActivity with tabs
 * - Not logged in: Navigate to AuthActivity with Login/Register fragments</p>
 * 
 * <p>Declared as LAUNCHER activity in AndroidManifest. Always finishes after starting next activity.</p>
 */
public class SplashActivity extends AppCompatActivity {
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        SessionManager sessionManager = SessionManager.getInstance(this);
        
        Intent intent;
        if (sessionManager.isLoggedIn()) {
            // User is logged in - navigate to main app with tabs
            intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        } else {
            // User is not logged in - navigate to auth activity
            intent = new Intent(this, AuthActivity.class);
        }
        
        startActivity(intent);
        finish(); // Prevent back press returning to splash
    }
}
