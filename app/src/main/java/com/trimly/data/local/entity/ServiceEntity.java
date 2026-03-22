package com.trimly.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "services",
    foreignKeys = {
        @ForeignKey(
            entity = BarbershopEntity.class,
            parentColumns = "id",
            childColumns = "barbershopId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {@Index("barbershopId")}
)
public class ServiceEntity {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @ColumnInfo(name = "barbershopId")
    private long barbershopId;
    
    @ColumnInfo(name = "name")
    private String name;
    
    @ColumnInfo(name = "description")
    private String description;
    
    @ColumnInfo(name = "price")
    private double price;
    
    @ColumnInfo(name = "durationMinutes")
    private int durationMinutes;
    
    // Empty constructor for Room
    public ServiceEntity() {}
    
    // Full constructor
    public ServiceEntity(long id, long barbershopId, String name, String description, 
                        double price, int durationMinutes) {
        this.id = id;
        this.barbershopId = barbershopId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.durationMinutes = durationMinutes;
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public int getDurationMinutes() {
        return durationMinutes;
    }
    
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
