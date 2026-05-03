package com.trimly.ui.adapter;

import android.util.TypedValue;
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
import com.trimly.data.local.entity.AvailabilitySlotEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AvailabilitySlotAdapter extends ListAdapter<AvailabilitySlotEntity, AvailabilitySlotAdapter.ViewHolder> {
    
    private final OnSlotClickListener clickListener;
    private final OnSlotDeleteListener deleteListener;
    
    public interface OnSlotClickListener {
        void onSlotClick(AvailabilitySlotEntity slot);
    }
    
    public interface OnSlotDeleteListener {
        void onSlotDelete(AvailabilitySlotEntity slot);
    }
    
    public AvailabilitySlotAdapter(OnSlotClickListener clickListener, OnSlotDeleteListener deleteListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
    }
    
    private static final DiffUtil.ItemCallback<AvailabilitySlotEntity> DIFF_CALLBACK = 
        new DiffUtil.ItemCallback<AvailabilitySlotEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull AvailabilitySlotEntity oldItem, @NonNull AvailabilitySlotEntity newItem) {
                return oldItem.getId() == newItem.getId();
            }
            
            @Override
            public boolean areContentsTheSame(@NonNull AvailabilitySlotEntity oldItem, @NonNull AvailabilitySlotEntity newItem) {
                return oldItem.getStartTime() == newItem.getStartTime() &&
                       oldItem.getEndTime() == newItem.getEndTime() &&
                       oldItem.isBooked() == newItem.isBooked();
            }
        };
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_availability_slot, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), clickListener, deleteListener);
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView dateTextView;
        private final TextView timeRangeTextView;
        private final TextView statusTextView;
        private final ImageButton deleteButton;
        private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            dateTextView = itemView.findViewById(R.id.slot_date);
            timeRangeTextView = itemView.findViewById(R.id.slot_time_range);
            statusTextView = itemView.findViewById(R.id.slot_status);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
        
        void bind(AvailabilitySlotEntity slot, OnSlotClickListener clickListener, OnSlotDeleteListener deleteListener) {
            Date startDate = new Date(slot.getStartTime());
            Date endDate = new Date(slot.getEndTime());
            long durationMinutes = (slot.getEndTime() - slot.getStartTime()) / (60L * 1000L);
            
            dateTextView.setText(dateFormat.format(startDate));
            timeRangeTextView.setText(itemView.getContext().getString(
                R.string.slot_time_range_with_duration,
                timeFormat.format(startDate),
                timeFormat.format(endDate),
                durationMinutes
            ));
            
            String status = slot.isBooked() ? "Booked" : "Available";
            statusTextView.setText(status);
            
            // Set status color
            int colorAttr = slot.isBooked() ? com.google.android.material.R.attr.colorError : com.google.android.material.R.attr.colorPrimary;
            TypedValue typedValue = new TypedValue();
            itemView.getContext().getTheme().resolveAttribute(colorAttr, typedValue, true);
            statusTextView.setTextColor(typedValue.data);
            
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onSlotClick(slot);
                }
            });
            
            deleteButton.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onSlotDelete(slot);
                }
            });
        }
    }
}
