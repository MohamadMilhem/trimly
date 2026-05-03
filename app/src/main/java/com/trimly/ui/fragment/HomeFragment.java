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
import android.content.Intent;
import com.trimly.R;
import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.BarbershopDao;
import com.trimly.data.local.dao.ServiceDao;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.data.local.entity.ServiceEntity;
import com.trimly.ui.activity.BarbershopDetailActivity;
import com.trimly.ui.adapter.BarbershopAdapter;
import com.trimly.ui.adapter.BookingAdapter;
import com.trimly.util.AppExecutors;
import com.trimly.viewmodel.HomeViewModel;
import com.trimly.viewmodel.HomeViewModelFactory;
import com.trimly.viewmodel.FavoriteViewModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {
    
    private HomeViewModel viewModel;
    private FavoriteViewModel favoriteViewModel;
    private BarbershopAdapter barbershopAdapter;
    private BarbershopAdapter favoritesAdapter;
    private BookingAdapter bookingAdapter;
    private ProgressBar progressBar;
    private TextView emptyBarbershopsText;
    private TextView emptyFavoritesText;
    private TextView emptyBookingsText;
    private ServiceDao serviceDao;
    private BarbershopDao barbershopDao;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, 
                            @Nullable ViewGroup container, 
                            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        HomeViewModelFactory factory = new HomeViewModelFactory(requireActivity().getApplication());
        viewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);
        favoriteViewModel = new ViewModelProvider(this).get(FavoriteViewModel.class);

        AppDatabase db = AppDatabase.getInstance(requireContext());
        serviceDao = db.serviceDao();
        barbershopDao = db.barbershopDao();
        
        RecyclerView barbershopRecyclerView = view.findViewById(R.id.barbershops_recycler);
        RecyclerView favoritesRecyclerView = view.findViewById(R.id.favorites_recycler);
        RecyclerView bookingsRecyclerView = view.findViewById(R.id.bookings_recycler);
        progressBar = view.findViewById(R.id.progress_bar_home);
        emptyBarbershopsText = view.findViewById(R.id.empty_barbershops);
        emptyFavoritesText = view.findViewById(R.id.empty_favorites);
        emptyBookingsText = view.findViewById(R.id.empty_bookings);
        
        // Barbershop RecyclerView (horizontal)
        barbershopAdapter = new BarbershopAdapter(barbershop -> {
            Intent intent = new Intent(requireContext(), BarbershopDetailActivity.class);
            intent.putExtra(BarbershopDetailActivity.EXTRA_BARBERSHOP_ID, barbershop.getId());
            startActivity(intent);
        });
        barbershopRecyclerView.setAdapter(barbershopAdapter);
        barbershopRecyclerView.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        
        favoritesAdapter = new BarbershopAdapter(barbershop -> {
            Intent intent = new Intent(requireContext(), BarbershopDetailActivity.class);
            intent.putExtra(BarbershopDetailActivity.EXTRA_BARBERSHOP_ID, barbershop.getId());
            startActivity(intent);
        });
        favoritesRecyclerView.setAdapter(favoritesAdapter);
        favoritesRecyclerView.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        
        bookingAdapter = new BookingAdapter(null);
        bookingsRecyclerView.setAdapter(bookingAdapter);
        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        // Show ProgressBar on start
        progressBar.setVisibility(View.VISIBLE);
        
        // Observe LiveData
        viewModel.getFeaturedBarbershops().observe(getViewLifecycleOwner(), barbershops -> {
            progressBar.setVisibility(View.GONE);
            barbershopAdapter.submitList(barbershops);
            emptyBarbershopsText.setVisibility(
                barbershops == null || barbershops.isEmpty() ? View.VISIBLE : View.GONE);
            barbershopRecyclerView.setVisibility(
                barbershops == null || barbershops.isEmpty() ? View.GONE : View.VISIBLE);
        });

        favoriteViewModel.getFavoriteBarbershops().observe(getViewLifecycleOwner(), favorites -> {
            progressBar.setVisibility(View.GONE);
            favoritesAdapter.submitList(favorites);
            emptyFavoritesText.setVisibility(
                favorites == null || favorites.isEmpty() ? View.VISIBLE : View.GONE);
            favoritesRecyclerView.setVisibility(
                favorites == null || favorites.isEmpty() ? View.GONE : View.VISIBLE);
        });
        
        viewModel.getUpcomingBookings().observe(getViewLifecycleOwner(), bookings -> {
            progressBar.setVisibility(View.GONE);
            bookingAdapter.submitList(bookings);
            resolveBookingNames(bookings);
            emptyBookingsText.setVisibility(
                bookings == null || bookings.isEmpty() ? View.VISIBLE : View.GONE);
            bookingsRecyclerView.setVisibility(
                bookings == null || bookings.isEmpty() ? View.GONE : View.VISIBLE);
        });
    }

    private void resolveBookingNames(List<BookingEntity> bookings) {
        if (bookings == null || bookings.isEmpty()) {
            bookingAdapter.setNameMaps(new HashMap<>(), new HashMap<>());
            return;
        }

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
}
