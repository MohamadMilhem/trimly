package com.trimly.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "availability_slots",
    foreignKeys = {
        @ForeignKey(
            entity = BarbershopEntity.class,
            parentColumns = "id",
            childColumns = "barbershopId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index(value = {"barbershopId", "startTime", "endTime"}, unique = true)
    }
)
public class AvailabilitySlotEntity {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @ColumnInfo(name = "barbershopId")
    private long barbershopId;
    
    @ColumnInfo(name = "startTime")
    private long startTime;
    
    @ColumnInfo(name = "endTime")
    private long endTime;
    
    @ColumnInfo(name = "isBooked")
    private boolean isBooked;
    
    // Empty constructor for Room
    public AvailabilitySlotEntity() {}
    
    // Full constructor
    public AvailabilitySlotEntity(long id, long barbershopId, long startTime, 
                                 long endTime, boolean isBooked) {
        this.id = id;
        this.barbershopId = barbershopId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isBooked = isBooked;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getBarbershopId() {
        return barbershopId;
    }
    
    public void setBarbershopId(long barbershopId) {
        this.barbershopId = barbershopId;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    
    public long getEndTime() {
        return endTime;
    }
    
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
    
    public boolean isBooked() {
        return isBooked;
    }
    
    public void setBooked(boolean booked) {
        isBooked = booked;
    }
}
