package com.trimly.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.trimly.R;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.data.local.entity.ScheduleOverrideEntity;
import com.trimly.data.repository.BarbershopRepository;
import com.trimly.data.repository.ScheduleOverrideRepository;
import com.trimly.ui.adapter.ScheduleOverrideAdapter;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Activity for managing schedule overrides for a barbershop.
 *
 * <p>Displays the barbershop's default schedule (open/close times, slot duration,
 * weekly days off) and allows the owner to add date-specific overrides:
 * <ul>
 *   <li>Add a day off (close for a specific date)</li>
 *   <li>Customize hours (different open/close times for a specific date)</li>
 *   <li>Navigate to edit default schedule settings</li>
 * </ul>
 *
 * <p>Intent extras:
 * - EXTRA_BARBERSHOP_ID (long, required): The ID of the barbershop to manage.
 * </p>
 */
public class ManageAvailabilityActivity extends AppCompatActivity {

    public static final String EXTRA_BARBERSHOP_ID = "extra_barbershop_id";

    private BarbershopRepository barbershopRepository;
    private ScheduleOverrideRepository overrideRepository;
    private long barbershopId = -1L;

    // Default schedule summary views
    private TextView scheduleHoursText;
    private TextView slotDurationText;
    private TextView daysOffText;

    // Action buttons
    private MaterialButton addDayOffButton;
    private MaterialButton customizeHoursButton;
    private MaterialButton editDefaultsButton;

    // Overrides list
    private RecyclerView overridesRecyclerView;
    private TextView emptyStateTextView;
    private ScheduleOverrideAdapter adapter;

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

        barbershopRepository = new BarbershopRepository(getApplication());
        overrideRepository = new ScheduleOverrideRepository(getApplication());

        setupToolbar();
        initViews();
        setupRecyclerView();
        observeBarbershop();
        observeOverrides();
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
        scheduleHoursText = findViewById(R.id.scheduleHoursText);
        slotDurationText = findViewById(R.id.slotDurationText);
        daysOffText = findViewById(R.id.daysOffText);
        addDayOffButton = findViewById(R.id.addDayOffButton);
        customizeHoursButton = findViewById(R.id.customizeHoursButton);
        editDefaultsButton = findViewById(R.id.editDefaultsButton);
        overridesRecyclerView = findViewById(R.id.overridesRecyclerView);
        emptyStateTextView = findViewById(R.id.emptyStateTextView);

        addDayOffButton.setOnClickListener(v -> showDatePickerForDayOff());
        customizeHoursButton.setOnClickListener(v -> showDatePickerForCustomHours());
        editDefaultsButton.setOnClickListener(v -> navigateToEditDefaults());
    }

    private void setupRecyclerView() {
        overridesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ScheduleOverrideAdapter(this::confirmDeleteOverride);
        overridesRecyclerView.setAdapter(adapter);
    }

    /**
     * Observes the barbershop entity to display the default schedule summary.
     * Updates whenever the barbershop data changes (e.g., after editing defaults).
     */
    private void observeBarbershop() {
        barbershopRepository.getBarbershopById(barbershopId).observe(this, barbershop -> {
            if (barbershop != null) {
                updateScheduleSummary(barbershop);
            }
        });
    }

    private void updateScheduleSummary(BarbershopEntity barbershop) {
        String open = barbershop.getDefaultOpenTime() != null ? barbershop.getDefaultOpenTime() : "09:00";
        String close = barbershop.getDefaultCloseTime() != null ? barbershop.getDefaultCloseTime() : "18:00";
        int slotMins = barbershop.getSlotDurationMinutes();
        String daysOff = barbershop.getWeeklyDaysOff();

        scheduleHoursText.setText(getString(R.string.schedule_open_close_format, open, close));
        slotDurationText.setText(getString(R.string.slot_duration_format, slotMins));
        daysOffText.setText(getString(R.string.days_off_label, formatDaysOff(daysOff)));
    }

    /**
     * Converts comma-separated Calendar.DAY_OF_WEEK values to readable day names.
     * E.g., "6,7" → "Fri, Sat"
     */
    private String formatDaysOff(String daysOff) {
        if (daysOff == null || daysOff.isEmpty()) {
            return getString(R.string.no_days_off);
        }

        String[] dayNumbers = daysOff.split(",");
        StringBuilder sb = new StringBuilder();
        for (String num : dayNumbers) {
            if (sb.length() > 0) sb.append(", ");
            switch (num.trim()) {
                case "1": sb.append(getString(R.string.day_sunday)); break;
                case "2": sb.append(getString(R.string.day_monday)); break;
                case "3": sb.append(getString(R.string.day_tuesday)); break;
                case "4": sb.append(getString(R.string.day_wednesday)); break;
                case "5": sb.append(getString(R.string.day_thursday)); break;
                case "6": sb.append(getString(R.string.day_friday)); break;
                case "7": sb.append(getString(R.string.day_saturday)); break;
            }
        }
        return sb.length() > 0 ? sb.toString() : getString(R.string.no_days_off);
    }

    /**
     * Observes all overrides for this barbershop and updates the RecyclerView.
     */
    private void observeOverrides() {
        overrideRepository.getByBarbershopId(barbershopId).observe(this, overrides -> {
            if (overrides == null || overrides.isEmpty()) {
                emptyStateTextView.setVisibility(View.VISIBLE);
                overridesRecyclerView.setVisibility(View.GONE);
            } else {
                emptyStateTextView.setVisibility(View.GONE);
                overridesRecyclerView.setVisibility(View.VISIBLE);
                adapter.submitList(overrides);
            }
        });
    }

    // ---- Add Day Off Flow ----

    private void showDatePickerForDayOff() {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.select_override_date))
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            String dateStr = formatDateFromUtcMillis(selection);
            ScheduleOverrideEntity override = new ScheduleOverrideEntity(
                0, barbershopId, dateStr, "DAY_OFF", null, null, null);
            overrideRepository.insert(override);
            Toast.makeText(this, R.string.override_added, Toast.LENGTH_SHORT).show();
        });

        datePicker.show(getSupportFragmentManager(), "day_off_date_picker");
    }

    // ---- Customize Hours Flow ----

    private void showDatePickerForCustomHours() {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.select_override_date))
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            String dateStr = formatDateFromUtcMillis(selection);
            showCustomHoursDialog(dateStr);
        });

        datePicker.show(getSupportFragmentManager(), "custom_hours_date_picker");
    }

    /**
     * Shows a dialog to pick custom open/close times for a specific date.
     */
    private void showCustomHoursDialog(String dateStr) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_custom_hours, null);
        MaterialButton openTimeBtn = dialogView.findViewById(R.id.dialogOpenTimeButton);
        MaterialButton closeTimeBtn = dialogView.findViewById(R.id.dialogCloseTimeButton);

        // Default to current barbershop defaults
        final String[] selectedOpen = {"09:00"};
        final String[] selectedClose = {"18:00"};

        // Try to use the barbershop's current defaults as initial values
        barbershopRepository.getBarbershopById(barbershopId).observe(this, barbershop -> {
            if (barbershop != null) {
                selectedOpen[0] = barbershop.getDefaultOpenTime() != null
                    ? barbershop.getDefaultOpenTime() : "09:00";
                selectedClose[0] = barbershop.getDefaultCloseTime() != null
                    ? barbershop.getDefaultCloseTime() : "18:00";
                openTimeBtn.setText(selectedOpen[0]);
                closeTimeBtn.setText(selectedClose[0]);
            }
        });

        openTimeBtn.setText(selectedOpen[0]);
        closeTimeBtn.setText(selectedClose[0]);

        openTimeBtn.setOnClickListener(v -> {
            String[] parts = selectedOpen[0].split(":");
            MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(Integer.parseInt(parts[0]))
                .setMinute(Integer.parseInt(parts[1]))
                .build();
            picker.addOnPositiveButtonClickListener(btn -> {
                selectedOpen[0] = String.format(Locale.US, "%02d:%02d",
                    picker.getHour(), picker.getMinute());
                openTimeBtn.setText(selectedOpen[0]);
            });
            picker.show(getSupportFragmentManager(), "open_time_picker");
        });

        closeTimeBtn.setOnClickListener(v -> {
            String[] parts = selectedClose[0].split(":");
            MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(Integer.parseInt(parts[0]))
                .setMinute(Integer.parseInt(parts[1]))
                .build();
            picker.addOnPositiveButtonClickListener(btn -> {
                selectedClose[0] = String.format(Locale.US, "%02d:%02d",
                    picker.getHour(), picker.getMinute());
                closeTimeBtn.setText(selectedClose[0]);
            });
            picker.show(getSupportFragmentManager(), "close_time_picker");
        });

        new AlertDialog.Builder(this)
            .setTitle(R.string.custom_hours_dialog_title)
            .setView(dialogView)
            .setPositiveButton(R.string.save, (dialog, which) -> {
                ScheduleOverrideEntity override = new ScheduleOverrideEntity(
                    0, barbershopId, dateStr, "CUSTOM_HOURS",
                    selectedOpen[0], selectedClose[0], null);
                overrideRepository.insert(override);
                Toast.makeText(this, R.string.override_added, Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    // ---- Delete Override ----

    private void confirmDeleteOverride(ScheduleOverrideEntity override) {
        new AlertDialog.Builder(this)
            .setTitle(R.string.delete_override_confirm_title)
            .setMessage(R.string.delete_override_confirm_message)
            .setPositiveButton(R.string.delete, (dialog, which) -> {
                overrideRepository.delete(override);
                Toast.makeText(this, R.string.override_deleted, Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    // ---- Edit Defaults ----

    private void navigateToEditDefaults() {
        Intent intent = new Intent(this, AddEditBarbershopActivity.class);
        intent.putExtra(AddEditBarbershopActivity.EXTRA_BARBERSHOP_ID, barbershopId);
        startActivity(intent);
    }

    // ---- Utility ----

    /**
     * Converts UTC millis from MaterialDatePicker selection to "yyyy-MM-dd" string.
     * MaterialDatePicker returns UTC midnight, so we format in UTC to avoid timezone shift.
     */
    private String formatDateFromUtcMillis(long utcMillis) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date(utcMillis));
    }
}
