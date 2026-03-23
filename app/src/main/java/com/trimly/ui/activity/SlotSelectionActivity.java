package com.trimly.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.trimly.R;
import com.trimly.data.Resource;
import com.trimly.data.local.entity.AvailabilitySlotEntity;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.ui.adapter.SlotAdapter;
import com.trimly.util.SessionManager;
import com.trimly.viewmodel.BookingViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class SlotSelectionActivity extends AppCompatActivity {

    public static final String EXTRA_BARBERSHOP_ID = "barbershop_id";
    public static final String EXTRA_SERVICE_ID = "service_id";
    public static final String EXTRA_SERVICE_NAME = "service_name";

    private long barbershopId;
    private long serviceId;
    private String serviceName;
    
    private BookingViewModel bookingViewModel;
    private Calendar selectedDate;
    
    private CalendarView calendarView;
    private RecyclerView recyclerView;
    private TextView emptySlotsText;
    private ProgressBar progressBar;
    private Button confirmButton;

    private SlotAdapter slotAdapter;
    private List<AvailabilitySlotEntity> allSlots = new ArrayList<>();
    private AvailabilitySlotEntity selectedSlot = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_slot_selection);

        barbershopId = getIntent().getLongExtra(EXTRA_BARBERSHOP_ID, -1);
        serviceId = getIntent().getLongExtra(EXTRA_SERVICE_ID, -1);
        serviceName = getIntent().getStringExtra(EXTRA_SERVICE_NAME);

        if (barbershopId == -1 || serviceId == -1) {
            Toast.makeText(this, "Invalid booking details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupViewModel();
        setupBackPressHandler();
        
        selectedDate = Calendar.getInstance();
        selectedDate.set(Calendar.HOUR_OF_DAY, 0);
        selectedDate.set(Calendar.MINUTE, 0);
        selectedDate.set(Calendar.SECOND, 0);
        selectedDate.set(Calendar.MILLISECOND, 0);
        
        loadSlotsForSelectedDate();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.select_time_slot);
        }

        calendarView = findViewById(R.id.calendar_view);
        recyclerView = findViewById(R.id.recycler_view_slots);
        emptySlotsText = findViewById(R.id.text_empty_slots);
        progressBar = findViewById(R.id.progress_bar_slots);
        confirmButton = findViewById(R.id.btn_confirm_booking);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        slotAdapter = new SlotAdapter(slot -> {
            selectedSlot = slot;
            confirmButton.setEnabled(true);
            slotAdapter.setSelectedSlot(slot);
        });
        recyclerView.setAdapter(slotAdapter);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDate.set(year, month, dayOfMonth, 0, 0, 0);
            selectedDate.set(Calendar.MILLISECOND, 0);
            filterSlotsForDate();
        });

        // Add confirm button click listener
        confirmButton.setOnClickListener(v -> onConfirmBookingClick());
    }

    private void setupViewModel() {
        bookingViewModel = new ViewModelProvider(this, 
            new ViewModelProvider.AndroidViewModelFactory(getApplication())).get(BookingViewModel.class);

        bookingViewModel.getAvailableSlots().observe(this, slots -> {
            progressBar.setVisibility(View.GONE);
            if (slots != null) {
                allSlots = slots;
                filterSlotsForDate();
            } else {
                allSlots.clear();
                showEmptyState(true);
            }
        });

        // Observe booking result
        bookingViewModel.getBookingResult().observe(this, resource -> {
            if (resource == null) return;

            switch (resource.getStatus()) {
                case LOADING:
                    confirmButton.setEnabled(false);
                    progressBar.setVisibility(View.VISIBLE);
                    break;
                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, R.string.booking_confirmed, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                    break;
                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    confirmButton.setEnabled(true);
                    Toast.makeText(this, resource.getMessage(), Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void loadSlotsForSelectedDate() {
        progressBar.setVisibility(View.VISIBLE);
        bookingViewModel.loadAvailableSlots(barbershopId, serviceId, selectedDate.getTimeInMillis());
    }

    private void filterSlotsForDate() {
        long startOfDay = selectedDate.getTimeInMillis();
        
        Calendar endCal = (Calendar) selectedDate.clone();
        endCal.add(Calendar.DAY_OF_MONTH, 1);
        long endOfDay = endCal.getTimeInMillis();

        List<AvailabilitySlotEntity> filteredSlots = new ArrayList<>();
        for (AvailabilitySlotEntity slot : allSlots) {
            if (slot.getStartTime() >= startOfDay && slot.getStartTime() < endOfDay) {
                filteredSlots.add(slot);
            }
        }

        selectedSlot = null;
        confirmButton.setEnabled(false);
        slotAdapter.setSelectedSlot(null);
        slotAdapter.submitList(filteredSlots);
        showEmptyState(filteredSlots.isEmpty());
    }

    private void showEmptyState(boolean isEmpty) {
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptySlotsText.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptySlotsText.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupBackPressHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // If user has selected a slot, confirm before canceling booking
                if (selectedSlot != null) {
                    new AlertDialog.Builder(SlotSelectionActivity.this)
                        .setTitle(R.string.discard_booking)
                        .setMessage(R.string.confirm_discard_booking)
                        .setPositiveButton(R.string.discard, (dialog, which) -> finish())
                        .setNegativeButton(R.string.cancel, null)
                        .show();
                } else {
                    // No slot selected yet, allow back without confirmation
                    finish();
                }
            }
        });
    }

    private void onConfirmBookingClick() {
        if (selectedSlot == null) {
            Toast.makeText(this, R.string.select_slot_first, Toast.LENGTH_SHORT).show();
            return;
        }

        confirmButton.setEnabled(false);

        long userId = SessionManager.getInstance(this).getUserId();
        BookingEntity booking = new BookingEntity(
                0,
                userId,
                barbershopId,
                serviceId,
                selectedSlot.getStartTime(),
                "PENDING",
                System.currentTimeMillis()
        );

        bookingViewModel.createBooking(booking);
    }
}
