package com.polovynka.test.domain.service;

import com.polovynka.test.domain.model.CarInventoryItem;
import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Domain service for calculating car availability considering existing reservations.
 * 
 * <p>This service implements the core business logic for determining how many cars
 * are available for a given car type and time period, taking into account all
 * active reservations that overlap with the requested period.</p>
 * 
 * <p>The availability calculation uses interval overlap detection to ensure
 * accurate counting of reserved cars during the requested period.</p>
 */
@Component
public final class AvailabilityCalculator {
    
    /**
     * Calculates the number of available cars for a specific car type and time period.
     * 
     * <p>This method considers all active reservations that overlap with the
     * requested period and subtracts them from the total inventory count.</p>
     * 
     * @param carType the type of car to check availability for
     * @param startDateTime the start of the requested period
     * @param endDateTime the end of the requested period
     * @param inventory the inventory item for the car type
     * @param activeReservations all active reservations for the car type
     * @return the number of available cars
     * @throws IllegalArgumentException if parameters are invalid
     */
    public int calculateAvailableCount(CarType carType, 
                                     LocalDateTime startDateTime, 
                                     LocalDateTime endDateTime,
                                     CarInventoryItem inventory,
                                     List<Reservation> activeReservations) {
        validateParameters(carType, startDateTime, endDateTime, inventory, activeReservations);
        
        int totalCount = inventory.getTotalCount();
        int reservedCount = countOverlappingReservations(startDateTime, endDateTime, activeReservations);
        
        return Math.max(0, totalCount - reservedCount);
    }
    
    /**
     * Checks if there are enough cars available for a reservation.
     * 
     * @param carType the type of car to check
     * @param startDateTime the start of the requested period
     * @param endDateTime the end of the requested period
     * @param inventory the inventory item for the car type
     * @param activeReservations all active reservations for the car type
     * @param requestedCount the number of cars needed (defaults to 1)
     * @return true if enough cars are available, false otherwise
     * @throws IllegalArgumentException if parameters are invalid
     */
    public boolean hasAvailableCars(CarType carType,
                                  LocalDateTime startDateTime,
                                  LocalDateTime endDateTime,
                                  CarInventoryItem inventory,
                                  List<Reservation> activeReservations,
                                  int requestedCount) {
        validateParameters(carType, startDateTime, endDateTime, inventory, activeReservations);
        
        if (requestedCount < 1) {
            throw new IllegalArgumentException("Requested count must be at least 1, got: " + requestedCount);
        }
        
        int availableCount = calculateAvailableCount(carType, startDateTime, endDateTime, inventory, activeReservations);
        return availableCount >= requestedCount;
    }
    
    /**
     * Counts the number of active reservations that overlap with the given time period.
     * 
     * <p>This method iterates through all active reservations and counts those
     * that have any time overlap with the requested period.</p>
     * 
     * @param startDateTime the start of the period to check
     * @param endDateTime the end of the period to check
     * @param activeReservations the list of active reservations to check
     * @return the number of overlapping reservations
     */
    private int countOverlappingReservations(LocalDateTime startDateTime, 
                                           LocalDateTime endDateTime, 
                                           List<Reservation> activeReservations) {
        return (int) activeReservations.stream()
                .filter(Reservation::isActive)
                .filter(reservation -> reservation.overlapsWith(startDateTime, endDateTime))
                .count();
    }
    
    /**
     * Validates all input parameters for availability calculation.
     * 
     * @param carType the car type to validate
     * @param startDateTime the start date to validate
     * @param endDateTime the end date to validate
     * @param inventory the inventory to validate
     * @param activeReservations the reservations list to validate
     * @throws IllegalArgumentException if any parameter is invalid
     */
    private void validateParameters(CarType carType,
                                 LocalDateTime startDateTime,
                                 LocalDateTime endDateTime,
                                 CarInventoryItem inventory,
                                 List<Reservation> activeReservations) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        if (startDateTime == null) {
            throw new IllegalArgumentException("Start date time cannot be null");
        }
        if (endDateTime == null) {
            throw new IllegalArgumentException("End date time cannot be null");
        }
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory cannot be null");
        }
        if (activeReservations == null) {
            throw new IllegalArgumentException("Active reservations list cannot be null");
        }
        
        if (endDateTime.isBefore(startDateTime) || endDateTime.isEqual(startDateTime)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        
        if (!inventory.getCarType().equals(carType)) {
            throw new IllegalArgumentException("Inventory car type does not match requested car type");
        }
        
        if (inventory.getTotalCount() < 0) {
            throw new IllegalArgumentException("Inventory total count cannot be negative");
        }
    }
}
