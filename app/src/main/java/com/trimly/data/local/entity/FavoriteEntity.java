package com.trimly.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "favorites",
    foreignKeys = {
        @ForeignKey(
            entity = UserEntity.class,
            parentColumns = "id",
            childColumns = "userId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = BarbershopEntity.class,
            parentColumns = "id",
            childColumns = "barbershopId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index(value = {"userId", "barbershopId"}, unique = true)
    }
)
public class FavoriteEntity {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @ColumnInfo(name = "userId")
    private long userId;
    
    @ColumnInfo(name = "barbershopId")
    private long barbershopId;
    
    @ColumnInfo(name = "createdAt")
    private long createdAt;
    
    // Empty constructor for Room
    public FavoriteEntity() {}
    
    // Full constructor
    public FavoriteEntity(long id, long userId, long barbershopId, long createdAt) {
        this.id = id;
        this.userId = userId;
        this.barbershopId = barbershopId;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getUserId() {
        return userId;
    }
    
    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public long getBarbershopId() {
        return barbershopId;
    }
    
    public void setBarbershopId(long barbershopId) {
        this.barbershopId = barbershopId;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
