package com.trimly.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.trimly.R;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.ui.adapter.BookingAdapter;
import com.trimly.util.SessionManager;
import com.trimly.viewmodel.BookingViewModel;
import com.trimly.viewmodel.BookingViewModelFactory;
import com.trimly.viewmodel.ReviewViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingsFragment extends Fragment {
    
    private BookingViewModel bookingViewModel;
    private ReviewViewModel reviewViewModel;
    private BookingAdapter bookingAdapter;
    private TabLayout tabLayout;
    private TextView emptyStateText;
    private ProgressBar progressBar;
    private List<BookingEntity> allBookings = new ArrayList<>();
    private int currentTab = 0;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, 
                            @Nullable ViewGroup container, 
                            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bookings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        tabLayout = view.findViewById(R.id.bookings_tab_layout);
        RecyclerView recyclerView = view.findViewById(R.id.bookings_recycler);
        emptyStateText = view.findViewById(R.id.empty_state_text);
        progressBar = view.findViewById(R.id.progress_bar_bookings);
        
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_upcoming));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_past));
        
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                filterBookings(allBookings);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
        
        bookingAdapter = new BookingAdapter(bookingId -> {
            bookingViewModel.cancelBooking(bookingId);
        });
        bookingAdapter.setOnReviewClickListener(booking -> {
            ReviewDialogFragment dialog = ReviewDialogFragment.newInstance(booking.getId(), booking.getBarbershopId());
            dialog.show(getParentFragmentManager(), "review_dialog");
        });
        recyclerView.setAdapter(bookingAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        BookingViewModelFactory factory = new BookingViewModelFactory(requireActivity().getApplication());
        bookingViewModel = new ViewModelProvider(this, factory).get(BookingViewModel.class);
        reviewViewModel = new ViewModelProvider(this).get(ReviewViewModel.class);
        
        SessionManager sessionManager = SessionManager.getInstance(requireContext());
        long userId = sessionManager.getUserId();
        
        progressBar.setVisibility(View.VISIBLE);
        
        if (userId > 0) {
            bookingViewModel.getBookingsByUserId(userId).observe(getViewLifecycleOwner(), bookings -> {
                progressBar.setVisibility(View.GONE);
                if (bookings != null) {
                    allBookings = bookings;
                    filterBookings(allBookings);
                    loadReviewExistence(bookings);
                }
            });
            
            bookingViewModel.getBookingResult().observe(getViewLifecycleOwner(), resource -> {
                if (resource == null) return;
                
                switch (resource.getStatus()) {
                    case SUCCESS:
                        Toast.makeText(requireContext(), R.string.booking_cancelled, Toast.LENGTH_SHORT).show();
                        break;
                    case ERROR:
                        Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_SHORT).show();
                        break;
                    case LOADING:
                        break;
                }
            });
        }
    }
    
    private void loadReviewExistence(List<BookingEntity> bookings) {
        Map<Long, Boolean> reviewMap = new HashMap<>();
        
        for (BookingEntity booking : bookings) {
            if ("COMPLETED".equals(booking.getStatus())) {
                reviewViewModel.getReviewByBookingId(booking.getId()).observe(getViewLifecycleOwner(), review -> {
                    reviewMap.put(booking.getId(), review != null);
                    bookingAdapter.setReviewExistence(reviewMap);
                });
            }
        }
    }

    private void filterBookings(List<BookingEntity> bookings) {
        List<BookingEntity> filtered = new ArrayList<>();
        for (BookingEntity booking : bookings) {
            String status = booking.getStatus();
            if (currentTab == 0) {
                if ("PENDING".equals(status) || "CONFIRMED".equals(status)) {
                    filtered.add(booking);
                }
            } else {
                if ("COMPLETED".equals(status) || "CANCELLED".equals(status) || "NO_SHOW".equals(status)) {
                    filtered.add(booking);
                }
            }
        }
        
        bookingAdapter.submitList(filtered);
        
        if (filtered.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            emptyStateText.setText(currentTab == 0 ? R.string.no_bookings_yet : R.string.no_past_bookings);
        } else {
            emptyStateText.setVisibility(View.GONE);
        }
    }
}
