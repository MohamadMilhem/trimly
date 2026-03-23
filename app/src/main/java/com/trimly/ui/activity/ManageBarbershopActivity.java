package com.trimly.ui.activity;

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
            Toast.makeText(this, "Add barbershop - coming in T9.2", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupRecyclerView() {
        adapter = new BarbershopAdapter(barbershop -> {
            // TODO: T9.1 - Navigate to edit/view detail screen
            Toast.makeText(this, "Edit " + barbershop.getName() + " - coming soon", Toast.LENGTH_SHORT).show();
        });
        barbershopRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        barbershopRecyclerView.setAdapter(adapter);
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
