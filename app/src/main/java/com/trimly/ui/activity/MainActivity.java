package com.trimly.ui.activity;

import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.trimly.R;
import com.trimly.util.SessionManager;

import com.trimly.ui.fragment.HomeFragment;
import com.trimly.ui.fragment.SearchFragment;
import com.trimly.ui.fragment.BookingsFragment;
import com.trimly.ui.fragment.ProfileFragment;

public class MainActivity extends AppCompatActivity {
    
    private BottomNavigationView bottomNavigationView;
    
    // Fragment instances (reuse to preserve state)
    private Fragment homeFragment;
    private Fragment searchFragment;
    private Fragment bookingsFragment;
    private Fragment profileFragment;
    
    private Fragment activeFragment;
    private Fragment rootFragment;
    private int rootNavItemId = R.id.nav_home;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        String role = SessionManager.getInstance(this).getRole();
        boolean isOwner = "BARBER_OWNER".equals(role);
        if (isOwner) {
            if (bottomNavigationView.getMenu().findItem(R.id.nav_home) != null) {
                bottomNavigationView.getMenu().findItem(R.id.nav_home).setVisible(false);
            }
            if (bottomNavigationView.getMenu().findItem(R.id.nav_search) != null) {
                bottomNavigationView.getMenu().findItem(R.id.nav_search).setVisible(false);
            }
            rootNavItemId = R.id.nav_bookings;
        }
        
        // Initialize fragments only if savedInstanceState is null (prevents duplicates on rotation)
        if (savedInstanceState == null) {
            homeFragment = new HomeFragment();
            searchFragment = new SearchFragment();
            bookingsFragment = new BookingsFragment();
            profileFragment = new ProfileFragment();
            
            
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.add(R.id.fragment_container, homeFragment, "HOME");
            if (isOwner) {
                transaction.hide(homeFragment);
            }
            transaction.add(R.id.fragment_container, searchFragment, "SEARCH").hide(searchFragment);
            transaction.add(R.id.fragment_container, bookingsFragment, "BOOKINGS");
            if (!isOwner) {
                transaction.hide(bookingsFragment);
            }
            transaction.add(R.id.fragment_container, profileFragment, "PROFILE").hide(profileFragment);
            transaction.commitNow();
            
            activeFragment = isOwner ? bookingsFragment : homeFragment;
        } else {
            homeFragment = getSupportFragmentManager().findFragmentByTag("HOME");
            searchFragment = getSupportFragmentManager().findFragmentByTag("SEARCH");
            bookingsFragment = getSupportFragmentManager().findFragmentByTag("BOOKINGS");
            profileFragment = getSupportFragmentManager().findFragmentByTag("PROFILE");

            if (homeFragment == null) {
                homeFragment = new HomeFragment();
            }
            if (searchFragment == null) {
                searchFragment = new SearchFragment();
            }
            if (bookingsFragment == null) {
                bookingsFragment = new BookingsFragment();
            }
            if (profileFragment == null) {
                profileFragment = new ProfileFragment();
            }
            
            // Determine which fragment is currently visible
            if (homeFragment != null && homeFragment.isVisible()) activeFragment = homeFragment;
            else if (searchFragment != null && searchFragment.isVisible()) activeFragment = searchFragment;
            else if (bookingsFragment != null && bookingsFragment.isVisible()) activeFragment = bookingsFragment;
            else if (profileFragment != null && profileFragment.isVisible()) activeFragment = profileFragment;
            else activeFragment = homeFragment;
        }

        rootFragment = rootNavItemId == R.id.nav_bookings ? bookingsFragment : homeFragment;
        
        bottomNavigationView.setSelectedItemId(rootNavItemId);

        
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                switchFragment(homeFragment);
                return true;
            } else if (itemId == R.id.nav_search) {
                switchFragment(searchFragment);
                return true;
            } else if (itemId == R.id.nav_bookings) {
                switchFragment(bookingsFragment);
                return true;
            } else if (itemId == R.id.nav_profile) {
                switchFragment(profileFragment);
                return true;
            }
            
            return false;
        });

        
        // Back press handling: return to Home before exiting
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (activeFragment != rootFragment) {
                    bottomNavigationView.setSelectedItemId(rootNavItemId);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
    
    /**
     * Switch between fragments using show/hide pattern (preserves state)
     */
    private void switchFragment(Fragment targetFragment) {
        if (targetFragment == null || targetFragment == activeFragment) return;
        
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

        if (activeFragment != null && activeFragment.isAdded()) {
            transaction.hide(activeFragment);
        }

        if (targetFragment.isAdded()) {
            transaction.show(targetFragment);
        } else {
            String tag;
            if (targetFragment == homeFragment) tag = "HOME";
            else if (targetFragment == searchFragment) tag = "SEARCH";
            else if (targetFragment == bookingsFragment) tag = "BOOKINGS";
            else if (targetFragment == profileFragment) tag = "PROFILE";
            else tag = targetFragment.getClass().getSimpleName();
            transaction.add(R.id.fragment_container, targetFragment, tag);
        }
        transaction.commit();
        
        activeFragment = targetFragment;
    }
}
