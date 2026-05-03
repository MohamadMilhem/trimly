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
import com.trimly.data.local.entity.ScheduleOverrideEntity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScheduleOverrideAdapter extends ListAdapter<ScheduleOverrideEntity, ScheduleOverrideAdapter.ViewHolder> {

    public interface OnOverrideDeleteListener {
        void onDelete(ScheduleOverrideEntity override);
    }

    private final OnOverrideDeleteListener deleteListener;

    public ScheduleOverrideAdapter(OnOverrideDeleteListener deleteListener) {
        super(DIFF_CALLBACK);
        this.deleteListener = deleteListener;
    }

    private static final DiffUtil.ItemCallback<ScheduleOverrideEntity> DIFF_CALLBACK =
        new DiffUtil.ItemCallback<ScheduleOverrideEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull ScheduleOverrideEntity oldItem,
                                           @NonNull ScheduleOverrideEntity newItem) {
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull ScheduleOverrideEntity oldItem,
                                              @NonNull ScheduleOverrideEntity newItem) {
                return oldItem.getDate().equals(newItem.getDate())
                    && oldItem.getOverrideType().equals(newItem.getOverrideType())
                    && nullSafeEquals(oldItem.getCustomOpenTime(), newItem.getCustomOpenTime())
                    && nullSafeEquals(oldItem.getCustomCloseTime(), newItem.getCustomCloseTime());
            }

            private boolean nullSafeEquals(String a, String b) {
                if (a == null && b == null) return true;
                if (a == null || b == null) return false;
                return a.equals(b);
            }
        };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_schedule_override, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), deleteListener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView dateText;
        private final TextView detailText;
        private final ImageButton deleteButton;
        private final SimpleDateFormat storedFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        private final SimpleDateFormat displayFormat = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault());

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.overrideDateText);
            detailText = itemView.findViewById(R.id.overrideDetailText);
            deleteButton = itemView.findViewById(R.id.deleteOverrideButton);
        }

        void bind(ScheduleOverrideEntity override, OnOverrideDeleteListener deleteListener) {
            String displayDate = override.getDate();
            try {
                Date parsed = storedFormat.parse(override.getDate());
                if (parsed != null) {
                    displayDate = displayFormat.format(parsed);
                }
            } catch (ParseException ignored) {
            }

            dateText.setText(displayDate);

            if ("DAY_OFF".equals(override.getOverrideType())) {
                detailText.setText(itemView.getContext().getString(R.string.override_day_off));
            } else {
                String open = override.getCustomOpenTime() != null ? override.getCustomOpenTime() : "?";
                String close = override.getCustomCloseTime() != null ? override.getCustomCloseTime() : "?";
                detailText.setText(itemView.getContext().getString(
                    R.string.custom_hours_on_date, 
                    itemView.getContext().getString(R.string.override_custom_hours),
                    open, close));
            }

            deleteButton.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDelete(override);
                }
            });
        }
    }
}
