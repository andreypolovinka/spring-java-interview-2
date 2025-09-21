package com.polovynka.test.domain.port.out;

import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import com.polovynka.test.domain.model.ReservationId;
import com.polovynka.test.domain.model.ReservationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing car reservations.
 * 
 * <p>This interface defines the contract for persistence operations
 * related to reservations, following the Clean Architecture principle
 * of dependency inversion. The domain layer depends on this abstraction,
 * while the infrastructure layer provides the concrete implementation.</p>
 */
public interface ReservationRepository {
    
    /**
     * Saves a reservation to the database.
     * 
     * @param reservation the reservation to save
     * @return the saved reservation with generated ID and timestamps
     * @throws IllegalArgumentException if reservation is null
     */
    Reservation save(Reservation reservation);
    
    /**
     * Finds a reservation by its ID.
     * 
     * @param id the reservation ID
     * @return an Optional containing the reservation if found, empty otherwise
     * @throws IllegalArgumentException if id is null
     */
    Optional<Reservation> findById(ReservationId id);
    
    /**
     * Finds all active reservations for a specific car type within a time period.
     * 
     * <p>This method is used for availability calculations and should return
     * all reservations that have any overlap with the specified time period.</p>
     * 
     * @param carType the car type to filter by
     * @param startDateTime the start of the time period
     * @param endDateTime the end of the time period
     * @return a list of active reservations that overlap with the period
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    List<Reservation> findActiveReservationsByCarTypeAndPeriod(CarType carType, 
                                                              LocalDateTime startDateTime, 
                                                              LocalDateTime endDateTime);
    
    /**
     * Finds all reservations for a specific car type.
     * 
     * @param carType the car type to filter by
     * @return a list of all reservations for the car type
     * @throws IllegalArgumentException if carType is null
     */
    List<Reservation> findByCarType(CarType carType);
    
    /**
     * Finds all reservations with a specific status.
     * 
     * @param status the status to filter by
     * @return a list of reservations with the specified status
     * @throws IllegalArgumentException if status is null
     */
    List<Reservation> findByStatus(ReservationStatus status);
    
    /**
     * Finds all reservations.
     * 
     * @return a list of all reservations
     */
    List<Reservation> findAll();
    
    /**
     * Updates an existing reservation.
     * 
     * @param reservation the reservation to update
     * @return the updated reservation
     * @throws IllegalArgumentException if reservation is null
     * @throws IllegalStateException if reservation with given ID doesn't exist
     */
    Reservation update(Reservation reservation);
    
    /**
     * Deletes a reservation by its ID.
     * 
     * @param id the reservation ID to delete
     * @throws IllegalArgumentException if id is null
     * @throws IllegalStateException if reservation with given ID doesn't exist
     */
    void deleteById(ReservationId id);
    
    /**
     * Checks if a reservation exists with the given ID.
     * 
     * @param id the reservation ID to check
     * @return true if reservation exists, false otherwise
     * @throws IllegalArgumentException if id is null
     */
    boolean existsById(ReservationId id);
    
    /**
     * Counts the number of active reservations for a specific car type within a time period.
     * 
     * <p>This method provides an optimized way to get the count without loading
     * all reservation data, useful for availability calculations.</p>
     * 
     * @param carType the car type to count for
     * @param startDateTime the start of the time period
     * @param endDateTime the end of the time period
     * @return the count of active reservations
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    long countActiveReservationsByCarTypeAndPeriod(CarType carType,
                                                  LocalDateTime startDateTime,
                                                  LocalDateTime endDateTime);
}
