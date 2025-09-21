package com.polovynka.test.application.mapper;

import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.presentation.dto.AvailabilityRequest;
import com.polovynka.test.presentation.dto.AvailabilityResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between availability DTOs and domain objects.
 */
@Component
public class AvailabilityMapper {
    
    /**
     * Converts an AvailabilityRequest to domain objects.
     * 
     * @param request the request DTO
     * @return array containing [CarType, startDateTime, endDateTime]
     * @throws IllegalArgumentException if car type is invalid
     */
    public Object[] fromRequest(AvailabilityRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        
        CarType carType = CarType.fromString(request.getCarType());
        java.time.LocalDateTime startDateTime = request.getStartDateTime();
        java.time.LocalDateTime endDateTime = request.getEndDateTime();
        
        return new Object[]{carType, startDateTime, endDateTime};
    }
    
    /**
     * Converts domain objects to an AvailabilityResponse.
     * 
     * @param carType the car type
     * @param startDateTime the start date time
     * @param endDateTime the end date time
     * @param availableCount the available count
     * @return the response DTO
     * @throws IllegalArgumentException if any parameter is null
     */
    public AvailabilityResponse toResponse(CarType carType,
                                         java.time.LocalDateTime startDateTime,
                                         java.time.LocalDateTime endDateTime,
                                         int availableCount) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        if (startDateTime == null) {
            throw new IllegalArgumentException("Start date time cannot be null");
        }
        if (endDateTime == null) {
            throw new IllegalArgumentException("End date time cannot be null");
        }
        
        return new AvailabilityResponse(
                carType.getValue(),
                startDateTime,
                endDateTime,
                availableCount
        );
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
}
