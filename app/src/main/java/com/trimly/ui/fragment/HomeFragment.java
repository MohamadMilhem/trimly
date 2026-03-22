package com.trimly.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.trimly.ui.activity.BarbershopDetailActivity;
import com.trimly.ui.adapter.BarbershopAdapter;
import com.trimly.ui.adapter.BookingAdapter;
import com.trimly.viewmodel.HomeViewModel;
import com.trimly.viewmodel.HomeViewModelFactory;

public class HomeFragment extends Fragment {
    
    private HomeViewModel viewModel;
    private BarbershopAdapter barbershopAdapter;
    private BookingAdapter bookingAdapter;
    private TextView emptyBarbershopsText;
    private TextView emptyBookingsText;
    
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
        
        // Initialize ViewModel with factory
        HomeViewModelFactory factory = new HomeViewModelFactory(requireActivity().getApplication());
        viewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);
        
        // Setup RecyclerViews
        RecyclerView barbershopRecyclerView = view.findViewById(R.id.barbershops_recycler);
        RecyclerView bookingsRecyclerView = view.findViewById(R.id.bookings_recycler);
        emptyBarbershopsText = view.findViewById(R.id.empty_barbershops);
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
        
        // Booking RecyclerView (vertical)
        bookingAdapter = new BookingAdapter();
        bookingsRecyclerView.setAdapter(bookingAdapter);
        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        // Observe LiveData
        viewModel.getFeaturedBarbershops().observe(getViewLifecycleOwner(), barbershops -> {
            barbershopAdapter.submitList(barbershops);
            emptyBarbershopsText.setVisibility(
                barbershops == null || barbershops.isEmpty() ? View.VISIBLE : View.GONE);
            barbershopRecyclerView.setVisibility(
                barbershops == null || barbershops.isEmpty() ? View.GONE : View.VISIBLE);
        });
        
        viewModel.getUpcomingBookings().observe(getViewLifecycleOwner(), bookings -> {
            bookingAdapter.submitList(bookings);
            emptyBookingsText.setVisibility(
                bookings == null || bookings.isEmpty() ? View.VISIBLE : View.GONE);
            bookingsRecyclerView.setVisibility(
                bookings == null || bookings.isEmpty() ? View.GONE : View.VISIBLE);
        });
    }
}
