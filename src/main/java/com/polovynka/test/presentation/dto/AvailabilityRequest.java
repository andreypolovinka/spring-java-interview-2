package com.polovynka.test.presentation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * DTO for checking car availability request.
 */
public class AvailabilityRequest {
    
    @NotNull(message = "Car type is required")
    @JsonProperty("carType")
    private String carType;
    
    @NotNull(message = "Start date time is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("startDateTime")
    private LocalDateTime startDateTime;
    
    @NotNull(message = "End date time is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("endDateTime")
    private LocalDateTime endDateTime;
    
    // Default constructor
    public AvailabilityRequest() {
    }
    
    // All-args constructor
    public AvailabilityRequest(String carType, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        this.carType = carType;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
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
}
