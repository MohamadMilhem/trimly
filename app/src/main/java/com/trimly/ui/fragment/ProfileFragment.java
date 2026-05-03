package com.trimly.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.trimly.R;
import com.trimly.data.local.entity.ProfileEntity;
import com.trimly.ui.activity.AuthActivity;
import com.trimly.ui.activity.ManageBarbershopActivity;
import com.trimly.util.InputValidator;
import com.trimly.util.SessionManager;
import com.trimly.viewmodel.ProfileViewModel;

public class ProfileFragment extends Fragment {
    
    private ProfileViewModel profileViewModel;
    private TextView emailText;
    private TextInputEditText displayNameInput;
    private TextInputEditText phoneInput;
    private TextInputLayout displayNameLayout;
    private TextInputLayout phoneLayout;
    private MaterialButton manageBarbershopsButton;
    private ProgressBar progressBar;
    private ProfileEntity currentProfile;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, 
                            @Nullable ViewGroup container, 
                            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        emailText = view.findViewById(R.id.email_text);
        displayNameInput = view.findViewById(R.id.display_name_input);
        phoneInput = view.findViewById(R.id.phone_input);
        displayNameLayout = view.findViewById(R.id.display_name_layout);
        phoneLayout = view.findViewById(R.id.phone_layout);
        MaterialButton saveButton = view.findViewById(R.id.save_button);
        MaterialButton logoutButton = view.findViewById(R.id.logout_button);
        MaterialButton languageButton = view.findViewById(R.id.language_button);
        manageBarbershopsButton = view.findViewById(R.id.manage_barbershops_button);
        progressBar = view.findViewById(R.id.progress_bar_profile);
        
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        
        SessionManager sessionManager = SessionManager.getInstance(requireContext());
        long userId = sessionManager.getUserId();
        
        // Show "Manage Barbershops" button only for BARBER_OWNER
        String role = sessionManager.getRole();
        if ("BARBER_OWNER".equals(role)) {
            manageBarbershopsButton.setVisibility(View.VISIBLE);
        } else {
            manageBarbershopsButton.setVisibility(View.GONE);
        }
        
        // Show ProgressBar for initial profile load
        progressBar.setVisibility(View.VISIBLE);
        
        if (userId > 0) {
            profileViewModel.getUserById(userId).observe(getViewLifecycleOwner(), user -> {
                if (user == null) return;
                emailText.setText(user.getEmail());
            });

            profileViewModel.getUserProfile(userId).observe(getViewLifecycleOwner(), profile -> {
                if (profile == null) return;
                progressBar.setVisibility(View.GONE);
                currentProfile = profile;
                displayNameInput.setText(profile.getDisplayName());
                phoneInput.setText(profile.getPhone());
            });
        }
        
        // Save button click handler
        saveButton.setOnClickListener(v -> handleSaveProfile(saveButton, userId));
        
        // Manage Barbershops button click handler
        manageBarbershopsButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ManageBarbershopActivity.class);
            startActivity(intent);
        });
        
        languageButton.setOnClickListener(v -> showLanguageDialog());
        
        // Logout button click handler
        logoutButton.setOnClickListener(v -> handleLogout(logoutButton));
    }
    
    private void showLanguageDialog() {
        String[] languages = {
            getString(R.string.language_english),
            getString(R.string.language_arabic)
        };
        String[] tags = {"en", "ar"};
        
        new AlertDialog.Builder(requireContext())
            .setTitle(R.string.change_language)
            .setItems(languages, (dialog, which) -> {
                LocaleListCompat appLocale = LocaleListCompat.forLanguageTags(tags[which]);
                AppCompatDelegate.setApplicationLocales(appLocale);
            })
            .show();
    }
    
    private void handleSaveProfile(MaterialButton saveButton, long userId) {
        String displayName = displayNameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        
        // Clear previous errors
        displayNameLayout.setError(null);
        phoneLayout.setError(null);
        
        // Validation: display name is required
        if (displayName.isEmpty()) {
            displayNameLayout.setError(getString(R.string.error_display_name_required));
            return;
        }
        
        // Validation: phone is optional, but if provided must be valid
        if (!phone.isEmpty() && !isValidPhone(phone)) {
            phoneLayout.setError(getString(R.string.error_invalid_phone));
            return;
        }
        
        // Construct updated profile (preserve id and profileImageUri)
        ProfileEntity updatedProfile = new ProfileEntity(
            currentProfile.getId(),
            userId,
            displayName,
            phone.isEmpty() ? null : phone,
            currentProfile.getProfileImageUri()
        );
        
        // Call ViewModel and observe Resource
        profileViewModel.updateProfile(updatedProfile).observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            switch (resource.getStatus()) {
                case LOADING:
                    saveButton.setEnabled(false);
                    break;
                case SUCCESS:
                    saveButton.setEnabled(true);
                    Toast.makeText(requireContext(), R.string.profile_updated_success, Toast.LENGTH_SHORT).show();
                    break;
                case ERROR:
                    saveButton.setEnabled(true);
                    Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }
    
    private void handleLogout(MaterialButton logoutButton) {
        profileViewModel.logout().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            switch (resource.getStatus()) {
                case LOADING:
                    logoutButton.setEnabled(false);
                    break;
                case SUCCESS:
                    Intent intent = new Intent(requireContext(), AuthActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                    break;
                case ERROR:
                    logoutButton.setEnabled(true);
                    Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }
    
    private boolean isValidPhone(String phone) {
        // Phone validation: allow digits, plus sign, hyphens, and spaces
        return phone.matches("^[+0-9\\-\\s()]+$") && phone.length() >= 7;
    }
}
