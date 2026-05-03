package com.trimly.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "barbershops",
    foreignKeys = {
        @ForeignKey(
            entity = UserEntity.class,
            parentColumns = "id",
            childColumns = "ownerId"
        )
    },
    indices = {@Index("ownerId")}
)
public class BarbershopEntity {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @ColumnInfo(name = "ownerId")
    private long ownerId;
    
    @ColumnInfo(name = "name")
    private String name;
    
    @ColumnInfo(name = "description")
    private String description;
    
    @ColumnInfo(name = "location")
    private String location;
    
    @ColumnInfo(name = "latitude")
    private Double latitude;
    
    @ColumnInfo(name = "longitude")
    private Double longitude;
    
    @ColumnInfo(name = "rating")
    private float rating;
    
    @ColumnInfo(name = "imageUrl")
    private String imageUrl;
    
    @ColumnInfo(name = "createdAt")
    private long createdAt;
    
    /** Default opening time in "HH:mm" format (e.g. "09:00") */
    @ColumnInfo(name = "defaultOpenTime")
    private String defaultOpenTime;
    
    /** Default closing time in "HH:mm" format (e.g. "18:00") */
    @ColumnInfo(name = "defaultCloseTime")
    private String defaultCloseTime;
    
    /** Duration of each appointment slot in minutes (e.g. 30, 45, 60) */
    @ColumnInfo(name = "slotDurationMinutes")
    private int slotDurationMinutes;
    
    /** Comma-separated Calendar.DAY_OF_WEEK values for weekly days off (e.g. "6,7" for Fri+Sat) */
    @ColumnInfo(name = "weeklyDaysOff")
    private String weeklyDaysOff;
    
    // Empty constructor for Room
    public BarbershopEntity() {}
    
    // Full constructor
    public BarbershopEntity(long id, long ownerId, String name, String description, 
                           String location, Double latitude, Double longitude, 
                           float rating, String imageUrl, long createdAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
        this.description = description;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
        this.defaultOpenTime = "09:00";
        this.defaultCloseTime = "18:00";
        this.slotDurationMinutes = 30;
        this.weeklyDaysOff = "6";
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getOwnerId() {
        return ownerId;
    }
    
    public void setOwnerId(long ownerId) {
        this.ownerId = ownerId;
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
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public float getRating() {
        return rating;
    }
    
    public void setRating(float rating) {
        this.rating = rating;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getDefaultOpenTime() {
        return defaultOpenTime;
    }
    
    public void setDefaultOpenTime(String defaultOpenTime) {
        this.defaultOpenTime = defaultOpenTime;
    }
    
    public String getDefaultCloseTime() {
        return defaultCloseTime;
    }
    
    public void setDefaultCloseTime(String defaultCloseTime) {
        this.defaultCloseTime = defaultCloseTime;
    }
    
    public int getSlotDurationMinutes() {
        return slotDurationMinutes;
    }
    
    public void setSlotDurationMinutes(int slotDurationMinutes) {
        this.slotDurationMinutes = slotDurationMinutes;
    }
    
    public String getWeeklyDaysOff() {
        return weeklyDaysOff;
    }
    
    public void setWeeklyDaysOff(String weeklyDaysOff) {
        this.weeklyDaysOff = weeklyDaysOff;
    }
}
