package com.polovynka.test.presentation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

/**
 * DTO for car availability response.
 */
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
    
    // Default constructor
    public AvailabilityResponse() {
    }
    
    // All-args constructor
    public AvailabilityResponse(String carType, LocalDateTime startDateTime, 
                              LocalDateTime endDateTime, Integer availableCount, Boolean hasAvailability) {
        this.carType = carType;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.availableCount = availableCount;
        this.hasAvailability = hasAvailability;
    }
    
    // Getters and setters
    public String getCarType() {
        return carType;
    }
    
    public void setCarType(String carType) {
        this.carType = carType;
    }
    
    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }
    
    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }
    
    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }
    
    public void setEndDateTime(LocalDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }
    
    public Integer getAvailableCount() {
        return availableCount;
    }
    
    // Custom setter for availableCount to maintain business logic
    public void setAvailableCount(Integer availableCount) {
        this.availableCount = availableCount;
        this.hasAvailability = availableCount > 0;
    }
    
    public Boolean getHasAvailability() {
        return hasAvailability;
    }
    
    public void setHasAvailability(Boolean hasAvailability) {
        this.hasAvailability = hasAvailability;
    }
}
