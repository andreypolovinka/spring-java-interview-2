package com.polovynka.test.domain.port.in;

import com.polovynka.test.domain.model.CarType;

import java.time.LocalDateTime;

/**
 * Use case interface for car availability operations.
 * 
 * <p>This interface defines the contract for availability-related business operations
 * following the Clean Architecture principle. It represents the application layer
 * use cases that orchestrate domain services and repositories.</p>
 */
public interface AvailabilityUseCase {
    
    /**
     * Checks the availability of cars for a specific type and time period.
     * 
     * @param carType the type of car to check availability for
     * @param startDateTime the start of the requested period
     * @param endDateTime the end of the requested period
     * @return the number of available cars
     * @throws IllegalArgumentException if any parameter is null or invalid
     * @throws IllegalStateException if no inventory exists for the car type
     */
    int checkAvailability(CarType carType, 
                         LocalDateTime startDateTime, 
                         LocalDateTime endDateTime);
    
    /**
     * Checks if there are enough cars available for a reservation.
     * 
     * @param carType the type of car to check
     * @param startDateTime the start of the requested period
     * @param endDateTime the end of the requested period
     * @param requestedCount the number of cars needed (defaults to 1)
     * @return true if enough cars are available, false otherwise
     * @throws IllegalArgumentException if any parameter is null or invalid
     * @throws IllegalStateException if no inventory exists for the car type
     */
    boolean hasAvailableCars(CarType carType,
                           LocalDateTime startDateTime,
                           LocalDateTime endDateTime,
                           int requestedCount);
}
