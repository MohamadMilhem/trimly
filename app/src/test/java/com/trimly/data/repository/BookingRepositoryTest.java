package com.trimly.data.repository;

import org.junit.Test;

/**
 * Unit tests for BookingRepository state machine validation.
 * 
 * Tests verify that:
 * - Valid transitions are allowed (PENDING→CONFIRMED, CONFIRMED→COMPLETED/CANCELLED/NO_SHOW)
 * - Invalid transitions are rejected with IllegalStateException
 */
public class BookingRepositoryTest {
    
    // Valid transitions - should not throw
    
    @Test
    public void testValidTransition_PendingToConfirmed() {
        // Valid: PENDING → CONFIRMED (only valid transition from PENDING)
        BookingRepository.validateStateTransition("PENDING", "CONFIRMED");
    }
    
    @Test
    public void testValidTransition_ConfirmedToCompleted() {
        // Valid: CONFIRMED → COMPLETED (one of three valid transitions from CONFIRMED)
        BookingRepository.validateStateTransition("CONFIRMED", "COMPLETED");
    }
    
    @Test
    public void testValidTransition_ConfirmedToCancelled() {
        // Valid: CONFIRMED → CANCELLED (one of three valid transitions from CONFIRMED)
        BookingRepository.validateStateTransition("CONFIRMED", "CANCELLED");
    }
    
    @Test
    public void testValidTransition_ConfirmedToNoShow() {
        // Valid: CONFIRMED → NO_SHOW (one of three valid transitions from CONFIRMED)
        BookingRepository.validateStateTransition("CONFIRMED", "NO_SHOW");
    }
    
    // Invalid transitions - should throw IllegalStateException
    
    @Test(expected = IllegalStateException.class)
    public void testInvalidTransition_CompletedToPending() {
        // Invalid: COMPLETED → PENDING (terminal state cannot revert)
        BookingRepository.validateStateTransition("COMPLETED", "PENDING");
    }
    
    @Test(expected = IllegalStateException.class)
    public void testInvalidTransition_PendingToNoShow() {
        // Invalid: PENDING → NO_SHOW (must go through CONFIRMED first)
        BookingRepository.validateStateTransition("PENDING", "NO_SHOW");
    }
    
    @Test(expected = IllegalStateException.class)
    public void testInvalidTransition_CancelledToConfirmed() {
        // Invalid: CANCELLED → CONFIRMED (terminal state cannot revert)
        BookingRepository.validateStateTransition("CANCELLED", "CONFIRMED");
    }
    
    @Test(expected = IllegalStateException.class)
    public void testInvalidTransition_PendingToCompleted() {
        // Invalid: PENDING → COMPLETED (must go through CONFIRMED first)
        BookingRepository.validateStateTransition("PENDING", "COMPLETED");
    }
}
