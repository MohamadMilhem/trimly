package com.trimly.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "profiles",
    foreignKeys = {
        @ForeignKey(
            entity = UserEntity.class,
            parentColumns = "id",
            childColumns = "userId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {@Index(value = "userId", unique = true)}
)
public class ProfileEntity {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @ColumnInfo(name = "userId")
    private long userId;
    
    @ColumnInfo(name = "displayName")
    private String displayName;
    
    @ColumnInfo(name = "phone")
    private String phone;
    
    @ColumnInfo(name = "profileImageUri")
    private String profileImageUri;
    
    // Empty constructor for Room
    public ProfileEntity() {}
    
    // Full constructor
    public ProfileEntity(long id, long userId, String displayName, String phone, String profileImageUri) {
        this.id = id;
        this.userId = userId;
        this.displayName = displayName;
        this.phone = phone;
        this.profileImageUri = profileImageUri;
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
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getProfileImageUri() {
        return profileImageUri;
    }
    
    public void setProfileImageUri(String profileImageUri) {
        this.profileImageUri = profileImageUri;
    }
}
