package com.trimly.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "bookings",
    foreignKeys = {
        @ForeignKey(
            entity = UserEntity.class,
            parentColumns = "id",
            childColumns = "clientId"
        ),
        @ForeignKey(
            entity = BarbershopEntity.class,
            parentColumns = "id",
            childColumns = "barbershopId"
        ),
        @ForeignKey(
            entity = ServiceEntity.class,
            parentColumns = "id",
            childColumns = "serviceId"
        )
    },
    indices = {
        @Index("clientId"),
        @Index("barbershopId"),
        @Index("serviceId"),
        @Index(value = {"barbershopId", "startTime", "status"})
    }
)
public class BookingEntity {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @ColumnInfo(name = "clientId")
    private long clientId;
    
    @ColumnInfo(name = "barbershopId")
    private long barbershopId;
    
    @ColumnInfo(name = "serviceId")
    private long serviceId;
    
    @ColumnInfo(name = "startTime")
    private long startTime;
    
    @ColumnInfo(name = "status")
    private String status;
    
    @ColumnInfo(name = "createdAt")
    private long createdAt;
    
    // Empty constructor for Room
    public BookingEntity() {}
    
    // Full constructor
    public BookingEntity(long id, long clientId, long barbershopId, long serviceId, 
                        long startTime, String status, long createdAt) {
        this.id = id;
        this.clientId = clientId;
        this.barbershopId = barbershopId;
        this.serviceId = serviceId;
        this.startTime = startTime;
        this.status = status;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getClientId() {
        return clientId;
    }
    
    public void setClientId(long clientId) {
        this.clientId = clientId;
    }
    
    public long getBarbershopId() {
        return barbershopId;
    }
    
    public void setBarbershopId(long barbershopId) {
        this.barbershopId = barbershopId;
    }
    
    public long getServiceId() {
        return serviceId;
    }
    
    public void setServiceId(long serviceId) {
        this.serviceId = serviceId;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
