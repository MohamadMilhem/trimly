package com.trimly.data.local;

import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

/**
 * Unit tests for Converters class.
 * 
 * Tests verify that:
 * - LocalDateTime ↔ Long (epoch milliseconds) conversions work correctly (roundtrip)
 * - Null values are properly handled by both conversion methods
 * - Conversions maintain time precision through serialization/deserialization cycle
 */
public class ConvertersTest {
    
    // ==================== ROUNDTRIP CONVERSION TESTS ====================
    
    /**
     * Test: LocalDateTime → Long → LocalDateTime roundtrip.
     * 
     * Verifies that a LocalDateTime can be converted to Long (epoch milliseconds)
     * and then converted back to LocalDateTime, with the final result matching the original.
     * This ensures data integrity when storing LocalDateTime in Room database.
     * 
     * Approach:
     * 1. Create a known LocalDateTime: March 15, 2024 at 14:30:00
     * 2. Convert to Long using Converters.fromLocalDateTime()
     * 3. Convert back to LocalDateTime using Converters.toLocalDateTime()
     * 4. Assert that the final LocalDateTime equals the original
     */
    @Test
    public void testLocalDateTimeToLongRoundtrip() {
        // Create a test timestamp: March 15, 2024 at 14:30:00
        LocalDateTime originalDateTime = LocalDateTime.of(2024, 3, 15, 14, 30, 0);
        
        // Convert LocalDateTime → Long
        Long epochMilli = Converters.fromLocalDateTime(originalDateTime);
        
        // Convert Long → LocalDateTime
        LocalDateTime restoredDateTime = Converters.toLocalDateTime(epochMilli);
        
        // Assert the restored value matches the original
        assertEquals(
            "LocalDateTime should survive roundtrip conversion (LocalDateTime → Long → LocalDateTime)",
            originalDateTime,
            restoredDateTime
        );
    }
    
    /**
     * Test: Long → LocalDateTime → Long roundtrip.
     * 
     * Verifies that a Long (epoch milliseconds) can be converted to LocalDateTime
     * and then converted back to Long, with the final result matching the original.
     * This ensures precision is maintained when reading from the database.
     * 
     * Approach:
     * 1. Create a known Long timestamp: 1710516600000 (March 15, 2024 at 14:30:00 UTC)
     * 2. Convert to LocalDateTime using Converters.toLocalDateTime()
     * 3. Convert back to Long using Converters.fromLocalDateTime()
     * 4. Assert that the final Long equals the original
     */
    @Test
    public void testLongToLocalDateTimeRoundtrip() {
        // Create a test timestamp: 1710516600000 ms (March 15, 2024 at 14:30:00 UTC)
        Long originalEpochMilli = 1710516600000L;
        
        // Convert Long → LocalDateTime
        LocalDateTime dateTime = Converters.toLocalDateTime(originalEpochMilli);
        
        // Convert LocalDateTime → Long
        Long restoredEpochMilli = Converters.fromLocalDateTime(dateTime);
        
        // Assert the restored value matches the original
        assertEquals(
            "Long timestamp should survive roundtrip conversion (Long → LocalDateTime → Long)",
            originalEpochMilli,
            restoredEpochMilli
        );
    }
    
    // ==================== NULL HANDLING TESTS ====================
    
    /**
     * Test: fromLocalDateTime() null handling.
     * 
     * Verifies that passing a null LocalDateTime to the conversion method
     * returns null instead of throwing an exception. This is critical for
     * Room's nullable field support.
     * 
     * Approach:
     * 1. Call Converters.fromLocalDateTime() with null input
     * 2. Assert that the result is null
     */
    @Test
    public void testFromLocalDateTimeNullHandling() {
        // Convert null LocalDateTime
        Long result = Converters.fromLocalDateTime(null);
        
        // Assert that null input returns null output
        assertNull(
            "fromLocalDateTime(null) should return null for nullable Room fields",
            result
        );
    }
    
    /**
     * Test: toLocalDateTime() null handling.
     * 
     * Verifies that passing a null Long to the conversion method
     * returns null instead of throwing an exception. This is critical for
     * Room's nullable field support.
     * 
     * Approach:
     * 1. Call Converters.toLocalDateTime() with null input
     * 2. Assert that the result is null
     */
    @Test
    public void testToLocalDateTimeNullHandling() {
        // Convert null Long
        LocalDateTime result = Converters.toLocalDateTime(null);
        
        // Assert that null input returns null output
        assertNull(
            "toLocalDateTime(null) should return null for nullable Room fields",
            result
        );
    }
}
