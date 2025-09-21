package com.polovynka.test.presentation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for creating a new reservation request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateReservationRequest {
    
    @NotNull(message = "Car type is required")
    @JsonProperty("carType")
    private String carType;
    
    @NotBlank(message = "Customer name is required")
    @JsonProperty("customerName")
    private String customerName;
    
    @NotNull(message = "Start date time is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("startDateTime")
    private LocalDateTime startDateTime;
    
    @NotNull(message = "End date time is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("endDateTime")
    private LocalDateTime endDateTime;
}
