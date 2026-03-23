package com.trimly.ui.fragment;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.trimly.R;
import com.trimly.data.local.entity.ReviewEntity;
import com.trimly.util.SessionManager;
import com.trimly.viewmodel.ReviewViewModel;

public class ReviewDialogFragment extends DialogFragment {

    private static final String ARG_BOOKING_ID = "booking_id";
    private static final String ARG_BARBERSHOP_ID = "barbershop_id";

    private long bookingId;
    private long barbershopId;
    private ReviewViewModel reviewViewModel;

    private MaterialButton submitButton;

    public static ReviewDialogFragment newInstance(long bookingId, long barbershopId) {
        ReviewDialogFragment fragment = new ReviewDialogFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_BOOKING_ID, bookingId);
        args.putLong(ARG_BARBERSHOP_ID, barbershopId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            bookingId = getArguments().getLong(ARG_BOOKING_ID, 0);
            barbershopId = getArguments().getLong(ARG_BARBERSHOP_ID, 0);
        }
        reviewViewModel = new ViewModelProvider(this).get(ReviewViewModel.class);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_review, null);

        RatingBar ratingBar = view.findViewById(R.id.rating_bar);
        TextInputEditText commentInput = view.findViewById(R.id.comment_input);
        MaterialButton cancelButton = view.findViewById(R.id.cancel_button);
        submitButton = view.findViewById(R.id.submit_button);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(view)
                .create();

        cancelButton.setOnClickListener(v -> dismiss());
        submitButton.setOnClickListener(v -> handleSubmit(ratingBar, commentInput));

        setupObservers();

        return dialog;
    }

    private void handleSubmit(RatingBar ratingBar, TextInputEditText commentInput) {
        int rating = (int) ratingBar.getRating();
        
        if (rating < 1) {
            Toast.makeText(requireContext(), R.string.error_select_rating, Toast.LENGTH_SHORT).show();
            return;
        }

        submitButton.setEnabled(false);

        String comment = "";
        if (commentInput.getText() != null) {
            comment = commentInput.getText().toString().trim();
        }

        SessionManager sessionManager = SessionManager.getInstance(requireContext());
        long userId = sessionManager.getUserId();

        ReviewEntity reviewEntity = new ReviewEntity(
                0, 
                userId, 
                barbershopId, 
                bookingId, 
                rating, 
                comment, 
                System.currentTimeMillis()
        );

        reviewViewModel.submitReview(reviewEntity);
    }

    private void setupObservers() {
        reviewViewModel.getSubmitReviewResult().observe(this, resource -> {
            if (resource == null) return;

            switch (resource.getStatus()) {
                case LOADING:
                    submitButton.setEnabled(false);
                    submitButton.setText(R.string.submitting);
                    break;
                case SUCCESS:
                    Toast.makeText(requireContext(), R.string.review_submitted, Toast.LENGTH_SHORT).show();
                    submitButton.setEnabled(true);
                    submitButton.setText(R.string.submit_review);
                    dismiss();
                    break;
                case ERROR:
                    Toast.makeText(requireContext(), resource.getMessage() != null ? resource.getMessage() : getString(R.string.review_submit_failed), Toast.LENGTH_SHORT).show();
                    submitButton.setEnabled(true);
                    submitButton.setText(R.string.submit_review);
                    break;
            }
        });
    }
}