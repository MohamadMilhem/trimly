package com.trimly.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.trimly.R;
import com.trimly.data.repository.BarbershopRepository;
import com.trimly.ui.adapter.BarbershopAdapter;
import com.trimly.util.SessionManager;

/**
 * Activity for barbershop owners to manage their owned barbershops.
 * 
 * <p>Only accessible to users with "BARBER_OWNER" role. Displays a list of all
 * barbershops owned by the current user with options to view, edit, or delete them.</p>
 */
public class ManageBarbershopActivity extends AppCompatActivity {

    private BarbershopRepository barbershopRepository;
    private BarbershopAdapter adapter;
    private RecyclerView barbershopRecyclerView;
    private TextView emptyStateTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Role check - must be FIRST in onCreate
        SessionManager sessionManager = SessionManager.getInstance(this);
        if (!"BARBER_OWNER".equals(sessionManager.getRole())) {
            Toast.makeText(this, R.string.error_not_owner, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_manage_barbershop);

        setupToolbar();
        initViews();
        setupRecyclerView();
        loadBarbershops(sessionManager);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.manage_barbershops);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void initViews() {
        barbershopRecyclerView = findViewById(R.id.barbershopRecyclerView);
        emptyStateTextView = findViewById(R.id.emptyStateTextView);

        FloatingActionButton fab = findViewById(R.id.fabAddBarbershop);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditBarbershopActivity.class);
            intent.putExtra(AddEditBarbershopActivity.EXTRA_BARBERSHOP_ID, -1L);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        adapter = new BarbershopAdapter(barbershop -> {
            showBarbershopActionsDialog(barbershop);
        });
        barbershopRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        barbershopRecyclerView.setAdapter(adapter);
    }

    private void showBarbershopActionsDialog(com.trimly.data.local.entity.BarbershopEntity barbershop) {
        String[] options = {
            getString(R.string.action_edit_barbershop),
            getString(R.string.action_manage_services),
            getString(R.string.action_manage_availability)
        };

        new AlertDialog.Builder(this)
            .setTitle(getString(R.string.barbershop_actions_title, barbershop.getName()))
            .setItems(options, (dialog, which) -> {
                switch (which) {
                    case 0: // Edit Barbershop
                        Intent editIntent = new Intent(this, AddEditBarbershopActivity.class);
                        editIntent.putExtra(AddEditBarbershopActivity.EXTRA_BARBERSHOP_ID, barbershop.getId());
                        startActivity(editIntent);
                        break;
                    case 1: // Manage Services
                        Intent servicesIntent = new Intent(this, ManageServicesActivity.class);
                        servicesIntent.putExtra(ManageServicesActivity.EXTRA_BARBERSHOP_ID, barbershop.getId());
                        startActivity(servicesIntent);
                        break;
                    case 2: // Manage Availability
                        Intent availabilityIntent = new Intent(this, ManageAvailabilityActivity.class);
                        availabilityIntent.putExtra(ManageAvailabilityActivity.EXTRA_BARBERSHOP_ID, barbershop.getId());
                        startActivity(availabilityIntent);
                        break;
                }
            })
            .show();
    }

    private void loadBarbershops(SessionManager sessionManager) {
        barbershopRepository = new BarbershopRepository(getApplication());
        long ownerId = sessionManager.getUserId();

        barbershopRepository.getByOwnerId(ownerId).observe(this, barbershops -> {
            if (barbershops == null || barbershops.isEmpty()) {
                emptyStateTextView.setVisibility(View.VISIBLE);
                barbershopRecyclerView.setVisibility(View.GONE);
            } else {
                emptyStateTextView.setVisibility(View.GONE);
                barbershopRecyclerView.setVisibility(View.VISIBLE);
                adapter.submitList(barbershops);
            }
        });
    }
}
