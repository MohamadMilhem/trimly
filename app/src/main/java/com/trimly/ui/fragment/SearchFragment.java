package com.trimly.ui.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import com.google.android.material.chip.Chip;
import com.trimly.R;
import com.trimly.ui.activity.BarbershopDetailActivity;
import com.trimly.ui.adapter.BarbershopAdapter;
import com.trimly.viewmodel.SearchViewModel;
import com.trimly.viewmodel.SearchViewModelFactory;

public class SearchFragment extends Fragment {

    private SearchViewModel viewModel;
    private BarbershopAdapter adapter;
    private Handler searchHandler;
    private Runnable searchRunnable;

    private RecyclerView recyclerView;
    private TextView emptyTextView;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel with factory
        SearchViewModelFactory factory = new SearchViewModelFactory(requireActivity().getApplication());
        viewModel = new ViewModelProvider(this, factory).get(SearchViewModel.class);

        searchHandler = new Handler(Looper.getMainLooper());

        // Views
        SearchView searchView = view.findViewById(R.id.search_view);
        Chip chip4Plus = view.findViewById(R.id.chip_4_plus);
        Chip chip45Plus = view.findViewById(R.id.chip_45_plus);
        recyclerView = view.findViewById(R.id.recycler_view_search_results);
        emptyTextView = view.findViewById(R.id.text_view_empty_state);
        progressBar = view.findViewById(R.id.progress_bar_search);

        // Setup RecyclerView
        adapter = new BarbershopAdapter(barbershop -> {
            Intent intent = new Intent(requireContext(), BarbershopDetailActivity.class);
            intent.putExtra(BarbershopDetailActivity.EXTRA_BARBERSHOP_ID, barbershop.getId());
            startActivity(intent);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Observe ViewModel
        viewModel.getSearchResults().observe(getViewLifecycleOwner(), results -> {
            progressBar.setVisibility(View.GONE);
            if (results == null || results.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyTextView.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyTextView.setVisibility(View.GONE);
            }
            adapter.submitList(results);
        });

        // Setup SearchView
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                progressBar.setVisibility(View.VISIBLE);
                searchRunnable = () -> viewModel.search(newText);
                searchHandler.postDelayed(searchRunnable, 300);
                return true;
            }

            @Override
            public boolean onQueryTextSubmit(String query) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                progressBar.setVisibility(View.VISIBLE);
                viewModel.search(query);
                return true;
            }
        });

        // Setup Chips
        chip4Plus.setOnClickListener(v -> {
            if (chip4Plus.isChecked()) {
                chip45Plus.setChecked(false);
                viewModel.filterByRating(4.0f);
            } else {
                viewModel.resetFilters();
            }
        });

        chip45Plus.setOnClickListener(v -> {
            if (chip45Plus.isChecked()) {
                chip4Plus.setChecked(false);
                viewModel.filterByRating(4.5f);
            } else {
                viewModel.resetFilters();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (searchHandler != null) {
            searchHandler.removeCallbacksAndMessages(null);
        }
    }
}
