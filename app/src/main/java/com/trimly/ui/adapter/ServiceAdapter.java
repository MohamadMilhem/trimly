package com.trimly.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.trimly.R;
import com.trimly.data.local.entity.ServiceEntity;

import java.util.Locale;
import java.util.Objects;

public class ServiceAdapter extends ListAdapter<ServiceEntity, ServiceAdapter.ViewHolder> {
    
    private final OnServiceClickListener clickListener;
    private final OnServiceDeleteListener deleteListener;
    
    public interface OnServiceClickListener {
        void onServiceClick(ServiceEntity service);
    }
    
    public interface OnServiceDeleteListener {
        void onServiceDelete(ServiceEntity service);
    }
    
    public ServiceAdapter(OnServiceClickListener clickListener, OnServiceDeleteListener deleteListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
    }
    
    private static final DiffUtil.ItemCallback<ServiceEntity> DIFF_CALLBACK = 
        new DiffUtil.ItemCallback<ServiceEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull ServiceEntity oldItem, @NonNull ServiceEntity newItem) {
                return oldItem.getId() == newItem.getId();
            }
            
            @Override
            public boolean areContentsTheSame(@NonNull ServiceEntity oldItem, @NonNull ServiceEntity newItem) {
                return Objects.equals(oldItem.getName(), newItem.getName()) &&
                       Objects.equals(oldItem.getDescription(), newItem.getDescription()) &&
                       oldItem.getPrice() == newItem.getPrice() &&
                       oldItem.getDurationMinutes() == newItem.getDurationMinutes();
            }
        };
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_service, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), clickListener, deleteListener);
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameTextView;
        private final TextView descriptionTextView;
        private final TextView priceTextView;
        private final TextView durationTextView;
        private final ImageButton deleteButton;
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.service_name);
            descriptionTextView = itemView.findViewById(R.id.service_description);
            priceTextView = itemView.findViewById(R.id.service_price);
            durationTextView = itemView.findViewById(R.id.service_duration);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
        
        void bind(ServiceEntity service, OnServiceClickListener clickListener, OnServiceDeleteListener deleteListener) {
            nameTextView.setText(service.getName());
            descriptionTextView.setText(service.getDescription());
            priceTextView.setText(String.format(Locale.getDefault(), "$%.2f", service.getPrice()));
            durationTextView.setText(String.format(Locale.getDefault(), "%d min", service.getDurationMinutes()));
            
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onServiceClick(service);
                }
            });
            
            deleteButton.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onServiceDelete(service);
                }
            });
        }
    }
}
