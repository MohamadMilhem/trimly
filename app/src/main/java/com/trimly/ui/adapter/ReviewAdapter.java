package com.trimly.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trimly.R;
import com.trimly.data.local.entity.ReviewWithProfile;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {
    private List<ReviewWithProfile> reviews = new ArrayList<>();

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(reviews.get(position));
    }

    @Override
    public int getItemCount() {
        return reviews != null ? reviews.size() : 0;
    }

    public void setReviews(List<ReviewWithProfile> reviews) {
        this.reviews = reviews;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView userNameText, commentText, dateText;
        RatingBar ratingBar;

        ViewHolder(View itemView) {
            super(itemView);
            userNameText = itemView.findViewById(R.id.user_name);
            ratingBar = itemView.findViewById(R.id.rating_bar);
            commentText = itemView.findViewById(R.id.comment);
            dateText = itemView.findViewById(R.id.date);
        }

        void bind(ReviewWithProfile reviewWithProfile) {
            String name = reviewWithProfile.getDisplayName();
            if (name == null || name.trim().isEmpty()) {
                name = "User #" + reviewWithProfile.getReview().getUserId();
            }
            userNameText.setText(name);
            ratingBar.setRating(reviewWithProfile.getReview().getRating());

            String comment = reviewWithProfile.getReview().getComment();
            if (comment != null && !comment.trim().isEmpty()) {
                commentText.setText(comment);
                commentText.setVisibility(View.VISIBLE);
            } else {
                commentText.setVisibility(View.GONE);
            }

            String formatPattern = itemView.getContext().getString(R.string.review_date_format);
            SimpleDateFormat sdf = new SimpleDateFormat(formatPattern, Locale.getDefault());
            dateText.setText(sdf.format(new Date(reviewWithProfile.getReview().getCreatedAt())));
        }
    }
}
