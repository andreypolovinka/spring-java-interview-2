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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("AvailabilityCalculator")
class AvailabilityCalculatorTest {
    
    private AvailabilityCalculator availabilityCalculator;
    private CarInventoryItem inventory;
    private LocalDateTime baseTime;
    
    @BeforeEach
    void setUp() {
        availabilityCalculator = new AvailabilityCalculator();
        baseTime = LocalDateTime.of(2025, 1, 15, 10, 0);
        
        // Create inventory with 5 SEDAN cars
        CarInventory carInventoryPojo = new CarInventory();
        carInventoryPojo.setId(1);
        carInventoryPojo.setCarType("SEDAN");
        carInventoryPojo.setTotalCount(5);
        carInventoryPojo.setCreatedAt(baseTime.minusDays(1));
        carInventoryPojo.setUpdatedAt(baseTime.minusDays(1));
        
        inventory = new CarInventoryItem(carInventoryPojo);
    }
    
    @Nested
    @DisplayName("calculateAvailableCount")
    class CalculateAvailableCount {
        
        @Test
        @DisplayName("should return total count when no reservations exist")
        void shouldReturnTotalCountWhenNoReservationsExist() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When
            int availableCount = availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations);
            
            // Then
            assertThat(availableCount).isEqualTo(5);
        }
        
        @Test
        @DisplayName("should subtract overlapping reservations from total count")
        void shouldSubtractOverlappingReservationsFromTotalCount() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create overlapping reservation
            Reservation overlappingReservation = createReservation(1, "SEDAN", "John Doe",
                baseTime.plusMinutes(30), baseTime.plusHours(1), "ACTIVE");
            
            List<Reservation> activeReservations = Arrays.asList(overlappingReservation);
            
            // When
            int availableCount = availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations);
            
            // Then
            assertThat(availableCount).isEqualTo(4);
        }
        
        @Test
        @DisplayName("should handle multiple overlapping reservations")
        void shouldHandleMultipleOverlappingReservations() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create multiple overlapping reservations
            Reservation reservation1 = createReservation(1, "SEDAN", "John Doe",
                baseTime.plusMinutes(30), baseTime.plusHours(1), "ACTIVE");
            Reservation reservation2 = createReservation(2, "SEDAN", "Jane Smith",
                baseTime.plusMinutes(45), baseTime.plusHours(1).plusMinutes(30), "ACTIVE");
            
            List<Reservation> activeReservations = Arrays.asList(reservation1, reservation2);
            
            // When
            int availableCount = availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations);
            
            // Then
            assertThat(availableCount).isEqualTo(3);
        }
        
        @Test
        @DisplayName("should ignore non-overlapping reservations")
        void shouldIgnoreNonOverlappingReservations() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create non-overlapping reservation
            Reservation nonOverlappingReservation = createReservation(1, "SEDAN", "John Doe",
                baseTime.plusHours(3), baseTime.plusHours(5), "ACTIVE");
            
            List<Reservation> activeReservations = Arrays.asList(nonOverlappingReservation);
            
            // When
            int availableCount = availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations);
            
            // Then
            assertThat(availableCount).isEqualTo(5);
        }
        
        @Test
        @DisplayName("should ignore inactive reservations")
        void shouldIgnoreInactiveReservations() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create inactive overlapping reservation
            Reservation inactiveReservation = createReservation(1, "SEDAN", "John Doe",
                baseTime.plusMinutes(30), baseTime.plusHours(1), "INACTIVE");
            
            List<Reservation> activeReservations = Arrays.asList(inactiveReservation);
            
            // When
            int availableCount = availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations);
            
            // Then
            assertThat(availableCount).isEqualTo(5);
        }
        
        @Test
        @DisplayName("should return zero when all cars are reserved")
        void shouldReturnZeroWhenAllCarsAreReserved() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create 5 overlapping reservations (all cars reserved)
            List<Reservation> activeReservations = Arrays.asList(
                createReservation(1, "SEDAN", "John Doe", baseTime.plusMinutes(30), baseTime.plusHours(1), "ACTIVE"),
                createReservation(2, "SEDAN", "Jane Smith", baseTime.plusMinutes(45), baseTime.plusHours(1).plusMinutes(30), "ACTIVE"),
                createReservation(3, "SEDAN", "Bob Johnson", baseTime.plusMinutes(15), baseTime.plusHours(2), "ACTIVE"),
                createReservation(4, "SEDAN", "Alice Brown", baseTime, baseTime.plusHours(1), "ACTIVE"),
                createReservation(5, "SEDAN", "Charlie Wilson", baseTime.plusMinutes(20), baseTime.plusHours(1).plusMinutes(45), "ACTIVE")
            );
            
            // When
            int availableCount = availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations);
            
            // Then
            assertThat(availableCount).isEqualTo(0);
        }
        
        @Test
        @DisplayName("should handle edge case where reservation ends exactly when period starts")
        void shouldHandleEdgeCaseWhereReservationEndsExactlyWhenPeriodStarts() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create reservation that ends exactly when our period starts
            Reservation edgeReservation = createReservation(1, "SEDAN", "John Doe",
                baseTime.minusHours(1), baseTime, "ACTIVE");
            
            List<Reservation> activeReservations = Arrays.asList(edgeReservation);
            
            // When
            int availableCount = availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations);
            
            // Then
            assertThat(availableCount).isEqualTo(5); // No overlap
        }
        
        @Test
        @DisplayName("should handle edge case where reservation starts exactly when period ends")
        void shouldHandleEdgeCaseWhereReservationStartsExactlyWhenPeriodEnds() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create reservation that starts exactly when our period ends
            Reservation edgeReservation = createReservation(1, "SEDAN", "John Doe",
                baseTime.plusHours(2), baseTime.plusHours(4), "ACTIVE");
            
            List<Reservation> activeReservations = Arrays.asList(edgeReservation);
            
            // When
            int availableCount = availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations);
            
            // Then
            assertThat(availableCount).isEqualTo(5); // No overlap
        }
    }
    
    @Nested
    @DisplayName("hasAvailableCars")
    class HasAvailableCars {
        
        @Test
        @DisplayName("should return true when cars are available")
        void shouldReturnTrueWhenCarsAreAvailable() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When
            boolean hasAvailable = availabilityCalculator.hasAvailableCars(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations, 1);
            
            // Then
            assertThat(hasAvailable).isTrue();
        }
        
        @Test
        @DisplayName("should return false when no cars are available")
        void shouldReturnFalseWhenNoCarsAreAvailable() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create 5 overlapping reservations (all cars reserved)
            List<Reservation> activeReservations = Arrays.asList(
                createReservation(1, "SEDAN", "John Doe", baseTime.plusMinutes(30), baseTime.plusHours(1), "ACTIVE"),
                createReservation(2, "SEDAN", "Jane Smith", baseTime.plusMinutes(45), baseTime.plusHours(1).plusMinutes(30), "ACTIVE"),
                createReservation(3, "SEDAN", "Bob Johnson", baseTime.plusMinutes(15), baseTime.plusHours(2), "ACTIVE"),
                createReservation(4, "SEDAN", "Alice Brown", baseTime, baseTime.plusHours(1), "ACTIVE"),
                createReservation(5, "SEDAN", "Charlie Wilson", baseTime.plusMinutes(20), baseTime.plusHours(1).plusMinutes(45), "ACTIVE")
            );
            
            // When
            boolean hasAvailable = availabilityCalculator.hasAvailableCars(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations, 1);
            
            // Then
            assertThat(hasAvailable).isFalse();
        }
        
        @Test
        @DisplayName("should return true when requesting fewer cars than available")
        void shouldReturnTrueWhenRequestingFewerCarsThanAvailable() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create 2 overlapping reservations (3 cars still available)
            List<Reservation> activeReservations = Arrays.asList(
                createReservation(1, "SEDAN", "John Doe", baseTime.plusMinutes(30), baseTime.plusHours(1), "ACTIVE"),
                createReservation(2, "SEDAN", "Jane Smith", baseTime.plusMinutes(45), baseTime.plusHours(1).plusMinutes(30), "ACTIVE")
            );
            
            // When
            boolean hasAvailable = availabilityCalculator.hasAvailableCars(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations, 2);
            
            // Then
            assertThat(hasAvailable).isTrue();
        }
        
        @Test
        @DisplayName("should return false when requesting more cars than available")
        void shouldReturnFalseWhenRequestingMoreCarsThanAvailable() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // Create 2 overlapping reservations (3 cars available)
            List<Reservation> activeReservations = Arrays.asList(
                createReservation(1, "SEDAN", "John Doe", baseTime.plusMinutes(30), baseTime.plusHours(1), "ACTIVE"),
                createReservation(2, "SEDAN", "Jane Smith", baseTime.plusMinutes(45), baseTime.plusHours(1).plusMinutes(30), "ACTIVE")
            );
            
            // When
            boolean hasAvailable = availabilityCalculator.hasAvailableCars(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations, 4);
            
            // Then
            assertThat(hasAvailable).isFalse();
        }
    }
    
    @Nested
    @DisplayName("validation")
    class Validation {
        
        @Test
        @DisplayName("should throw exception when car type is null")
        void shouldThrowExceptionWhenCarTypeIsNull() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When & Then
            assertThatThrownBy(() -> availabilityCalculator.calculateAvailableCount(
                null, startTime, endTime, inventory, activeReservations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Car type cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when start date is null")
        void shouldThrowExceptionWhenStartDateIsNull() {
            // Given
            LocalDateTime endTime = baseTime.plusHours(2);
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When & Then
            assertThatThrownBy(() -> availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, null, endTime, inventory, activeReservations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date time cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when end date is null")
        void shouldThrowExceptionWhenEndDateIsNull() {
            // Given
            LocalDateTime startTime = baseTime;
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When & Then
            assertThatThrownBy(() -> availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, null, inventory, activeReservations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date time cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when inventory is null")
        void shouldThrowExceptionWhenInventoryIsNull() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When & Then
            assertThatThrownBy(() -> availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, null, activeReservations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Inventory cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when active reservations list is null")
        void shouldThrowExceptionWhenActiveReservationsListIsNull() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // When & Then
            assertThatThrownBy(() -> availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Active reservations list cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when end date is before start date")
        void shouldThrowExceptionWhenEndDateIsBeforeStartDate() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.minusHours(1);
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When & Then
            assertThatThrownBy(() -> availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be after start date");
        }
        
        @Test
        @DisplayName("should throw exception when end date equals start date")
        void shouldThrowExceptionWhenEndDateEqualsStartDate() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime;
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When & Then
            assertThatThrownBy(() -> availabilityCalculator.calculateAvailableCount(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be after start date");
        }
        
        @Test
        @DisplayName("should throw exception when inventory car type does not match")
        void shouldThrowExceptionWhenInventoryCarTypeDoesNotMatch() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When & Then
            assertThatThrownBy(() -> availabilityCalculator.calculateAvailableCount(
                CarType.SUV, startTime, endTime, inventory, activeReservations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Inventory car type does not match requested car type");
        }
        
        @Test
        @DisplayName("should throw exception when requested count is less than 1")
        void shouldThrowExceptionWhenRequestedCountIsLessThan1() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            List<Reservation> activeReservations = Collections.emptyList();
            
            // When & Then
            assertThatThrownBy(() -> availabilityCalculator.hasAvailableCars(
                CarType.SEDAN, startTime, endTime, inventory, activeReservations, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Requested count must be at least 1, got: 0");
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
