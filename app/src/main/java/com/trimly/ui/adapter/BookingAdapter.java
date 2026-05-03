package com.trimly.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.trimly.R;
import com.trimly.data.local.entity.BookingEntity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BookingAdapter extends ListAdapter<BookingEntity, BookingAdapter.ViewHolder> {
    
    public interface OnCancelClickListener {
        void onCancelClick(long bookingId);
    }
    
    public interface OnReviewClickListener {
        void onReviewClick(BookingEntity booking);
    }

    public interface OnBookingClickListener {
        void onBookingClick(BookingEntity booking);
    }
    
    private final OnCancelClickListener cancelListener;
    private OnReviewClickListener reviewListener;
    private OnBookingClickListener bookingClickListener;
    private boolean ownerMode;
    private java.util.Map<Long, Boolean> reviewExistenceMap = new java.util.HashMap<>();
    private java.util.Map<Long, String> serviceNameMap = new java.util.HashMap<>();
    private java.util.Map<Long, String> barbershopNameMap = new java.util.HashMap<>();
    
    public BookingAdapter(OnCancelClickListener cancelListener) {
        super(DIFF_CALLBACK);
        this.cancelListener = cancelListener;
    }
    
    public void setOnReviewClickListener(OnReviewClickListener listener) {
        this.reviewListener = listener;
    }
    
    public void setReviewExistence(java.util.Map<Long, Boolean> reviewExistence) {
        this.reviewExistenceMap = reviewExistence;
        notifyDataSetChanged();
    }

    public void setOnBookingClickListener(OnBookingClickListener listener) {
        this.bookingClickListener = listener;
    }

    public void setOwnerMode(boolean ownerMode) {
        this.ownerMode = ownerMode;
        notifyDataSetChanged();
    }

    public void setNameMaps(java.util.Map<Long, String> serviceNames, java.util.Map<Long, String> barbershopNames) {
        this.serviceNameMap = serviceNames != null ? serviceNames : new java.util.HashMap<>();
        this.barbershopNameMap = barbershopNames != null ? barbershopNames : new java.util.HashMap<>();
        notifyDataSetChanged();
    }
    
    private static final DiffUtil.ItemCallback<BookingEntity> DIFF_CALLBACK = 
        new DiffUtil.ItemCallback<BookingEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull BookingEntity oldItem, @NonNull BookingEntity newItem) {
                return oldItem.getId() == newItem.getId();
            }
            
            @Override
            public boolean areContentsTheSame(@NonNull BookingEntity oldItem, @NonNull BookingEntity newItem) {
                boolean statusSame = false;
                if (oldItem.getStatus() != null && newItem.getStatus() != null) {
                    statusSame = oldItem.getStatus().equals(newItem.getStatus());
                } else if (oldItem.getStatus() == null && newItem.getStatus() == null) {
                    statusSame = true;
                }
                
                return oldItem.getServiceId() == newItem.getServiceId() &&
                       oldItem.getBarbershopId() == newItem.getBarbershopId() &&
                       oldItem.getStartTime() == newItem.getStartTime() &&
                       statusSame;
            }
        };
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }
    
    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView serviceTextView;
        private final TextView barbershopTextView;
        private final TextView dateTimeTextView;
        private final TextView statusTextView;
        private final MaterialButton cancelButton;
        private final MaterialButton leaveReviewButton;
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            serviceTextView = itemView.findViewById(R.id.booking_service);
            barbershopTextView = itemView.findViewById(R.id.booking_barbershop);
            dateTimeTextView = itemView.findViewById(R.id.booking_datetime);
            statusTextView = itemView.findViewById(R.id.booking_status);
            cancelButton = itemView.findViewById(R.id.cancel_button);
            leaveReviewButton = itemView.findViewById(R.id.leave_review_button);
        }
        
        void bind(BookingEntity booking) {
            itemView.setOnClickListener(v -> {
                if (bookingClickListener != null) {
                    bookingClickListener.onBookingClick(booking);
                }
            });

            String serviceName = serviceNameMap.get(booking.getServiceId());
            if (serviceName != null) {
                serviceTextView.setText(itemView.getContext().getString(R.string.booking_service_format, serviceName));
            } else {
                serviceTextView.setText(itemView.getContext().getString(R.string.booking_service_id_format, booking.getServiceId()));
            }

            String barbershopName = barbershopNameMap.get(booking.getBarbershopId());
            if (barbershopName != null) {
                barbershopTextView.setText(barbershopName);
            } else {
                barbershopTextView.setText(itemView.getContext().getString(R.string.booking_barbershop_id_format, booking.getBarbershopId()));
            }
            
            // Format date/time from timestamp
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault());
            dateTimeTextView.setText(sdf.format(new Date(booking.getStartTime())));
            
            // Status badge with color
            String status = booking.getStatus() != null ? booking.getStatus() : "UNKNOWN";
            statusTextView.setText(status);
            int backgroundColor;
            switch (status) {
                case "CONFIRMED":
                    backgroundColor = itemView.getContext().getColor(android.R.color.holo_green_light);
                    break;
                case "CANCELLED":
                    backgroundColor = itemView.getContext().getColor(android.R.color.holo_red_light);
                    break;
                case "COMPLETED":
                    backgroundColor = itemView.getContext().getColor(android.R.color.darker_gray);
                    break;
                default:
                    backgroundColor = itemView.getContext().getColor(android.R.color.darker_gray);
            }
            statusTextView.setBackgroundColor(backgroundColor);
            
            // Show cancel button only for PENDING/CONFIRMED bookings
            if (!ownerMode && ("PENDING".equals(status) || "CONFIRMED".equals(status))) {
                cancelButton.setVisibility(View.VISIBLE);
                cancelButton.setOnClickListener(v -> {
                    if (cancelListener != null) {
                        cancelListener.onCancelClick(booking.getId());
                    }
                });
            } else {
                cancelButton.setVisibility(View.GONE);
            }
            
            if (!ownerMode && "COMPLETED".equals(status)) {
                boolean hasReview = reviewExistenceMap.getOrDefault(booking.getId(), false);
                if (!hasReview) {
                    leaveReviewButton.setVisibility(View.VISIBLE);
                    leaveReviewButton.setOnClickListener(v -> {
                        if (reviewListener != null) {
                            reviewListener.onReviewClick(booking);
                        }
                    });
                } else {
                    leaveReviewButton.setVisibility(View.GONE);
                }
            } else {
                leaveReviewButton.setVisibility(View.GONE);
            }
        }
    }
}
