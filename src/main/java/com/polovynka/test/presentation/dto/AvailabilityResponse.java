package com.polovynka.test.presentation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for car availability response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {
    
    @JsonProperty("carType")
    private String carType;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("startDateTime")
    private LocalDateTime startDateTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("endDateTime")
    private LocalDateTime endDateTime;
    
    @JsonProperty("availableCount")
    private Integer availableCount;
    
    @JsonProperty("hasAvailability")
    private Boolean hasAvailability;
    
    // Custom constructor with business logic
    public AvailabilityResponse(String carType, LocalDateTime startDateTime, 
                              LocalDateTime endDateTime, Integer availableCount) {
        this.carType = carType;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.availableCount = availableCount;
        this.hasAvailability = availableCount > 0;
    }
    
    // Custom setter for availableCount to maintain business logic
    public void setAvailableCount(Integer availableCount) {
        this.availableCount = availableCount;
        this.hasAvailability = availableCount > 0;
    }
}
