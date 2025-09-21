package com.polovynka.test.domain.service;

import com.polovynka.test.domain.model.CarInventoryItem;
import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory;
import com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@DisplayName("ReservationValidationService")
class ReservationValidationServiceTest {
    
    private ReservationValidationService validationService;
    private AvailabilityCalculator mockAvailabilityCalculator;
    private CarInventoryItem inventory;
    private LocalDateTime baseTime;
    
    @BeforeEach
    void setUp() {
        mockAvailabilityCalculator = mock(AvailabilityCalculator.class);
        validationService = new ReservationValidationService(mockAvailabilityCalculator);
        baseTime = LocalDateTime.now().plusHours(2); // Ensure future time
        
        // Create inventory with 5 SEDAN cars
        CarInventory carInventoryPojo = new CarInventory();
        carInventoryPojo.setId(1);
        carInventoryPojo.setCarType("SEDAN");
        carInventoryPojo.setTotalCount(5);
        carInventoryPojo.setCreatedAt(baseTime.minusDays(1));
        carInventoryPojo.setUpdatedAt(baseTime.minusDays(1));
        
        inventory = new CarInventoryItem(carInventoryPojo);
        
        // Mock availability calculator to return true by default
        when(mockAvailabilityCalculator.hasAvailableCars(any(), any(), any(), any(), any(), anyInt()))
            .thenReturn(true);
    }
    
    @Nested
    @DisplayName("validateReservationRequest")
    class ValidateReservationRequest {
        
        @Test
        @DisplayName("should pass validation for valid request")
        void shouldPassValidationForValidRequest() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // When & Then - should not throw exception
            validationService.validateReservationRequest(
                CarType.SEDAN, "John Doe", startTime, endTime, inventory, Collections.emptyList());
        }
        
        @Test
        @DisplayName("should throw exception when car type is null")
        void shouldThrowExceptionWhenCarTypeIsNull() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            LocalDateTime endTime = baseTime.plusHours(3);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                null, "John Doe", startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Car type cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when customer name is null")
        void shouldThrowExceptionWhenCustomerNameIsNull() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            LocalDateTime endTime = baseTime.plusHours(3);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, null, startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Customer name cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when customer name is empty")
        void shouldThrowExceptionWhenCustomerNameIsEmpty() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            LocalDateTime endTime = baseTime.plusHours(3);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "", startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Customer name cannot be empty");
        }
        
        @Test
        @DisplayName("should throw exception when customer name is only whitespace")
        void shouldThrowExceptionWhenCustomerNameIsOnlyWhitespace() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            LocalDateTime endTime = baseTime.plusHours(3);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "   ", startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Customer name cannot be empty");
        }
        
        @Test
        @DisplayName("should throw exception when customer name exceeds 255 characters")
        void shouldThrowExceptionWhenCustomerNameExceeds255Characters() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            LocalDateTime endTime = baseTime.plusHours(3);
            String longName = "a".repeat(256);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, longName, startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Customer name cannot exceed 255 characters");
        }
        
        @Test
        @DisplayName("should throw exception when start date is null")
        void shouldThrowExceptionWhenStartDateIsNull() {
            // Given
            LocalDateTime endTime = baseTime.plusHours(3);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "John Doe", null, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date time cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when end date is null")
        void shouldThrowExceptionWhenEndDateIsNull() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "John Doe", startTime, null, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date time cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when end date is before start date")
        void shouldThrowExceptionWhenEndDateIsBeforeStartDate() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(2);
            LocalDateTime endTime = baseTime;
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "John Doe", startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be after start date");
        }
        
        @Test
        @DisplayName("should throw exception when end date equals start date")
        void shouldThrowExceptionWhenEndDateEqualsStartDate() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime;
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "John Doe", startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be after start date");
        }
        
        @Test
        @DisplayName("should throw exception when reservation duration is less than 1 hour")
        void shouldThrowExceptionWhenReservationDurationIsLessThan1Hour() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusMinutes(30); // 30 minutes duration
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "John Doe", startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation must be at least 1 hour long");
        }
        
        @Test
        @DisplayName("should throw exception when reservation duration exceeds 30 days")
        void shouldThrowExceptionWhenReservationDurationExceeds30Days() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusDays(31); // 31 days duration
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "John Doe", startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation cannot exceed 30 days");
        }
        
        @Test
        @DisplayName("should throw exception when reservation is in the past")
        void shouldThrowExceptionWhenReservationIsInThePast() {
            // Given
            LocalDateTime startTime = LocalDateTime.now().minusHours(1); // 1 hour ago
            LocalDateTime endTime = LocalDateTime.now().plusHours(1);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "John Doe", startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation must be for a future date");
        }
        
        @Test
        @DisplayName("should throw exception when no cars are available")
        void shouldThrowExceptionWhenNoCarsAreAvailable() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Mock availability calculator to return false
            when(mockAvailabilityCalculator.hasAvailableCars(any(), any(), any(), any(), any(), anyInt()))
                .thenReturn(false);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateReservationRequest(
                CarType.SEDAN, "John Doe", startTime, endTime, inventory, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No SEDAN cars available for the period");
        }
    }
    
    @Nested
    @DisplayName("validateCancellation")
    class ValidateCancellation {
        
        @Test
        @DisplayName("should pass validation for active reservation")
        void shouldPassValidationForActiveReservation() {
            // Given
            Reservation activeReservation = createReservation(1, "SEDAN", "John Doe",
                baseTime.plusHours(1), baseTime.plusHours(3), "ACTIVE");
            
            // When & Then - should not throw exception
            validationService.validateCancellation(activeReservation);
        }
        
        @Test
        @DisplayName("should throw exception when reservation is null")
        void shouldThrowExceptionWhenReservationIsNull() {
            // When & Then
            assertThatThrownBy(() -> validationService.validateCancellation(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when reservation is inactive")
        void shouldThrowExceptionWhenReservationIsInactive() {
            // Given
            Reservation inactiveReservation = createReservation(1, "SEDAN", "John Doe",
                baseTime.plusHours(1), baseTime.plusHours(3), "INACTIVE");
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateCancellation(inactiveReservation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot cancel an inactive reservation");
        }
    }
    
    @Nested
    @DisplayName("constructor")
    class Constructor {
        
        @Test
        @DisplayName("should throw exception when availability calculator is null")
        void shouldThrowExceptionWhenAvailabilityCalculatorIsNull() {
            // When & Then
            assertThatThrownBy(() -> new ReservationValidationService(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Availability calculator cannot be null");
        }
    }
    
    private Reservation createReservation(int id, String carType, String customerName,
                                        LocalDateTime startDateTime, LocalDateTime endDateTime, String status) {
        Reservations reservationPojo = new Reservations();
        reservationPojo.setId(id);
        reservationPojo.setCarType(carType);
        reservationPojo.setCustomerName(customerName);
        reservationPojo.setStartDatetime(startDateTime);
        reservationPojo.setEndDatetime(endDateTime);
        reservationPojo.setStatus(status);
        reservationPojo.setCreatedAt(startDateTime.minusHours(1));
        reservationPojo.setUpdatedAt(startDateTime.minusHours(1));
        
        return new Reservation(reservationPojo);
    }
}
