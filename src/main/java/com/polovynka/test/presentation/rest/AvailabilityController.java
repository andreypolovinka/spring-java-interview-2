package com.polovynka.test.presentation.rest;

import com.polovynka.test.application.mapper.AvailabilityMapper;
import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.port.in.AvailabilityUseCase;
import com.polovynka.test.presentation.dto.AvailabilityRequest;
import com.polovynka.test.presentation.dto.AvailabilityResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * REST controller for car availability operations.
 * 
 * <p>This controller provides HTTP endpoints for checking car availability,
 * following RESTful conventions and Clean Architecture principles.</p>
 */
@RestController
@RequestMapping("/availability")
@Tag(name = "Availability", description = "Car availability checking operations")
public class AvailabilityController {
    
    private final AvailabilityUseCase availabilityUseCase;
    private final AvailabilityMapper availabilityMapper;
    
    @Autowired
    // TODO fix this
    public AvailabilityController(@Lazy AvailabilityUseCase availabilityUseCase, AvailabilityMapper availabilityMapper) {
        this.availabilityUseCase = availabilityUseCase;
        this.availabilityMapper = availabilityMapper;
    }
    
    @PostMapping("/check")
    @Operation(summary = "Check car availability", 
               description = "Checks the number of available cars for a specific type and time period")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Availability checked successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "404", description = "Car type not found in inventory"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @Valid @RequestBody AvailabilityRequest request) {
        
        Object[] params = availabilityMapper.fromRequest(request);
        CarType carType = (CarType) params[0];
        java.time.LocalDateTime startDateTime = (java.time.LocalDateTime) params[1];
        java.time.LocalDateTime endDateTime = (java.time.LocalDateTime) params[2];
        
        int availableCount = availabilityUseCase.checkAvailability(
                carType, startDateTime, endDateTime);
        
        AvailabilityResponse response = availabilityMapper.toResponse(
                carType, startDateTime, endDateTime, availableCount);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/check")
    @Operation(summary = "Check car availability (GET)", 
               description = "Checks the number of available cars using query parameters")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Availability checked successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "404", description = "Car type not found in inventory"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AvailabilityResponse> checkAvailabilityGet(
            @Parameter(description = "Car type") @RequestParam String carType,
            @Parameter(description = "Start date time (yyyy-MM-dd'T'HH:mm:ss)") 
            @RequestParam java.time.LocalDateTime startDateTime,
            @Parameter(description = "End date time (yyyy-MM-dd'T'HH:mm:ss)") 
            @RequestParam java.time.LocalDateTime endDateTime) {
        
        CarType carTypeEnum = availabilityMapper.toCarType(carType);
        int availableCount = availabilityUseCase.checkAvailability(
                carTypeEnum, startDateTime, endDateTime);
        
        AvailabilityResponse response = availabilityMapper.toResponse(
                carTypeEnum, startDateTime, endDateTime, availableCount);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/has-availability")
    @Operation(summary = "Check if cars are available", 
               description = "Checks if there are any cars available for a specific type and time period")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Availability checked successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "404", description = "Car type not found in inventory"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Boolean> hasAvailableCars(
            @Parameter(description = "Car type") @RequestParam String carType,
            @Parameter(description = "Start date time (yyyy-MM-dd'T'HH:mm:ss)") 
            @RequestParam java.time.LocalDateTime startDateTime,
            @Parameter(description = "End date time (yyyy-MM-dd'T'HH:mm:ss)") 
            @RequestParam java.time.LocalDateTime endDateTime,
            @Parameter(description = "Number of cars needed") @RequestParam(defaultValue = "1") int requestedCount) {
        
        CarType carTypeEnum = availabilityMapper.toCarType(carType);
        boolean hasAvailability = availabilityUseCase.hasAvailableCars(
                carTypeEnum, startDateTime, endDateTime, requestedCount);
        
        return ResponseEntity.ok(hasAvailability);
    }
}
