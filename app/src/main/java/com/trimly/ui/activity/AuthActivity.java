package com.trimly.ui.activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.trimly.R;
import com.trimly.ui.fragment.LoginFragment;
import com.trimly.ui.fragment.RegisterFragment;

/**
 * AuthActivity - Container for Login and Register fragments.
 * 
 * <p>Hosts a single FrameLayout container for fragment replacement.
 * Loads LoginFragment by default on first launch.
 * Provides public methods to switch between Login and Register fragments.</p>
 */
public class AuthActivity extends AppCompatActivity {
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);
        
        // Load LoginFragment by default if this is first launch
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new LoginFragment())
                .commit();
        }
    }
    
    /**
     * Switch to RegisterFragment with back stack navigation.
     * Called from LoginFragment when user clicks "Create account".
     */
    public void showRegisterFragment() {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.fragment_container, new RegisterFragment())
            .addToBackStack(null)
            .commit();
    }
    
    /**
     * Switch back to LoginFragment (no back stack, replaces current).
     * Called from RegisterFragment when user clicks "Already have account?".
     */
    public void showLoginFragment() {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.fragment_container, new LoginFragment())
            .commit();
    }
}
