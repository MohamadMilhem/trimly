package com.trimly.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trimly.data.Resource;
import com.trimly.data.local.entity.ReviewEntity;
import com.trimly.data.local.entity.ReviewWithProfile;
import com.trimly.data.repository.ReviewRepository;
import com.trimly.util.AppExecutors;

import java.util.List;

public class ReviewViewModel extends AndroidViewModel {
    
    private final ReviewRepository reviewRepository;
    private final AppExecutors executors;
    
    private final MutableLiveData<Resource<Void>> submitReviewResult;
    private final MutableLiveData<Resource<Void>> deleteReviewResult;
    
    public ReviewViewModel(@NonNull Application application) {
        super(application);
        this.reviewRepository = new ReviewRepository(application);
        this.executors = AppExecutors.getInstance();
        this.submitReviewResult = new MutableLiveData<>();
        this.deleteReviewResult = new MutableLiveData<>();
    }
    
     public LiveData<List<ReviewEntity>> getReviews(long barbershopId) {
         return reviewRepository.getReviewsByBarbershop(barbershopId);
     }

     public LiveData<List<ReviewWithProfile>> getReviewsWithProfile(long barbershopId) {
         return reviewRepository.getReviewsWithProfile(barbershopId);
     }
     
     public LiveData<ReviewEntity> getReviewByBookingId(long bookingId) {
         return reviewRepository.getByBookingId(bookingId);
     }
     
     public LiveData<Resource<Void>> getSubmitReviewResult() {
        return submitReviewResult;
    }
    
    public LiveData<Resource<Void>> getDeleteReviewResult() {
        return deleteReviewResult;
    }
    
    public void submitReview(ReviewEntity review) {
        submitReviewResult.setValue(Resource.loading(null));
        
        executors.diskIO().execute(() -> {
            try {
                reviewRepository.insert(review);
                reviewRepository.updateBarbershopRating(review.getBarbershopId());
                submitReviewResult.postValue(Resource.success(null));
            } catch (Exception e) {
                submitReviewResult.postValue(
                        Resource.error("Failed to submit review: " + e.getMessage(), null));
            }
        });
    }
    
    public void deleteReview(long reviewId, long barbershopId) {
        deleteReviewResult.setValue(Resource.loading(null));
        
        executors.diskIO().execute(() -> {
            try {
                ReviewEntity review = new ReviewEntity();
                review.setId(reviewId);
                reviewRepository.delete(review);
                reviewRepository.updateBarbershopRating(barbershopId);
                deleteReviewResult.postValue(Resource.success(null));
            } catch (Exception e) {
                deleteReviewResult.postValue(
                        Resource.error("Failed to delete review: " + e.getMessage(), null));
            }
        });
    }
}
