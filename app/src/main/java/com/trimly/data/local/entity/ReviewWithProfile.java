package com.trimly.data.local.entity;

import androidx.room.Embedded;
import androidx.room.Relation;

public class ReviewWithProfile {

    @Embedded
    private ReviewEntity review;

    private String displayName;

    public ReviewWithProfile() {}

    public ReviewEntity getReview() {
        return review;
    }

    public void setReview(ReviewEntity review) {
        this.review = review;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
