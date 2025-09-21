package com.polovynka.test.domain.service;

import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Domain service for validating reservation business rules.
 * 
 * <p>This service encapsulates all validation logic related to reservations,
 * including date range validation, availability checking, and business rule
 * enforcement. It ensures that all reservations meet the system's requirements
 * before they can be created or modified.</p>
 */
@Component
public final class ReservationValidationService {
    
    private final AvailabilityCalculator availabilityCalculator;
    
    /**
     * Creates a new ReservationValidationService.
     * 
     * @param availabilityCalculator the availability calculator to use
     * @throws IllegalArgumentException if availabilityCalculator is null
     */
    public ReservationValidationService(AvailabilityCalculator availabilityCalculator) {
        if (availabilityCalculator == null) {
            throw new IllegalArgumentException("Availability calculator cannot be null");
        }
        this.availabilityCalculator = availabilityCalculator;
    }
    
    /**
     * Validates a reservation request for business rule compliance.
     * 
     * <p>This method performs comprehensive validation including:
     * - Date range validation (end > start)
     * - Customer name validation (non-empty)
     * - Car type validation (not null)
     * - Availability checking (sufficient cars available)
     * - Future date validation (reservations must be in the future)</p>
     * 
     * @param carType the type of car to reserve
     * @param customerName the name of the customer
     * @param startDateTime the start date and time
     * @param endDateTime the end date and time
     * @param inventory the inventory for the car type
     * @param activeReservations all active reservations for the car type
     * @throws IllegalArgumentException if any validation rule is violated
     */
    public void validateReservationRequest(CarType carType,
                                         String customerName,
                                         LocalDateTime startDateTime,
                                         LocalDateTime endDateTime,
                                         com.polovynka.test.domain.model.CarInventoryItem inventory,
                                         List<Reservation> activeReservations) {
        validateBasicParameters(carType, customerName, startDateTime, endDateTime);
        validateDateRange(startDateTime, endDateTime);
        validateFutureReservation(startDateTime);
        validateAvailability(carType, startDateTime, endDateTime, inventory, activeReservations);
    }
    
    /**
     * Validates that a reservation can be cancelled.
     * 
     * <p>Only active reservations can be cancelled. Inactive reservations
     * cannot be cancelled as they are already cancelled or completed.</p>
     * 
     * @param reservation the reservation to validate for cancellation
     * @throws IllegalArgumentException if the reservation cannot be cancelled
     */
    public void validateCancellation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }
        
        if (reservation.isInactive()) {
            throw new IllegalArgumentException("Cannot cancel an inactive reservation");
        }
    }
    
    /**
     * Validates basic parameters for non-null and non-empty values.
     * 
     * @param carType the car type to validate
     * @param customerName the customer name to validate
     * @param startDateTime the start date to validate
     * @param endDateTime the end date to validate
     * @throws IllegalArgumentException if any parameter is invalid
     */
    private void validateBasicParameters(CarType carType,
                                       String customerName,
                                       LocalDateTime startDateTime,
                                       LocalDateTime endDateTime) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        if (customerName == null) {
            throw new IllegalArgumentException("Customer name cannot be null");
        }
        if (startDateTime == null) {
            throw new IllegalArgumentException("Start date time cannot be null");
        }
        if (endDateTime == null) {
            throw new IllegalArgumentException("End date time cannot be null");
        }
        
        if (customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        
        if (customerName.length() > 255) {
            throw new IllegalArgumentException("Customer name cannot exceed 255 characters");
        }
    }
    
    /**
     * Validates that the date range is valid (end > start).
     * 
     * @param startDateTime the start date
     * @param endDateTime the end date
     * @throws IllegalArgumentException if the date range is invalid
     */
    private void validateDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (endDateTime.isBefore(startDateTime) || endDateTime.isEqual(startDateTime)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        
        // Check for reasonable reservation duration (not too short, not too long)
        long hoursBetween = java.time.Duration.between(startDateTime, endDateTime).toHours();
        if (hoursBetween < 1) {
            throw new IllegalArgumentException("Reservation must be at least 1 hour long");
        }
        
        if (hoursBetween > 24 * 30) { // 30 days maximum
            throw new IllegalArgumentException("Reservation cannot exceed 30 days");
        }
    }
    
    /**
     * Validates that the reservation is for a future date.
     * 
     * @param startDateTime the start date of the reservation
     * @throws IllegalArgumentException if the reservation is not in the future
     */
    private void validateFutureReservation(LocalDateTime startDateTime) {
        LocalDateTime now = LocalDateTime.now();
        if (startDateTime.isBefore(now)) {
            throw new IllegalArgumentException("Reservation must be for a future date");
        }
    }
    
    /**
     * Validates that there are enough cars available for the reservation.
     * 
     * @param carType the car type
     * @param startDateTime the start date
     * @param endDateTime the end date
     * @param inventory the inventory
     * @param activeReservations the active reservations
     * @throws IllegalArgumentException if there are not enough cars available
     */
    private void validateAvailability(CarType carType,
                                    LocalDateTime startDateTime,
                                    LocalDateTime endDateTime,
                                    com.polovynka.test.domain.model.CarInventoryItem inventory,
                                    List<Reservation> activeReservations) {
        if (!availabilityCalculator.hasAvailableCars(carType, startDateTime, endDateTime, 
                                                   inventory, activeReservations, 1)) {
            throw new IllegalArgumentException(
                String.format("No %s cars available for the period %s to %s", 
                            carType, startDateTime, endDateTime));
        }
    }
}
