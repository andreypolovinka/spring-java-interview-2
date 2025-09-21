package com.polovynka.test.application.usecase;

import com.polovynka.test.domain.model.CarInventoryItem;
import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import com.polovynka.test.domain.port.in.AvailabilityUseCase;
import com.polovynka.test.domain.port.out.CarInventoryRepository;
import com.polovynka.test.domain.port.out.ReservationRepository;
import com.polovynka.test.domain.service.AvailabilityCalculator;
import com.polovynka.test.domain.service.DateTimeRangeValidationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service implementation for car availability use cases.
 * 
 * <p>This service orchestrates domain services and repositories to implement
 * availability-related business operations. It follows the Clean Architecture
 * principle by depending on domain abstractions rather than concrete implementations.</p>
 */
@Service
@Transactional(readOnly = true)
public class AvailabilityService implements AvailabilityUseCase {
    
    private final CarInventoryRepository carInventoryRepository;
    private final ReservationRepository reservationRepository;
    private final AvailabilityCalculator availabilityCalculator;
    private final DateTimeRangeValidationService dateTimeRangeValidationService;
    
    @Autowired
    public AvailabilityService(CarInventoryRepository carInventoryRepository,
                             ReservationRepository reservationRepository,
                             AvailabilityCalculator availabilityCalculator,
                             DateTimeRangeValidationService dateTimeRangeValidationService) {
        this.carInventoryRepository = carInventoryRepository;
        this.reservationRepository = reservationRepository;
        this.availabilityCalculator = availabilityCalculator;
        this.dateTimeRangeValidationService = dateTimeRangeValidationService;
    }
    
    @Override
    public int checkAvailability(CarType carType, 
                                LocalDateTime startDateTime, 
                                LocalDateTime endDateTime) {
        // Validate input parameters
        validateAvailabilityParameters(carType, startDateTime, endDateTime);
        
        // Validate date time range
        dateTimeRangeValidationService.validateDateTimeRange(startDateTime, endDateTime);
        
        // Get inventory for the car type
        CarInventoryItem inventory = getInventoryForCarType(carType);
        
        // Get active reservations for the period
        List<Reservation> activeReservations = reservationRepository
                .findActiveReservationsByCarTypeAndPeriod(carType, startDateTime, endDateTime);
        
        // Calculate availability
        return availabilityCalculator.calculateAvailableCount(
                carType, startDateTime, endDateTime, inventory, activeReservations);
    }
    
    @Override
    public boolean hasAvailableCars(CarType carType,
                                  LocalDateTime startDateTime,
                                  LocalDateTime endDateTime,
                                  int requestedCount) {
        // Validate input parameters
        validateAvailabilityParameters(carType, startDateTime, endDateTime);
        if (requestedCount < 1) {
            throw new IllegalArgumentException("Requested count must be at least 1, got: " + requestedCount);
        }
        
        // Validate date time range
        dateTimeRangeValidationService.validateDateTimeRange(startDateTime, endDateTime);
        
        // Get inventory for the car type
        CarInventoryItem inventory = getInventoryForCarType(carType);
        
        // Get active reservations for the period
        List<Reservation> activeReservations = reservationRepository
                .findActiveReservationsByCarTypeAndPeriod(carType, startDateTime, endDateTime);
        
        // Check availability
        return availabilityCalculator.hasAvailableCars(
                carType, startDateTime, endDateTime, inventory, activeReservations, requestedCount);
    }
    
    /**
     * Validates the parameters for availability checking.
     * 
     * @param carType the car type
     * @param startDateTime the start date time
     * @param endDateTime the end date time
     * @throws IllegalArgumentException if any parameter is invalid
     */
    private void validateAvailabilityParameters(CarType carType, 
                                              LocalDateTime startDateTime, 
                                              LocalDateTime endDateTime) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        if (startDateTime == null) {
            throw new IllegalArgumentException("Start date time cannot be null");
        }
        if (endDateTime == null) {
            throw new IllegalArgumentException("End date time cannot be null");
        }
    }
    
    /**
     * Gets the inventory for a specific car type.
     * 
     * @param carType the car type
     * @return the inventory item
     * @throws IllegalStateException if no inventory exists for the car type
     */
    private CarInventoryItem getInventoryForCarType(CarType carType) {
        return carInventoryRepository.findByCarType(carType)
                .orElseThrow(() -> new IllegalStateException("No inventory found for car type: " + carType));
    }
}
