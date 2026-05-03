package com.trimly.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.trimly.R;
import com.trimly.data.Resource;
import com.trimly.ui.activity.MainActivity;
import com.trimly.viewmodel.AuthViewModel;
import com.trimly.viewmodel.AuthViewModelFactory;

public class LoginFragment extends Fragment {
    
    private AuthViewModel authViewModel;
    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText emailInput, passwordInput;
    private Button loginButton;
    private ProgressBar progressBar;
    private TextView registerLink;
    private View languageButton;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);
        
        emailLayout = view.findViewById(R.id.email_layout);
        emailInput = view.findViewById(R.id.email_input);
        passwordLayout = view.findViewById(R.id.password_layout);
        passwordInput = view.findViewById(R.id.password_input);
        loginButton = view.findViewById(R.id.login_button);
        progressBar = view.findViewById(R.id.progress_bar);
        registerLink = view.findViewById(R.id.register_link);
        languageButton = view.findViewById(R.id.language_button);
        
        AuthViewModelFactory factory = new AuthViewModelFactory(requireActivity().getApplication());
        authViewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);
        
        loginButton.setOnClickListener(v -> attemptLogin());
        registerLink.setOnClickListener(v -> {
            if (getActivity() instanceof com.trimly.ui.activity.AuthActivity) {
                ((com.trimly.ui.activity.AuthActivity) getActivity()).showRegisterFragment();
            }
        });

        if (languageButton != null) {
            languageButton.setOnClickListener(v -> showLanguageDialog());
        }
        
        return view;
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
    
    private void attemptLogin() {
        String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString().trim() : "";
        
        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.email_required));
            return;
        }
        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.password_required));
            return;
        }
        
        emailLayout.setError(null);
        passwordLayout.setError(null);
        
        authViewModel.login(email, password).observe(getViewLifecycleOwner(), resource -> {
            if (resource.getStatus() == Resource.Status.LOADING) {
                showLoading(true);
            } else if (resource.getStatus() == Resource.Status.SUCCESS) {
                showLoading(false);
                navigateToMain();
            } else if (resource.getStatus() == Resource.Status.ERROR) {
                showLoading(false);
                showError(resource.getMessage());
            }
        });
    }
    
    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!isLoading);
        emailInput.setEnabled(!isLoading);
        passwordInput.setEnabled(!isLoading);
    }
    
    private void showError(String message) {
        View view = getView();
        if (view != null) {
            Snackbar.make(view, message != null ? message : "Unknown error", Snackbar.LENGTH_LONG).show();
        }
    }
    
    private void navigateToMain() {
        Intent intent = new Intent(requireContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}