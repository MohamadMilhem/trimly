package com.trimly.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.trimly.R;
import com.trimly.data.local.entity.ServiceEntity;

public class ServiceAdapter extends ListAdapter<ServiceEntity, ServiceAdapter.ViewHolder> {

    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onServiceClick(ServiceEntity service);
    }

    public ServiceAdapter(OnItemClickListener listener) {
        super(new DiffUtil.ItemCallback<ServiceEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull ServiceEntity oldItem, @NonNull ServiceEntity newItem) {
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull ServiceEntity oldItem, @NonNull ServiceEntity newItem) {
                return oldItem.getName().equals(newItem.getName()) &&
                       oldItem.getPrice() == newItem.getPrice() &&
                       oldItem.getDurationMinutes() == newItem.getDurationMinutes();
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameText;
        private final TextView durationText;
        private final TextView priceText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.text_service_name);
            durationText = itemView.findViewById(R.id.text_service_duration);
            priceText = itemView.findViewById(R.id.text_service_price);
        }

        void bind(ServiceEntity service, OnItemClickListener listener) {
            nameText.setText(service.getName());
            
            String duration = itemView.getContext().getString(
                    R.string.duration_format, service.getDurationMinutes());
            durationText.setText(duration);
            
            String price = itemView.getContext().getString(
                    R.string.price_format, service.getPrice());
            priceText.setText(price);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onServiceClick(service);
                }
            });
        }
    }
}
