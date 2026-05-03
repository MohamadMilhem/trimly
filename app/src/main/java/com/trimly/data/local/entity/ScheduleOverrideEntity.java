package com.trimly.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "schedule_overrides",
    foreignKeys = {
        @ForeignKey(
            entity = BarbershopEntity.class,
            parentColumns = "id",
            childColumns = "barbershopId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index("barbershopId"),
        @Index(value = {"barbershopId", "date"}, unique = true)
    }
)
public class ScheduleOverrideEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "barbershopId")
    private long barbershopId;

    /** Date this override applies to, in "yyyy-MM-dd" format */
    @ColumnInfo(name = "date")
    private String date;

    /** One of: "DAY_OFF", "CUSTOM_HOURS" */
    @ColumnInfo(name = "overrideType")
    private String overrideType;

    /** Custom open time in "HH:mm" format, used when overrideType is CUSTOM_HOURS */
    @ColumnInfo(name = "customOpenTime")
    private String customOpenTime;

    /** Custom close time in "HH:mm" format, used when overrideType is CUSTOM_HOURS */
    @ColumnInfo(name = "customCloseTime")
    private String customCloseTime;

    @ColumnInfo(name = "customSlotDuration")
    private Integer customSlotDuration;

    public ScheduleOverrideEntity() {}

    public ScheduleOverrideEntity(long id, long barbershopId, String date, String overrideType,
                                   String customOpenTime, String customCloseTime,
                                   Integer customSlotDuration) {
        this.id = id;
        this.barbershopId = barbershopId;
        this.date = date;
        this.overrideType = overrideType;
        this.customOpenTime = customOpenTime;
        this.customCloseTime = customCloseTime;
        this.customSlotDuration = customSlotDuration;
    }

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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getOverrideType() {
        return overrideType;
    }

    public void setOverrideType(String overrideType) {
        this.overrideType = overrideType;
    }

    public String getCustomOpenTime() {
        return customOpenTime;
    }

    public void setCustomOpenTime(String customOpenTime) {
        this.customOpenTime = customOpenTime;
    }

    public String getCustomCloseTime() {
        return customCloseTime;
    }

    public void setCustomCloseTime(String customCloseTime) {
        this.customCloseTime = customCloseTime;
    }

    public Integer getCustomSlotDuration() {
        return customSlotDuration;
    }

    public void setCustomSlotDuration(Integer customSlotDuration) {
        this.customSlotDuration = customSlotDuration;
    }
}
