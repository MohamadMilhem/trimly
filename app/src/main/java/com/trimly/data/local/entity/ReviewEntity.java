package com.trimly.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "reviews",
    foreignKeys = {
        @ForeignKey(
            entity = UserEntity.class,
            parentColumns = "id",
            childColumns = "userId"
        ),
        @ForeignKey(
            entity = BarbershopEntity.class,
            parentColumns = "id",
            childColumns = "barbershopId"
        ),
        @ForeignKey(
            entity = BookingEntity.class,
            parentColumns = "id",
            childColumns = "bookingId"
        )
    },
    indices = {
        @Index("userId"),
        @Index("barbershopId"),
        @Index(value = {"userId", "bookingId"}, unique = true)
    }
)
public class ReviewEntity {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @ColumnInfo(name = "userId")
    private long userId;
    
    @ColumnInfo(name = "barbershopId")
    private long barbershopId;
    
    @ColumnInfo(name = "bookingId")
    private long bookingId;
    
    @ColumnInfo(name = "rating")
    private int rating;
    
    @ColumnInfo(name = "comment")
    private String comment;
    
    @ColumnInfo(name = "createdAt")
    private long createdAt;
    
    // Empty constructor for Room
    public ReviewEntity() {}
    
    // Full constructor
    public ReviewEntity(long id, long userId, long barbershopId, long bookingId, 
                       int rating, String comment, long createdAt) {
        this.id = id;
        this.userId = userId;
        this.barbershopId = barbershopId;
        this.bookingId = bookingId;
        this.rating = rating;
        this.comment = comment;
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
    
    public long getBookingId() {
        return bookingId;
    }
    
    public void setBookingId(long bookingId) {
        this.bookingId = bookingId;
    }
    
    public int getRating() {
        return rating;
    }
    
    public void setRating(int rating) {
        this.rating = rating;
    }
    
    public String getComment() {
        return comment;
    }
    
    public void setComment(String comment) {
        this.comment = comment;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
