package com.trimly.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.trimly.R;
import com.trimly.data.Resource;
import com.trimly.util.InputValidator;
import com.trimly.viewmodel.AuthViewModel;
import com.trimly.viewmodel.AuthViewModelFactory;

public class RegisterFragment extends Fragment {
    
    private AuthViewModel authViewModel;
    private TextInputLayout emailLayout, passwordLayout, confirmPasswordLayout;
    private TextInputEditText emailInput, passwordInput, confirmPasswordInput;
    private RadioGroup roleGroup;
    private MaterialButton registerButton;
    private ProgressBar progressBar;
    private TextView loginLink;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_register, container, false);
        
        emailLayout = view.findViewById(R.id.email_layout);
        emailInput = view.findViewById(R.id.email_input);
        passwordLayout = view.findViewById(R.id.password_layout);
        passwordInput = view.findViewById(R.id.password_input);
        confirmPasswordLayout = view.findViewById(R.id.confirm_password_layout);
        confirmPasswordInput = view.findViewById(R.id.confirm_password_input);
        roleGroup = view.findViewById(R.id.role_group);
        registerButton = view.findViewById(R.id.register_button);
        progressBar = view.findViewById(R.id.progress_bar);
        loginLink = view.findViewById(R.id.login_link);
        
        AuthViewModelFactory factory = new AuthViewModelFactory(requireActivity().getApplication());
        authViewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);
        
        registerButton.setOnClickListener(v -> attemptRegister());
        loginLink.setOnClickListener(v -> {
            if (getActivity() instanceof com.trimly.ui.activity.AuthActivity) {
                ((com.trimly.ui.activity.AuthActivity) getActivity()).showLoginFragment();
            }
        });
        
        return view;
    }
    
    private void attemptRegister() {
        String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString().trim() : "";
        String confirmPassword = confirmPasswordInput.getText() != null ? confirmPasswordInput.getText().toString().trim() : "";
        
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmPasswordLayout.setError(null);
        
        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.email_required));
            return;
        }
        if (!InputValidator.isValidEmail(email)) {
            emailLayout.setError("Invalid email format");
            return;
        }
        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.password_required));
            return;
        }
        if (!InputValidator.isValidPassword(password)) {
            passwordLayout.setError("Password must be at least 8 characters with Latin letters/numbers/symbols");
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordLayout.setError(getString(R.string.passwords_mismatch));
            return;
        }
        
        int selectedId = roleGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Snackbar.make(requireView(), "Please select a role", Snackbar.LENGTH_SHORT).show();
            return;
        }
        String role = selectedId == R.id.role_customer ? "CUSTOMER" : "BARBER_OWNER";
        
        authViewModel.register(email, password, role).observe(getViewLifecycleOwner(), resource -> {
            if (resource.getStatus() == Resource.Status.LOADING) {
                showLoading(true);
            } else if (resource.getStatus() == Resource.Status.SUCCESS) {
                showLoading(false);
                Snackbar.make(requireView(), getString(R.string.registration_success), Snackbar.LENGTH_LONG).show();
                if (getActivity() instanceof com.trimly.ui.activity.AuthActivity) {
                    ((com.trimly.ui.activity.AuthActivity) getActivity()).showLoginFragment();
                }
            } else if (resource.getStatus() == Resource.Status.ERROR) {
                showLoading(false);
                showError(resource.getMessage());
            }
        });
    }
    
    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        registerButton.setEnabled(!isLoading);
        emailInput.setEnabled(!isLoading);
        passwordInput.setEnabled(!isLoading);
        confirmPasswordInput.setEnabled(!isLoading);
        roleGroup.setEnabled(!isLoading);
    }
    
    private void showError(String message) {
        View view = getView();
        if (view != null) {
            Snackbar.make(view, message != null ? message : "Unknown error", Snackbar.LENGTH_LONG).show();
        }
    }
}
