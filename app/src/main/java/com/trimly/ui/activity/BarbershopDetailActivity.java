package com.trimly.ui.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.trimly.R;
import com.trimly.data.repository.BarbershopRepository;
import com.trimly.data.repository.ServiceRepository;
import com.trimly.ui.adapter.ServiceAdapter;

import java.util.Locale;

import androidx.lifecycle.ViewModelProvider;
import com.trimly.data.local.entity.ReviewEntity;
import com.trimly.ui.adapter.ReviewAdapter;
import com.trimly.viewmodel.ReviewViewModel;
import com.trimly.viewmodel.FavoriteViewModel;
import android.view.View;
import java.util.List;

public class BarbershopDetailActivity extends AppCompatActivity {

    public static final String EXTRA_BARBERSHOP_ID = "barbershop_id";

    private BarbershopRepository barbershopRepository;
    private ServiceRepository serviceRepository;
    private ReviewViewModel reviewViewModel;
    private FavoriteViewModel favoriteViewModel;
    private ServiceAdapter serviceAdapter;
    private ReviewAdapter reviewAdapter;

    private TextView nameText;
    private TextView descriptionText;
    private TextView ratingText;
    private TextView locationText;
    private TextView phoneText;
    private TextView averageRatingText;
    private TextView noReviewsText;
    private Button bookNowButton;
    private ImageButton favoriteButton;
    private RecyclerView recyclerView;
    private RecyclerView reviewsRecyclerView;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barbershop_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        long barbershopId = getIntent().getLongExtra(EXTRA_BARBERSHOP_ID, -1);
        if (barbershopId == -1) {
            Toast.makeText(this, "Barbershop not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews(barbershopId);
        setupRecyclerView();
        setupReviewsRecyclerView();

        barbershopRepository = new BarbershopRepository(getApplication());
        serviceRepository = new ServiceRepository(getApplication());
        reviewViewModel = new ViewModelProvider(this).get(ReviewViewModel.class);
        favoriteViewModel = new ViewModelProvider(this).get(FavoriteViewModel.class);

        // Show ProgressBar for initial barbershop data load
        progressBar.setVisibility(View.VISIBLE);

        loadData(barbershopId);
    }

    private void initViews(long barbershopId) {
        nameText = findViewById(R.id.text_barbershop_name);
        descriptionText = findViewById(R.id.text_barbershop_description);
        ratingText = findViewById(R.id.text_rating);
        locationText = findViewById(R.id.text_location);
        phoneText = findViewById(R.id.text_phone);
        averageRatingText = findViewById(R.id.text_average_rating);
        noReviewsText = findViewById(R.id.text_no_reviews);
        bookNowButton = findViewById(R.id.button_book_now);
        favoriteButton = findViewById(R.id.button_favorite);
        recyclerView = findViewById(R.id.recycler_view_services);
        reviewsRecyclerView = findViewById(R.id.recycler_view_reviews);
        progressBar = findViewById(R.id.progress_bar_barbershop_detail);

        bookNowButton.setOnClickListener(v -> {
            com.trimly.ui.dialog.ServiceSelectionDialog dialog = 
                com.trimly.ui.dialog.ServiceSelectionDialog.newInstance(barbershopId);
            dialog.setOnServiceSelectedListener(service -> {
                android.content.Intent intent = new android.content.Intent(this, SlotSelectionActivity.class);
                intent.putExtra(SlotSelectionActivity.EXTRA_BARBERSHOP_ID, barbershopId);
                intent.putExtra(SlotSelectionActivity.EXTRA_SERVICE_ID, service.getId());
                intent.putExtra(SlotSelectionActivity.EXTRA_SERVICE_NAME, service.getName());
                startActivity(intent);
            });
            dialog.show(getSupportFragmentManager(), "service_selection");
        });
    }

    private void setupRecyclerView() {
        serviceAdapter = new ServiceAdapter(service -> {
            com.trimly.ui.dialog.ServiceSelectionDialog dialog = 
                com.trimly.ui.dialog.ServiceSelectionDialog.newInstance(getIntent().getLongExtra(EXTRA_BARBERSHOP_ID, -1));
            dialog.setOnServiceSelectedListener(s -> {
                android.content.Intent intent = new android.content.Intent(this, SlotSelectionActivity.class);
                intent.putExtra(SlotSelectionActivity.EXTRA_BARBERSHOP_ID, getIntent().getLongExtra(EXTRA_BARBERSHOP_ID, -1));
                intent.putExtra(SlotSelectionActivity.EXTRA_SERVICE_ID, s.getId());
                intent.putExtra(SlotSelectionActivity.EXTRA_SERVICE_NAME, s.getName());
                startActivity(intent);
            });
            dialog.show(getSupportFragmentManager(), "service_selection");
        }, null);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(serviceAdapter);
    }

    private void setupReviewsRecyclerView() {
        reviewAdapter = new ReviewAdapter();
        reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewsRecyclerView.setAdapter(reviewAdapter);
    }

    private void loadData(long barbershopId) {
        barbershopRepository.getBarbershopById(barbershopId).observe(this, barbershop -> {
            progressBar.setVisibility(View.GONE);
            if (barbershop != null) {
                nameText.setText(barbershop.getName());
                descriptionText.setText(barbershop.getDescription());
                ratingText.setText(String.format(Locale.getDefault(), "%.1f", barbershop.getRating()));
                locationText.setText(barbershop.getLocation());
                phoneText.setText("(555) 123-4567");
                
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(barbershop.getName());
                }
            }
        });

        serviceRepository.getServicesByBarbershopId(barbershopId).observe(this, services -> {
            serviceAdapter.submitList(services);
            bookNowButton.setEnabled(services != null && !services.isEmpty());
        });

        reviewViewModel.getReviews(barbershopId).observe(this, reviews -> {
            if (reviews == null || reviews.isEmpty()) {
                noReviewsText.setVisibility(View.VISIBLE);
                reviewsRecyclerView.setVisibility(View.GONE);
                averageRatingText.setVisibility(View.GONE);
            } else {
                noReviewsText.setVisibility(View.GONE);
                reviewsRecyclerView.setVisibility(View.VISIBLE);
                averageRatingText.setVisibility(View.VISIBLE);
                reviewAdapter.setReviews(reviews);
                averageRatingText.setText(calculateAverageRating(reviews));
            }
        });

        favoriteViewModel.isFavorite(barbershopId).observe(this, isFavorite -> {
            if (isFavorite != null && isFavorite) {
                favoriteButton.setImageResource(android.R.drawable.ic_menu_favorites);
                favoriteButton.setImageTintList(android.content.res.ColorStateList.valueOf(
                    getResources().getColor(android.R.color.holo_red_dark, getTheme())));
            } else {
                favoriteButton.setImageResource(android.R.drawable.ic_menu_favorites);
                favoriteButton.setImageTintList(android.content.res.ColorStateList.valueOf(
                    getResources().getColor(android.R.color.darker_gray, getTheme())));
            }
        });

        favoriteButton.setOnClickListener(v -> {
            favoriteViewModel.toggleFavorite(barbershopId);
        });

        favoriteViewModel.getToggleFavoriteResult().observe(this, resource -> {
            if (resource != null) {
                if (resource.getStatus() == com.trimly.util.Resource.Status.LOADING) {
                    favoriteButton.setEnabled(false);
                } else {
                    favoriteButton.setEnabled(true);
                    if (resource.getStatus() == com.trimly.util.Resource.Status.ERROR && resource.getMessage() != null) {
                        Toast.makeText(this, "Error: " + resource.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private String calculateAverageRating(List<ReviewEntity> reviews) {
        float sum = 0;
        for (ReviewEntity review : reviews) {
            sum += review.getRating();
        }
        float average = sum / reviews.size();
        return String.format(Locale.getDefault(), getString(R.string.average_rating_format), average, reviews.size());
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
