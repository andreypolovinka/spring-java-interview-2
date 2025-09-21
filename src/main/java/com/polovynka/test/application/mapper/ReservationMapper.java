package com.polovynka.test.application.mapper;

import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import com.polovynka.test.domain.model.ReservationId;
import com.polovynka.test.domain.model.ReservationStatus;
import com.polovynka.test.presentation.dto.CreateReservationRequest;
import com.polovynka.test.presentation.dto.ReservationResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between reservation DTOs and domain objects.
 */
@Component
public class ReservationMapper {
    
    /**
     * Converts a CreateReservationRequest to domain objects.
     * 
     * @param request the request DTO
     * @return array containing [CarType, customerName, startDateTime, endDateTime]
     * @throws IllegalArgumentException if car type is invalid
     */
    public Object[] fromCreateRequest(CreateReservationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        
        CarType carType = CarType.fromString(request.getCarType());
        String customerName = request.getCustomerName();
        java.time.LocalDateTime startDateTime = request.getStartDateTime();
        java.time.LocalDateTime endDateTime = request.getEndDateTime();
        
        return new Object[]{carType, customerName, startDateTime, endDateTime};
    }
    
    /**
     * Converts a Reservation domain object to a ReservationResponse DTO.
     * 
     * @param reservation the domain object
     * @return the response DTO
     * @throws IllegalArgumentException if reservation is null
     */
    public ReservationResponse toResponse(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }
        
        return new ReservationResponse(
                reservation.getId().getValue(),
                reservation.getCarType().getValue(),
                reservation.getCustomerName(),
                reservation.getStartDateTime(),
                reservation.getEndDateTime(),
                reservation.getStatus().getValue(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }
    
    /**
     * Converts a ReservationId to an Integer.
     * 
     * @param id the reservation ID
     * @return the integer value
     * @throws IllegalArgumentException if id is null
     */
    public Integer toInteger(ReservationId id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID cannot be null");
        }
        return id.getValue();
    }
    
    /**
     * Converts an Integer to a ReservationId.
     * 
     * @param id the integer value
     * @return the reservation ID
     * @throws IllegalArgumentException if id is null
     */
    public ReservationId toReservationId(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        return new ReservationId(id);
    }
    
    /**
     * Converts a string to a CarType.
     * 
     * @param carTypeString the car type string
     * @return the car type enum
     * @throws IllegalArgumentException if car type is invalid
     */
    public CarType toCarType(String carTypeString) {
        if (carTypeString == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        return CarType.fromString(carTypeString);
    }
    
    /**
     * Converts a string to a ReservationStatus.
     * 
     * @param statusString the status string
     * @return the reservation status enum
     * @throws IllegalArgumentException if status is invalid
     */
    public ReservationStatus toReservationStatus(String statusString) {
        if (statusString == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        return ReservationStatus.fromString(statusString);
    }
}
