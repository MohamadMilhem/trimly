package com.trimly.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.trimly.R;
import com.trimly.data.local.entity.ServiceEntity;
import com.trimly.data.repository.ServiceRepository;
import com.trimly.ui.adapter.ServiceAdapter;

/**
 * Activity for managing services within a barbershop.
 * 
 * <p>Displays a list of all services for a specific barbershop with options to
 * add new services, edit existing ones, or delete them.</p>
 * 
 * <p>Intent extras:
 * - EXTRA_BARBERSHOP_ID (long, required): The ID of the barbershop to manage services for.
 * </p>
 * 
 * <p>Navigation:
 * - FAB click: Opens AddEditServiceActivity in ADD mode (EXTRA_SERVICE_ID = -1L)
 * - Service item click: Opens AddEditServiceActivity in EDIT mode (EXTRA_SERVICE_ID = service ID)
 * - Toolbar back button: Finishes activity and returns to previous screen
 * </p>
 * 
 * <p>Data loading: Uses ServiceRepository to observe LiveData of services for the barbershop.
 * Repository operations (insert/update/delete) are async (no callbacks needed).</p>
 */
public class ManageServicesActivity extends AppCompatActivity {
    
    public static final String EXTRA_BARBERSHOP_ID = "extra_barbershop_id";
    
    private ServiceRepository serviceRepository;
    private ServiceAdapter adapter;
    private RecyclerView serviceRecyclerView;
    private TextView emptyStateTextView;
    private long barbershopId = -1L;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        barbershopId = getIntent().getLongExtra(EXTRA_BARBERSHOP_ID, -1L);
        if (barbershopId == -1L) {
            Toast.makeText(this, "Invalid barbershop", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        setContentView(R.layout.activity_manage_services);
        
        setupToolbar();
        initViews();
        setupRecyclerView();
        loadServices();
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.manage_services);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void initViews() {
        serviceRecyclerView = findViewById(R.id.serviceRecyclerView);
        emptyStateTextView = findViewById(R.id.emptyStateTextView);
        
        FloatingActionButton fab = findViewById(R.id.fabAddService);
        fab.setOnClickListener(v -> openAddEditServiceActivity(-1L));
    }
    
    private void setupRecyclerView() {
        adapter = new ServiceAdapter(
            service -> {
                openAddEditServiceActivity(service.getId());
            },
            service -> {
                deleteService(service);
            }
        );
        serviceRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        serviceRecyclerView.setAdapter(adapter);
    }
    
    private void loadServices() {
        serviceRepository = new ServiceRepository(getApplication());
        
        serviceRepository.getServicesByBarbershopId(barbershopId).observe(this, services -> {
            if (services == null || services.isEmpty()) {
                emptyStateTextView.setVisibility(View.VISIBLE);
                serviceRecyclerView.setVisibility(View.GONE);
            } else {
                emptyStateTextView.setVisibility(View.GONE);
                serviceRecyclerView.setVisibility(View.VISIBLE);
                adapter.submitList(services);
            }
        });
    }
    
    /**
     * Opens AddEditServiceActivity for adding (serviceId = -1L) or editing (serviceId > 0).
     * 
     * @param serviceId -1L for ADD mode, or service ID for EDIT mode
     */
    private void openAddEditServiceActivity(long serviceId) {
        Intent intent = new Intent(this, AddEditServiceActivity.class);
        intent.putExtra(AddEditServiceActivity.EXTRA_SERVICE_ID, serviceId);
        intent.putExtra(AddEditServiceActivity.EXTRA_BARBERSHOP_ID, barbershopId);
        startActivity(intent);
    }
    
    /**
     * Deletes a service via repository and shows confirmation Toast.
     * 
     * @param service The service to delete
     */
    private void deleteService(ServiceEntity service) {
        serviceRepository.delete(service);
        Toast.makeText(this, "Service deleted", Toast.LENGTH_SHORT).show();
    }
}
