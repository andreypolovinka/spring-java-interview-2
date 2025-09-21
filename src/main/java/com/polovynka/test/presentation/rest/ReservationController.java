package com.polovynka.test.presentation.rest;

import com.polovynka.test.application.mapper.ReservationMapper;
import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import com.polovynka.test.domain.model.ReservationId;
import com.polovynka.test.domain.model.ReservationStatus;
import com.polovynka.test.domain.port.in.ReservationUseCase;
import com.polovynka.test.presentation.dto.CreateReservationRequest;
import com.polovynka.test.presentation.dto.ReservationResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for reservation management operations.
 * 
 * <p>This controller provides HTTP endpoints for managing car reservations,
 * following RESTful conventions and Clean Architecture principles.</p>
 */
@RestController
@RequestMapping("/reservations")
@Tag(name = "Reservations", description = "Car reservation management operations")
public class ReservationController {
    
    private final ReservationUseCase reservationUseCase;
    private final ReservationMapper reservationMapper;
    
    @Autowired
    public ReservationController(ReservationUseCase reservationUseCase, ReservationMapper reservationMapper) {
        this.reservationUseCase = reservationUseCase;
        this.reservationMapper = reservationMapper;
    }
    
    @PostMapping
    @Operation(summary = "Create a new reservation", 
               description = "Creates a new car reservation for the specified period")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Reservation created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "409", description = "No cars available for the requested period"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        
        Object[] params = reservationMapper.fromCreateRequest(request);
        CarType carType = (CarType) params[0];
        String customerName = (String) params[1];
        java.time.LocalDateTime startDateTime = (java.time.LocalDateTime) params[2];
        java.time.LocalDateTime endDateTime = (java.time.LocalDateTime) params[3];
        
        Reservation reservation = reservationUseCase.createReservation(
                carType, customerName, startDateTime, endDateTime);
        
        ReservationResponse response = reservationMapper.toResponse(reservation);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get reservation by ID", 
               description = "Retrieves a specific reservation by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservation found"),
        @ApiResponse(responseCode = "404", description = "Reservation not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ReservationResponse> getReservation(
            @Parameter(description = "Reservation ID") @PathVariable Integer id) {
        
        ReservationId reservationId = reservationMapper.toReservationId(id);
        Reservation reservation = reservationUseCase.getReservation(reservationId);
        ReservationResponse response = reservationMapper.toResponse(reservation);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel a reservation", 
               description = "Cancels an active reservation by setting its status to INACTIVE")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservation cancelled successfully"),
        @ApiResponse(responseCode = "404", description = "Reservation not found"),
        @ApiResponse(responseCode = "409", description = "Reservation cannot be cancelled"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ReservationResponse> cancelReservation(
            @Parameter(description = "Reservation ID") @PathVariable Integer id) {
        
        ReservationId reservationId = reservationMapper.toReservationId(id);
        Reservation reservation = reservationUseCase.cancelReservation(reservationId);
        ReservationResponse response = reservationMapper.toResponse(reservation);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get all reservations", 
               description = "Retrieves all reservations in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservations retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        List<Reservation> reservations = reservationUseCase.getAllReservations();
        List<ReservationResponse> responses = reservations.stream()
                .map(reservationMapper::toResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping(params = "carType")
    @Operation(summary = "Get reservations by car type", 
               description = "Retrieves all reservations for a specific car type")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservations retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid car type"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<ReservationResponse>> getReservationsByCarType(
            @Parameter(description = "Car type filter") @RequestParam String carType) {
        
        CarType carTypeEnum = reservationMapper.toCarType(carType);
        List<Reservation> reservations = reservationUseCase.getReservationsByCarType(carTypeEnum);
        List<ReservationResponse> responses = reservations.stream()
                .map(reservationMapper::toResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping(params = "status")
    @Operation(summary = "Get reservations by status", 
               description = "Retrieves all reservations with a specific status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservations retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<ReservationResponse>> getReservationsByStatus(
            @Parameter(description = "Status filter") @RequestParam String status) {
        
        ReservationStatus statusEnum = reservationMapper.toReservationStatus(status);
        List<Reservation> reservations = reservationUseCase.getReservationsByStatus(statusEnum);
        List<ReservationResponse> responses = reservations.stream()
                .map(reservationMapper::toResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responses);
    }
}
