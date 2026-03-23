package com.trimly.ui.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.trimly.R;
import com.trimly.data.local.entity.ServiceEntity;
import com.trimly.data.repository.ServiceRepository;
import com.trimly.ui.adapter.ServiceAdapter;

public class ServiceSelectionDialog extends BottomSheetDialogFragment {

    private static final String ARG_BARBERSHOP_ID = "barbershop_id";

    private long barbershopId;
    private ServiceRepository serviceRepository;
    private ServiceAdapter serviceAdapter;
    private OnServiceSelectedListener listener;

    public interface OnServiceSelectedListener {
        void onServiceSelected(ServiceEntity service);
    }

    public static ServiceSelectionDialog newInstance(long barbershopId) {
        ServiceSelectionDialog dialog = new ServiceSelectionDialog();
        Bundle args = new Bundle();
        args.putLong(ARG_BARBERSHOP_ID, barbershopId);
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            barbershopId = getArguments().getLong(ARG_BARBERSHOP_ID, -1);
        }
        serviceRepository = new ServiceRepository(requireActivity().getApplication());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_service_selection, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_services);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        serviceAdapter = new ServiceAdapter(service -> {
            if (listener != null) {
                listener.onServiceSelected(service);
            }
            dismiss();
        }, null);

        recyclerView.setAdapter(serviceAdapter);

        loadServices();
    }

    private void loadServices() {
        if (barbershopId != -1) {
            serviceRepository.getServicesByBarbershopId(barbershopId).observe(getViewLifecycleOwner(), services -> {
                serviceAdapter.submitList(services);
            });
        }
    }

    public void setOnServiceSelectedListener(OnServiceSelectedListener listener) {
        this.listener = listener;
    }
}
