package com.polovynka.test.domain.port.in;

import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import com.polovynka.test.domain.model.ReservationId;
import com.polovynka.test.domain.model.ReservationStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Use case interface for reservation management operations.
 * 
 * <p>This interface defines the contract for reservation-related business operations
 * following the Clean Architecture principle. It represents the application layer
 * use cases that orchestrate domain services and repositories.</p>
 */
public interface ReservationUseCase {
    
    /**
     * Creates a new car reservation.
     * 
     * @param carType the type of car to reserve
     * @param customerName the name of the customer making the reservation
     * @param startDateTime the start date and time of the reservation
     * @param endDateTime the end date and time of the reservation
     * @return the created reservation
     * @throws IllegalArgumentException if any parameter is null or invalid
     * @throws IllegalStateException if no cars are available for the requested period
     */
    Reservation createReservation(CarType carType, 
                                 String customerName, 
                                 LocalDateTime startDateTime, 
                                 LocalDateTime endDateTime);
    
    /**
     * Retrieves a reservation by its ID.
     * 
     * @param id the reservation ID
     * @return the reservation if found
     * @throws IllegalArgumentException if id is null
     * @throws IllegalStateException if reservation is not found
     */
    Reservation getReservation(ReservationId id);
    
    /**
     * Cancels a reservation by setting its status to INACTIVE.
     * 
     * @param id the reservation ID to cancel
     * @return the cancelled reservation
     * @throws IllegalArgumentException if id is null
     * @throws IllegalStateException if reservation is not found or already inactive
     */
    Reservation cancelReservation(ReservationId id);
    
    /**
     * Retrieves all reservations.
     * 
     * @return a list of all reservations
     */
    List<Reservation> getAllReservations();
    
    /**
     * Retrieves reservations by car type.
     * 
     * @param carType the car type to filter by
     * @return a list of reservations for the specified car type
     * @throws IllegalArgumentException if carType is null
     */
    List<Reservation> getReservationsByCarType(CarType carType);
    
    /**
     * Retrieves reservations by status.
     * 
     * @param status the status to filter by
     * @return a list of reservations with the specified status
     * @throws IllegalArgumentException if status is null
     */
    List<Reservation> getReservationsByStatus(ReservationStatus status);
}
