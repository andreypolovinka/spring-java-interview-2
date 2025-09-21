package com.polovynka.test.domain.service;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Objects;

/**
 * Domain service for validating date and time ranges.
 * 
 * <p>This service provides utilities for validating date/time ranges
 * according to business rules. It ensures that all time periods
 * used in the system meet the required constraints.</p>
 */
@Component
public final class DateTimeRangeValidationService {
    
    private static final Duration MIN_RESERVATION_DURATION = Duration.ofHours(1);
    private static final Duration MAX_RESERVATION_DURATION = Duration.ofDays(30);
    private static final Duration MIN_ADVANCE_BOOKING = Duration.ofHours(1);
    
    /**
     * Validates a date/time range for business rule compliance.
     * 
     * <p>This method checks:
     * - Both dates are not null
     * - End date is after start date
     * - Duration is within acceptable limits
     * - Start date is in the future (with minimum advance booking time)</p>
     * 
     * @param startDateTime the start date and time
     * @param endDateTime the end date and time
     * @throws IllegalArgumentException if the date range is invalid
     */
    public void validateDateTimeRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (startDateTime == null) {
            throw new IllegalArgumentException("Start date time cannot be null");
        }
        if (endDateTime == null) {
            throw new IllegalArgumentException("End date time cannot be null");
        }
        
        validateEndAfterStart(startDateTime, endDateTime);
        validateDuration(startDateTime, endDateTime);
        validateFutureDate(startDateTime);
    }
    
    /**
     * Validates that the end date is after the start date.
     * 
     * @param startDateTime the start date
     * @param endDateTime the end date
     * @throws IllegalArgumentException if end is not after start
     */
    public void validateEndAfterStart(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (endDateTime.isBefore(startDateTime) || endDateTime.isEqual(startDateTime)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
    }
    
    /**
     * Validates that the duration is within acceptable business limits.
     * 
     * @param startDateTime the start date
     * @param endDateTime the end date
     * @throws IllegalArgumentException if duration is invalid
     */
    public void validateDuration(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        Duration duration = Duration.between(startDateTime, endDateTime);
        
        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        
        if (duration.compareTo(MIN_RESERVATION_DURATION) < 0) {
            throw new IllegalArgumentException(
                String.format("Reservation must be at least %d hours long", 
                            MIN_RESERVATION_DURATION.toHours()));
        }
        
        if (duration.compareTo(MAX_RESERVATION_DURATION) > 0) {
            throw new IllegalArgumentException(
                String.format("Reservation cannot exceed %d days", 
                            MAX_RESERVATION_DURATION.toDays()));
        }
    }
    
    /**
     * Validates that the start date is in the future with minimum advance booking time.
     * 
     * @param startDateTime the start date to validate
     * @throws IllegalArgumentException if the date is not in the future
     */
    public void validateFutureDate(LocalDateTime startDateTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime minimumStartTime = now.plus(MIN_ADVANCE_BOOKING);
        
        if (startDateTime.isBefore(minimumStartTime)) {
            throw new IllegalArgumentException(
                String.format("Reservation must start at least %d hours in the future", 
                            MIN_ADVANCE_BOOKING.toHours()));
        }
    }
    
    /**
     * Checks if two date/time ranges overlap.
     * 
     * <p>Two ranges overlap if they share any common time, excluding
     * the exact end time of one period matching the start time of another.</p>
     * 
     * @param start1 the start of the first range
     * @param end1 the end of the first range
     * @param start2 the start of the second range
     * @param end2 the end of the second range
     * @return true if the ranges overlap, false otherwise
     * @throws IllegalArgumentException if any parameter is null or ranges are invalid
     */
    public boolean rangesOverlap(LocalDateTime start1, LocalDateTime end1,
                               LocalDateTime start2, LocalDateTime end2) {
        if (start1 == null) {
            throw new IllegalArgumentException("Start1 cannot be null");
        }
        if (end1 == null) {
            throw new IllegalArgumentException("End1 cannot be null");
        }
        if (start2 == null) {
            throw new IllegalArgumentException("Start2 cannot be null");
        }
        if (end2 == null) {
            throw new IllegalArgumentException("End2 cannot be null");
        }
        
        validateEndAfterStart(start1, end1);
        validateEndAfterStart(start2, end2);
        
        // Two ranges overlap if: start1 < end2 AND start2 < end1
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
    
    /**
     * Calculates the duration between two date/times.
     * 
     * @param startDateTime the start date
     * @param endDateTime the end date
     * @return the duration between the dates
     * @throws IllegalArgumentException if parameters are null or invalid
     */
    public Duration calculateDuration(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        validateEndAfterStart(startDateTime, endDateTime);
        return Duration.between(startDateTime, endDateTime);
    }
    
    /**
     * Gets the minimum reservation duration.
     * 
     * @return the minimum duration
     */
    public Duration getMinReservationDuration() {
        return MIN_RESERVATION_DURATION;
    }
    
    /**
     * Gets the maximum reservation duration.
     * 
     * @return the maximum duration
     */
    public Duration getMaxReservationDuration() {
        return MAX_RESERVATION_DURATION;
    }
    
    /**
     * Gets the minimum advance booking time.
     * 
     * @return the minimum advance booking duration
     */
    public Duration getMinAdvanceBooking() {
        return MIN_ADVANCE_BOOKING;
    }
}
