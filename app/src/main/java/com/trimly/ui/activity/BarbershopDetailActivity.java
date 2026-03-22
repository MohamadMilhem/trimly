package com.trimly.ui.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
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

public class BarbershopDetailActivity extends AppCompatActivity {

    public static final String EXTRA_BARBERSHOP_ID = "barbershop_id";

    private BarbershopRepository barbershopRepository;
    private ServiceRepository serviceRepository;
    private ServiceAdapter serviceAdapter;

    private TextView nameText;
    private TextView descriptionText;
    private TextView ratingText;
    private TextView locationText;
    private TextView phoneText;
    private Button bookNowButton;
    private RecyclerView recyclerView;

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

        barbershopRepository = new BarbershopRepository(getApplication());
        serviceRepository = new ServiceRepository(getApplication());

        loadData(barbershopId);
    }

    private void initViews(long barbershopId) {
        nameText = findViewById(R.id.text_barbershop_name);
        descriptionText = findViewById(R.id.text_barbershop_description);
        ratingText = findViewById(R.id.text_rating);
        locationText = findViewById(R.id.text_location);
        phoneText = findViewById(R.id.text_phone);
        bookNowButton = findViewById(R.id.button_book_now);
        recyclerView = findViewById(R.id.recycler_view_services);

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
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(serviceAdapter);
    }

    private void loadData(long barbershopId) {
        barbershopRepository.getBarbershopById(barbershopId).observe(this, barbershop -> {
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
