package com.trimly.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.textfield.TextInputEditText;
import com.trimly.R;
import com.trimly.util.SessionManager;
import com.trimly.viewmodel.ProfileViewModel;

public class ProfileFragment extends Fragment {
    
    private ProfileViewModel profileViewModel;
    private TextView emailText;
    private TextInputEditText displayNameInput;
    private TextInputEditText phoneInput;
    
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
        
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        
        SessionManager sessionManager = SessionManager.getInstance(requireContext());
        long userId = sessionManager.getUserId();
        
        if (userId > 0) {
            profileViewModel.getUserById(userId).observe(getViewLifecycleOwner(), user -> {
                if (user == null) return;
                emailText.setText(user.getEmail());
            });

            profileViewModel.getUserProfile(userId).observe(getViewLifecycleOwner(), profile -> {
                if (profile == null) return;
                displayNameInput.setText(profile.getDisplayName());
                phoneInput.setText(profile.getPhoneNumber());
            });
        }
    }
}
