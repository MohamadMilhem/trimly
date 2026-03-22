package com.trimly.ui.adapter;

import android.content.Context;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.trimly.R;
import com.trimly.data.local.entity.AvailabilitySlotEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SlotAdapter extends ListAdapter<AvailabilitySlotEntity, SlotAdapter.ViewHolder> {

    private final SlotClickListener listener;
    private AvailabilitySlotEntity selectedSlot = null;
    private final SimpleDateFormat timeFormat;

    public interface SlotClickListener {
        void onSlotClicked(AvailabilitySlotEntity slot);
    }

    public SlotAdapter(SlotClickListener listener) {
        super(new DiffUtil.ItemCallback<AvailabilitySlotEntity>() {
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
        });
        this.listener = listener;
        this.timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    }

    public void setSelectedSlot(AvailabilitySlotEntity slot) {
        AvailabilitySlotEntity oldSelectedSlot = this.selectedSlot;
        this.selectedSlot = slot;
        
        if (oldSelectedSlot != null) {
            int index = getCurrentList().indexOf(oldSelectedSlot);
            if (index != -1) {
                notifyItemChanged(index);
            }
        }
        if (this.selectedSlot != null) {
            int index = getCurrentList().indexOf(this.selectedSlot);
            if (index != -1) {
                notifyItemChanged(index);
            }
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_time_slot, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AvailabilitySlotEntity slot = getItem(position);
        boolean isSelected = selectedSlot != null && selectedSlot.getId() == slot.getId();
        holder.bind(slot, listener, timeFormat, isSelected);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final MaterialButton btnTimeSlot;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            btnTimeSlot = itemView.findViewById(R.id.btn_time_slot);
        }

        void bind(AvailabilitySlotEntity slot, SlotClickListener listener, SimpleDateFormat timeFormat, boolean isSelected) {
            btnTimeSlot.setText(timeFormat.format(new Date(slot.getStartTime())));

            Context context = itemView.getContext();

            TypedValue typedValue = new TypedValue();
            context.getTheme().resolveAttribute(com.google.android.material.R.attr.colorPrimary, typedValue, true);
            int colorPrimary = typedValue.data;

            context.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnPrimary, typedValue, true);
            int colorOnPrimary = typedValue.data;

            context.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurface, typedValue, true);
            int colorOnSurface = typedValue.data;

            if (slot.isBooked()) {
                btnTimeSlot.setEnabled(false);
                btnTimeSlot.setAlpha(0.5f);
                btnTimeSlot.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
                btnTimeSlot.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
                btnTimeSlot.setStrokeWidth(1);
            } else {
                btnTimeSlot.setEnabled(true);
                btnTimeSlot.setAlpha(1.0f);
                
                if (isSelected) {
                    btnTimeSlot.setBackgroundColor(colorPrimary);
                    btnTimeSlot.setTextColor(colorOnPrimary);
                    btnTimeSlot.setStrokeWidth(0);
                } else {
                    btnTimeSlot.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
                    btnTimeSlot.setTextColor(colorOnSurface);
                    btnTimeSlot.setStrokeWidth(1);
                }
            }

            btnTimeSlot.setOnClickListener(v -> {
                if (listener != null && !slot.isBooked()) {
                    listener.onSlotClicked(slot);
                }
            });
        }
    }
}