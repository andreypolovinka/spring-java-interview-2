package com.polovynka.test.application.usecase;

import com.polovynka.test.domain.model.CarInventoryItem;
import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import com.polovynka.test.domain.model.ReservationId;
import com.polovynka.test.domain.model.ReservationStatus;
import com.polovynka.test.domain.port.in.ReservationUseCase;
import com.polovynka.test.domain.port.out.CarInventoryRepository;
import com.polovynka.test.domain.port.out.ReservationRepository;
import com.polovynka.test.domain.service.DateTimeRangeValidationService;
import com.polovynka.test.domain.service.ReservationValidationService;
import com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service implementation for reservation management use cases.
 * 
 * <p>This service orchestrates domain services and repositories to implement
 * reservation-related business operations. It follows the Clean Architecture
 * principle by depending on domain abstractions rather than concrete implementations.</p>
 */
@Service
@Transactional
public class ReservationService implements ReservationUseCase {
    
    private final ReservationRepository reservationRepository;
    private final CarInventoryRepository carInventoryRepository;
    private final ReservationValidationService reservationValidationService;
    private final DateTimeRangeValidationService dateTimeRangeValidationService;
    
    @Autowired
    public ReservationService(ReservationRepository reservationRepository,
                            CarInventoryRepository carInventoryRepository,
                            ReservationValidationService reservationValidationService,
                            DateTimeRangeValidationService dateTimeRangeValidationService) {
        this.reservationRepository = reservationRepository;
        this.carInventoryRepository = carInventoryRepository;
        this.reservationValidationService = reservationValidationService;
        this.dateTimeRangeValidationService = dateTimeRangeValidationService;
    }
    
    @Override
    public Reservation createReservation(CarType carType, 
                                       String customerName, 
                                       LocalDateTime startDateTime, 
                                       LocalDateTime endDateTime) {
        // Validate input parameters
        validateCreateReservationParameters(carType, customerName, startDateTime, endDateTime);
        
        // Validate date time range
        dateTimeRangeValidationService.validateDateTimeRange(startDateTime, endDateTime);
        
        // Get inventory and active reservations for validation
        CarInventoryItem inventory = getInventoryForCarType(carType);
        List<Reservation> activeReservations = reservationRepository
                .findActiveReservationsByCarTypeAndPeriod(carType, startDateTime, endDateTime);
        
        // Validate reservation business rules
        reservationValidationService.validateReservationRequest(carType, customerName, startDateTime, endDateTime, 
                                                               inventory, activeReservations);
        
        // Create reservation
        Reservations pojo = new Reservations();
        pojo.setCarType(carType.getValue());
        pojo.setCustomerName(customerName);
        pojo.setStartDatetime(startDateTime);
        pojo.setEndDatetime(endDateTime);
        pojo.setStatus(ReservationStatus.ACTIVE.getValue());
        pojo.setCreatedAt(LocalDateTime.now());
        pojo.setUpdatedAt(LocalDateTime.now());
        
        Reservation reservation = new Reservation(pojo);
        return reservationRepository.save(reservation);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Reservation getReservation(ReservationId id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID cannot be null");
        }
        
        return reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Reservation not found with ID: " + id.getValue()));
    }
    
    @Override
    public Reservation cancelReservation(ReservationId id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID cannot be null");
        }
        
        Reservation reservation = getReservation(id);
        reservation.cancel();
        return reservationRepository.update(reservation);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationsByCarType(CarType carType) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        
        return reservationRepository.findByCarType(carType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationsByStatus(ReservationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        
        return reservationRepository.findByStatus(status);
    }
    
    /**
     * Validates the parameters for creating a reservation.
     * 
     * @param carType the car type
     * @param customerName the customer name
     * @param startDateTime the start date time
     * @param endDateTime the end date time
     * @throws IllegalArgumentException if any parameter is invalid
     */
    private void validateCreateReservationParameters(CarType carType, 
                                                   String customerName, 
                                                   LocalDateTime startDateTime, 
                                                   LocalDateTime endDateTime) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be null or empty");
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
