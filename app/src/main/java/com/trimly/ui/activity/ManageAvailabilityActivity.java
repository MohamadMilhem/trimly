package com.trimly.ui.activity;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.trimly.R;
import com.trimly.data.local.entity.AvailabilitySlotEntity;
import com.trimly.data.repository.AvailabilitySlotRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Activity for managing availability time slots for a barbershop.
 * 
 * <p>Allows barber owners to define their availability by creating time slots
 * for specific dates. Displays all slots for the selected date with options to
 * add new slots or delete existing ones.</p>
 * 
 * <p>Intent extras:
 * - EXTRA_BARBERSHOP_ID (long, required): The ID of the barbershop to manage availability for.
 * </p>
 * 
 * <p>Navigation:
 * - Toolbar back button: Finishes activity and returns to previous screen
 * </p>
 * 
 * <p>Data loading: Uses AvailabilitySlotRepository to observe LiveData of all slots
 * for the barbershop. Slots are filtered by the selected date in-memory.
 * Repository operations (insert/delete) are async (no callbacks needed).</p>
 */
public class ManageAvailabilityActivity extends AppCompatActivity {
    
    public static final String EXTRA_BARBERSHOP_ID = "extra_barbershop_id";
    
    private AvailabilitySlotRepository repository;
    private long barbershopId = -1L;
    
    // UI Components
    private DatePicker datePicker;
    private Button startTimeButton;
    private Button endTimeButton;
    private MaterialButton addSlotButton;
    private RecyclerView slotsRecyclerView;
    private TextView emptyStateTextView;
    
    // Time selection state
    private Calendar selectedStartTime;
    private Calendar selectedEndTime;
    private SimpleDateFormat timeFormat;
    
    // Adapter (will be created in Part 3)
    // private AvailabilitySlotAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        barbershopId = getIntent().getLongExtra(EXTRA_BARBERSHOP_ID, -1L);
        if (barbershopId == -1L) {
            Toast.makeText(this, "Invalid barbershop", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        setContentView(R.layout.activity_manage_availability);
        
        timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        selectedStartTime = Calendar.getInstance();
        selectedEndTime = Calendar.getInstance();
        
        setupToolbar();
        initViews();
        setupRecyclerView();
        loadSlots();
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.manage_availability);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void initViews() {
        datePicker = findViewById(R.id.datePicker);
        startTimeButton = findViewById(R.id.startTimeButton);
        endTimeButton = findViewById(R.id.endTimeButton);
        addSlotButton = findViewById(R.id.addSlotButton);
        slotsRecyclerView = findViewById(R.id.slotsRecyclerView);
        emptyStateTextView = findViewById(R.id.emptyStateTextView);
        
        // Set up DatePicker listener to reload slots when date changes
        datePicker.setOnDateChangedListener((view, year, monthOfYear, dayOfMonth) -> {
            loadSlots();
        });
        
        // Set up time button listeners
        startTimeButton.setOnClickListener(v -> showStartTimePickerDialog());
        endTimeButton.setOnClickListener(v -> showEndTimePickerDialog());
        
        // Set up add slot button
        addSlotButton.setOnClickListener(v -> addSlot());
        
        // Initialize time display
        updateTimeButtonDisplays();
    }
    
    private void setupRecyclerView() {
        slotsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Adapter will be set in loadSlots() after it's created in Part 3
    }
    
    private void loadSlots() {
        repository = new AvailabilitySlotRepository(getApplication());
        
        repository.getByBarbershopId(barbershopId).observe(this, allSlots -> {
            List<AvailabilitySlotEntity> filteredSlots = filterSlotsByDate(allSlots);
            
            if (filteredSlots == null || filteredSlots.isEmpty()) {
                emptyStateTextView.setVisibility(View.VISIBLE);
                slotsRecyclerView.setVisibility(View.GONE);
            } else {
                emptyStateTextView.setVisibility(View.GONE);
                slotsRecyclerView.setVisibility(View.VISIBLE);
                // TODO: Part 3 will create AvailabilitySlotAdapter
                // adapter.submitList(filteredSlots);
            }
        });
    }
    
    /**
     * Filters availability slots by the currently selected date.
     * 
     * <p>Compares the slot's startTime timestamp against the selected date
     * (ignoring time component). A slot matches if its startTime falls within
     * the selected date's 24-hour window (00:00:00 to 23:59:59).</p>
     * 
     * @param allSlots List of all availability slots for the barbershop
     * @return Filtered list of slots for the selected date, or empty list if none match
     */
    private List<AvailabilitySlotEntity> filterSlotsByDate(List<AvailabilitySlotEntity> allSlots) {
        if (allSlots == null || allSlots.isEmpty()) {
            return new ArrayList<>();
        }
        
        int year = datePicker.getYear();
        int month = datePicker.getMonth();
        int day = datePicker.getDayOfMonth();
        
        Calendar selectedDate = Calendar.getInstance();
        selectedDate.set(year, month, day, 0, 0, 0);
        selectedDate.set(Calendar.MILLISECOND, 0);
        long dayStart = selectedDate.getTimeInMillis();
        
        selectedDate.set(Calendar.HOUR_OF_DAY, 23);
        selectedDate.set(Calendar.MINUTE, 59);
        selectedDate.set(Calendar.SECOND, 59);
        long dayEnd = selectedDate.getTimeInMillis();
        
        List<AvailabilitySlotEntity> filtered = new ArrayList<>();
        for (AvailabilitySlotEntity slot : allSlots) {
            if (slot.getStartTime() >= dayStart && slot.getStartTime() <= dayEnd) {
                filtered.add(slot);
            }
        }
        return filtered;
    }
    
    private void showStartTimePickerDialog() {
        int hour = selectedStartTime.get(Calendar.HOUR_OF_DAY);
        int minute = selectedStartTime.get(Calendar.MINUTE);
        
        TimePickerDialog dialog = new TimePickerDialog(this, 
            (view, hourOfDay, minuteOfHour) -> {
                selectedStartTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedStartTime.set(Calendar.MINUTE, minuteOfHour);
                selectedStartTime.set(Calendar.SECOND, 0);
                updateTimeButtonDisplays();
            }, hour, minute, true);
        dialog.show();
    }
    
    private void showEndTimePickerDialog() {
        int hour = selectedEndTime.get(Calendar.HOUR_OF_DAY);
        int minute = selectedEndTime.get(Calendar.MINUTE);
        
        TimePickerDialog dialog = new TimePickerDialog(this, 
            (view, hourOfDay, minuteOfHour) -> {
                selectedEndTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedEndTime.set(Calendar.MINUTE, minuteOfHour);
                selectedEndTime.set(Calendar.SECOND, 0);
                updateTimeButtonDisplays();
            }, hour, minute, true);
        dialog.show();
    }
    
    private void updateTimeButtonDisplays() {
        String startTimeText = timeFormat.format(selectedStartTime.getTime());
        String endTimeText = timeFormat.format(selectedEndTime.getTime());
        
        startTimeButton.setText(startTimeText);
        endTimeButton.setText(endTimeText);
    }
    
    private void addSlot() {
        // Validate that end time is after start time
        if (selectedEndTime.getTimeInMillis() <= selectedStartTime.getTimeInMillis()) {
            Toast.makeText(this, R.string.error_invalid_time_range, Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Combine selected date with selected times
        int year = datePicker.getYear();
        int month = datePicker.getMonth();
        int day = datePicker.getDayOfMonth();
        
        Calendar startDateTime = Calendar.getInstance();
        startDateTime.set(year, month, day,
            selectedStartTime.get(Calendar.HOUR_OF_DAY),
            selectedStartTime.get(Calendar.MINUTE), 0);
        startDateTime.set(Calendar.MILLISECOND, 0);
        
        Calendar endDateTime = Calendar.getInstance();
        endDateTime.set(year, month, day,
            selectedEndTime.get(Calendar.HOUR_OF_DAY),
            selectedEndTime.get(Calendar.MINUTE), 0);
        endDateTime.set(Calendar.MILLISECOND, 0);
        
        long startTime = startDateTime.getTimeInMillis();
        long endTime = endDateTime.getTimeInMillis();
        
        // Create and insert new availability slot
        AvailabilitySlotEntity slot = new AvailabilitySlotEntity(0, barbershopId, startTime, endTime, false);
        repository.insert(slot);
        
        Toast.makeText(this, R.string.slot_added_success, Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Deletes an availability slot via repository with confirmation dialog.
     * 
     * @param slot The availability slot to delete
     */
    private void deleteSlot(AvailabilitySlotEntity slot) {
        new AlertDialog.Builder(this)
            .setTitle(R.string.delete_slot_confirm_title)
            .setMessage(R.string.delete_slot_confirm_message)
            .setPositiveButton(R.string.delete, (dialog, which) -> {
                repository.delete(slot);
                Toast.makeText(this, "Slot deleted", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }
}
