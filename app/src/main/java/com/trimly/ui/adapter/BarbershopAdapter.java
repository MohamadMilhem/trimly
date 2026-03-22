package com.trimly.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.trimly.R;
import com.trimly.data.local.entity.BarbershopEntity;

import java.util.Locale;
import java.util.Objects;

public class BarbershopAdapter extends ListAdapter<BarbershopEntity, BarbershopAdapter.ViewHolder> {
    
    private final OnItemClickListener listener;
    
    public interface OnItemClickListener {
        void onBarbershopClick(BarbershopEntity barbershop);
    }
    
    public BarbershopAdapter(OnItemClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }
    
    private static final DiffUtil.ItemCallback<BarbershopEntity> DIFF_CALLBACK = 
        new DiffUtil.ItemCallback<BarbershopEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull BarbershopEntity oldItem, @NonNull BarbershopEntity newItem) {
                return oldItem.getId() == newItem.getId();
            }
            
            @Override
            public boolean areContentsTheSame(@NonNull BarbershopEntity oldItem, @NonNull BarbershopEntity newItem) {
                return Objects.equals(oldItem.getName(), newItem.getName()) &&
                       oldItem.getRating() == newItem.getRating() &&
                       Objects.equals(oldItem.getLocation(), newItem.getLocation()) &&
                       Objects.equals(oldItem.getImageUrl(), newItem.getImageUrl());
            }
        };
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_barbershop, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;
        private final TextView nameTextView;
        private final TextView ratingTextView;
        private final TextView locationTextView;
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.barbershop_image);
            nameTextView = itemView.findViewById(R.id.barbershop_name);
            ratingTextView = itemView.findViewById(R.id.barbershop_rating);
            locationTextView = itemView.findViewById(R.id.barbershop_location);
        }
        
        void bind(BarbershopEntity barbershop, OnItemClickListener listener) {
            nameTextView.setText(barbershop.getName());
            ratingTextView.setText(String.format(Locale.getDefault(), "%.1f ★", barbershop.getRating()));
            locationTextView.setText(barbershop.getLocation());
            
            Glide.with(itemView.getContext())
                .load(barbershop.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery) 
                .error(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(imageView);
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBarbershopClick(barbershop);
                }
            });
        }
    }
}