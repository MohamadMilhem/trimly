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
import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.BarbershopDao;
import com.trimly.data.local.dao.ServiceDao;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.data.local.entity.ServiceEntity;
import com.trimly.ui.adapter.BookingAdapter;
import com.trimly.util.AppExecutors;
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
    private boolean isOwner;
    private ServiceDao serviceDao;
    private BarbershopDao barbershopDao;
    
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
            if (!isOwner) {
                bookingViewModel.cancelBooking(bookingId);
            }
        });
        bookingAdapter.setOwnerMode(isOwner);
        bookingAdapter.setOnReviewClickListener(booking -> {
            ReviewDialogFragment dialog = ReviewDialogFragment.newInstance(booking.getId(), booking.getBarbershopId());
            dialog.show(getParentFragmentManager(), "review_dialog");
        });
        bookingAdapter.setOnBookingClickListener(booking -> {
            if (isOwner) {
                showOwnerBookingActions(booking);
            }
        });
        recyclerView.setAdapter(bookingAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        BookingViewModelFactory factory = new BookingViewModelFactory(requireActivity().getApplication());
        bookingViewModel = new ViewModelProvider(this, factory).get(BookingViewModel.class);
        reviewViewModel = new ViewModelProvider(this).get(ReviewViewModel.class);

        AppDatabase db = AppDatabase.getInstance(requireContext());
        serviceDao = db.serviceDao();
        barbershopDao = db.barbershopDao();
        
        SessionManager sessionManager = SessionManager.getInstance(requireContext());
        long userId = sessionManager.getUserId();
        isOwner = "BARBER_OWNER".equals(sessionManager.getRole());
        bookingAdapter.setOwnerMode(isOwner);
        
        progressBar.setVisibility(View.VISIBLE);
        
        if (userId > 0) {
            if (isOwner) {
                bookingViewModel.getBookingsByOwnerId(userId).observe(getViewLifecycleOwner(), bookings -> {
                    progressBar.setVisibility(View.GONE);
                    if (bookings != null) {
                        allBookings = bookings;
                        filterBookings(allBookings);
                        resolveBookingNames(bookings);
                    }
                });
            } else {
                bookingViewModel.getBookingsByUserId(userId).observe(getViewLifecycleOwner(), bookings -> {
                    progressBar.setVisibility(View.GONE);
                    if (bookings != null) {
                        allBookings = bookings;
                        filterBookings(allBookings);
                        loadReviewExistence(bookings);
                        resolveBookingNames(bookings);
                    }
                });
            }

            bookingViewModel.getBookingResult().observe(getViewLifecycleOwner(), resource -> {
                progressBar.setVisibility(View.GONE);
                if (resource == null) return;
                
                switch (resource.getStatus()) {
                    case SUCCESS:
                        Toast.makeText(requireContext(), isOwner ? R.string.booking_status_updated : R.string.booking_cancelled, Toast.LENGTH_SHORT).show();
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

            if (isOwner) {
                emptyStateText.setText(R.string.no_bookings_for_salons);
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

        bookingAdapter.setOnReviewClickListener(isOwner ? null : booking -> {
            ReviewDialogFragment dialog = ReviewDialogFragment.newInstance(booking.getId(), booking.getBarbershopId());
            dialog.show(getParentFragmentManager(), "review_dialog");
        });
        
        if (filtered.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            if (isOwner) {
                emptyStateText.setText(currentTab == 0 ? R.string.no_bookings_for_salons : R.string.no_past_bookings_for_salons);
            } else {
                emptyStateText.setText(currentTab == 0 ? R.string.no_bookings_yet : R.string.no_past_bookings);
            }
        } else {
            emptyStateText.setVisibility(View.GONE);
        }
    }

    private void resolveBookingNames(List<BookingEntity> bookings) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            Map<Long, String> serviceNames = new HashMap<>();
            Map<Long, String> barbershopNames = new HashMap<>();

            for (BookingEntity booking : bookings) {
                long serviceId = booking.getServiceId();
                if (!serviceNames.containsKey(serviceId)) {
                    ServiceEntity service = serviceDao.getByIdSync(serviceId);
                    if (service != null) {
                        serviceNames.put(serviceId, service.getName());
                    }
                }

                long barbershopId = booking.getBarbershopId();
                if (!barbershopNames.containsKey(barbershopId)) {
                    BarbershopEntity barbershop = barbershopDao.getByIdSync(barbershopId);
                    if (barbershop != null) {
                        barbershopNames.put(barbershopId, barbershop.getName());
                    }
                }
            }

            AppExecutors.getInstance().mainThread().execute(() -> {
                if (isAdded()) {
                    bookingAdapter.setNameMaps(serviceNames, barbershopNames);
                }
            });
        });
    }

    private void showOwnerBookingActions(BookingEntity booking) {
        if (booking == null || booking.getStatus() == null) {
            return;
        }

        String status = booking.getStatus();
        if ("PENDING".equals(status)) {
            String[] actions = new String[] {
                getString(R.string.booking_action_confirm),
                getString(R.string.booking_action_cancel)
            };
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.booking_action_title)
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        bookingViewModel.updateBookingStatus(booking.getId(), "CONFIRMED");
                    } else {
                        bookingViewModel.updateBookingStatus(booking.getId(), "CANCELLED");
                    }
                })
                .show();
        } else if ("CONFIRMED".equals(status)) {
            String[] actions = new String[] {
                getString(R.string.booking_action_complete),
                getString(R.string.booking_action_no_show),
                getString(R.string.booking_action_cancel)
            };
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.booking_action_title)
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        bookingViewModel.updateBookingStatus(booking.getId(), "COMPLETED");
                    } else if (which == 1) {
                        bookingViewModel.updateBookingStatus(booking.getId(), "NO_SHOW");
                    } else {
                        bookingViewModel.updateBookingStatus(booking.getId(), "CANCELLED");
                    }
                })
                .show();
        }
    }
}
