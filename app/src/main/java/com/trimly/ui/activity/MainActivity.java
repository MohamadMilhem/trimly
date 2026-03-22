package com.trimly.ui.activity;

import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.trimly.R;

// TODO T1.10: Uncomment when fragments exist
// import com.trimly.ui.fragment.HomeFragment;
// import com.trimly.ui.fragment.SearchFragment;
// import com.trimly.ui.fragment.BookingsFragment;
// import com.trimly.ui.fragment.ProfileFragment;

public class MainActivity extends AppCompatActivity {
    
    private BottomNavigationView bottomNavigationView;
    
    // Fragment instances (reuse to preserve state)
    private Fragment homeFragment;
    private Fragment searchFragment;
    private Fragment bookingsFragment;
    private Fragment profileFragment;
    
    private Fragment activeFragment;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        
        // Initialize fragments only if savedInstanceState is null (prevents duplicates on rotation)
        if (savedInstanceState == null) {
            // TODO T1.10: Uncomment when fragments exist
            // homeFragment = new HomeFragment();
            // searchFragment = new SearchFragment();
            // bookingsFragment = new BookingsFragment();
            // profileFragment = new ProfileFragment();
            
            // Add all fragments initially (hidden except Home)
            // FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            // transaction.add(R.id.fragment_container, homeFragment, "HOME");
            // transaction.add(R.id.fragment_container, searchFragment, "SEARCH").hide(searchFragment);
            // transaction.add(R.id.fragment_container, bookingsFragment, "BOOKINGS").hide(bookingsFragment);
            // transaction.add(R.id.fragment_container, profileFragment, "PROFILE").hide(profileFragment);
            // transaction.commit();
            
            // activeFragment = homeFragment;
        } else {
            // Restore fragments from FragmentManager after rotation
            // homeFragment = getSupportFragmentManager().findFragmentByTag("HOME");
            // searchFragment = getSupportFragmentManager().findFragmentByTag("SEARCH");
            // bookingsFragment = getSupportFragmentManager().findFragmentByTag("BOOKINGS");
            // profileFragment = getSupportFragmentManager().findFragmentByTag("PROFILE");
            
            // Determine which fragment is currently visible
            // if (homeFragment != null && homeFragment.isVisible()) activeFragment = homeFragment;
            // else if (searchFragment != null && searchFragment.isVisible()) activeFragment = searchFragment;
            // else if (bookingsFragment != null && bookingsFragment.isVisible()) activeFragment = bookingsFragment;
            // else if (profileFragment != null && profileFragment.isVisible()) activeFragment = profileFragment;
        }
        
        // Set up bottom navigation listener (NOT deprecated setOnNavigationItemSelectedListener)
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            // TODO T1.10: Uncomment when fragments exist
            // if (itemId == R.id.nav_home) {
            //     switchFragment(homeFragment);
            //     return true;
            // } else if (itemId == R.id.nav_search) {
            //     switchFragment(searchFragment);
            //     return true;
            // } else if (itemId == R.id.nav_bookings) {
            //     switchFragment(bookingsFragment);
            //     return true;
            // } else if (itemId == R.id.nav_profile) {
            //     switchFragment(profileFragment);
            //     return true;
            // }
            
            return false;
        });
        
        // Back press handling: return to Home before exiting
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // TODO T1.10: Uncomment when fragments exist
                // if (activeFragment != homeFragment) {
                //     bottomNavigationView.setSelectedItemId(R.id.nav_home);
                // } else {
                //     // Already on Home, exit app
                //     setEnabled(false);
                //     getOnBackPressedDispatcher().onBackPressed();
                // }
            }
        });
    }
    
    /**
     * Switch between fragments using show/hide pattern (preserves state)
     */
    private void switchFragment(Fragment targetFragment) {
        if (targetFragment == activeFragment) return;
        
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.hide(activeFragment);
        transaction.show(targetFragment);
        transaction.commit();
        
        activeFragment = targetFragment;
    }
}