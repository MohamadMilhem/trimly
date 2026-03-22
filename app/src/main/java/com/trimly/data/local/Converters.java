package com.trimly.data.local;

import androidx.room.TypeConverter;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Room TypeConverters for LocalDateTime ↔ Long (epoch milliseconds) conversion.
 *
 * Room database cannot natively store LocalDateTime objects. This converter
 * serializes LocalDateTime as Long (milliseconds since epoch) for efficient storage,
 * and deserializes Long back to LocalDateTime using the system's default timezone.
 *
 * The converter is registered in AppDatabase via @TypeConverters annotation,
 * allowing all entities to use LocalDateTime fields transparently.
 */
public class Converters {

    /**
     * Converts LocalDateTime to Long (epoch milliseconds).
     *
     * If dateTime is null, returns null (Room handles nullable fields).
     * Uses system default timezone for conversion to ensure user sees
     * times in their local timezone.
     *
     * @param dateTime LocalDateTime to convert
     * @return Long representing milliseconds since epoch, or null if input is null
     */
    @TypeConverter
    public static Long fromLocalDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * Converts Long (epoch milliseconds) to LocalDateTime.
     *
     * If epochMilli is null, returns null (Room handles nullable fields).
     * Uses system default timezone to ensure stored UTC times are displayed
     * correctly in user's local timezone.
     *
     * @param epochMilli Long representing milliseconds since epoch
     * @return LocalDateTime converted from epoch millis, or null if input is null
     */
    @TypeConverter
    public static LocalDateTime toLocalDateTime(Long epochMilli) {
        if (epochMilli == null) {
            return null;
        }
        return Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
