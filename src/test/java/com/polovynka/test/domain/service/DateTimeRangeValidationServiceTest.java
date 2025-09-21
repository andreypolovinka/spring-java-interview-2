package com.polovynka.test.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("DateTimeRangeValidationService")
class DateTimeRangeValidationServiceTest {
    
    private DateTimeRangeValidationService validationService;
    private LocalDateTime baseTime;
    
    @BeforeEach
    void setUp() {
        validationService = new DateTimeRangeValidationService();
        baseTime = LocalDateTime.now().plusHours(2); // Ensure future time
    }
    
    @Nested
    @DisplayName("validateDateTimeRange")
    class ValidateDateTimeRange {
        
        @Test
        @DisplayName("should pass validation for valid date range")
        void shouldPassValidationForValidDateRange() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // When & Then - should not throw exception
            validationService.validateDateTimeRange(startTime, endTime);
        }
        
        @Test
        @DisplayName("should throw exception when start date is null")
        void shouldThrowExceptionWhenStartDateIsNull() {
            // Given
            LocalDateTime endTime = baseTime.plusHours(3);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateDateTimeRange(null, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date time cannot be null");
        }
        
        @Test
        @DisplayName("should throw exception when end date is null")
        void shouldThrowExceptionWhenEndDateIsNull() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateDateTimeRange(startTime, null))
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
            assertThatThrownBy(() -> validationService.validateDateTimeRange(startTime, endTime))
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
            assertThatThrownBy(() -> validationService.validateDateTimeRange(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be after start date");
        }
        
        @Test
        @DisplayName("should throw exception when duration is less than 1 hour")
        void shouldThrowExceptionWhenDurationIsLessThan1Hour() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusMinutes(30); // 30 minutes duration
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateDuration(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation must be at least 1 hours long");
        }
        
        @Test
        @DisplayName("should throw exception when duration exceeds 30 days")
        void shouldThrowExceptionWhenDurationExceeds30Days() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            LocalDateTime endTime = baseTime.plusDays(31); // 31 days duration
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateDateTimeRange(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation cannot exceed 30 days");
        }
        
        @Test
        @DisplayName("should throw exception when start date is in the past")
        void shouldThrowExceptionWhenStartDateIsInThePast() {
            // Given
            LocalDateTime startTime = LocalDateTime.now().minusHours(1); // 1 hour ago
            LocalDateTime endTime = LocalDateTime.now().plusHours(1);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateDateTimeRange(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation must start at least 1 hours in the future");
        }
        
        @Test
        @DisplayName("should pass validation for exactly 1 hour duration")
        void shouldPassValidationForExactly1HourDuration() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(1); // Exactly 1 hour
            
            // When & Then - should not throw exception
            validationService.validateDateTimeRange(startTime, endTime);
        }
        
        @Test
        @DisplayName("should pass validation for exactly 30 days duration")
        void shouldPassValidationForExactly30DaysDuration() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusDays(30); // Exactly 30 days
            
            // When & Then - should not throw exception
            validationService.validateDateTimeRange(startTime, endTime);
        }
    }
    
    @Nested
    @DisplayName("validateEndAfterStart")
    class ValidateEndAfterStart {
        
        @Test
        @DisplayName("should pass validation when end is after start")
        void shouldPassValidationWhenEndIsAfterStart() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(1);
            
            // When & Then - should not throw exception
            validationService.validateEndAfterStart(startTime, endTime);
        }
        
        @Test
        @DisplayName("should throw exception when end is before start")
        void shouldThrowExceptionWhenEndIsBeforeStart() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            LocalDateTime endTime = baseTime;
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateEndAfterStart(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be after start date");
        }
        
        @Test
        @DisplayName("should throw exception when end equals start")
        void shouldThrowExceptionWhenEndEqualsStart() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime;
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateEndAfterStart(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be after start date");
        }
    }
    
    @Nested
    @DisplayName("validateDuration")
    class ValidateDuration {
        
        @Test
        @DisplayName("should pass validation for valid duration")
        void shouldPassValidationForValidDuration() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2);
            
            // When & Then - should not throw exception
            validationService.validateDuration(startTime, endTime);
        }
        
        @Test
        @DisplayName("should throw exception when duration is negative")
        void shouldThrowExceptionWhenDurationIsNegative() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            LocalDateTime endTime = baseTime;
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateDuration(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Duration must be positive");
        }
        
        @Test
        @DisplayName("should throw exception when duration is zero")
        void shouldThrowExceptionWhenDurationIsZero() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime;
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateDuration(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Duration must be positive");
        }
        
        @Test
        @DisplayName("should throw exception when duration is less than 1 hour")
        void shouldThrowExceptionWhenDurationIsLessThan1Hour() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusMinutes(30);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateDuration(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation must be at least 1 hours long");
        }
        
        @Test
        @DisplayName("should throw exception when duration exceeds 30 days")
        void shouldThrowExceptionWhenDurationExceeds30Days() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusDays(31);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateDuration(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation cannot exceed 30 days");
        }
    }
    
    @Nested
    @DisplayName("validateFutureDate")
    class ValidateFutureDate {
        
        @Test
        @DisplayName("should pass validation for future date")
        void shouldPassValidationForFutureDate() {
            // Given
            LocalDateTime futureTime = baseTime;
            
            // When & Then - should not throw exception
            validationService.validateFutureDate(futureTime);
        }
        
        @Test
        @DisplayName("should throw exception when date is in the past")
        void shouldThrowExceptionWhenDateIsInThePast() {
            // Given
            LocalDateTime pastTime = baseTime.minusHours(1);
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateFutureDate(pastTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation must start at least 1 hours in the future");
        }
        
        @Test
        @DisplayName("should throw exception when date is too close to now")
        void shouldThrowExceptionWhenDateIsTooCloseToNow() {
            // Given
            LocalDateTime tooCloseTime = LocalDateTime.now().plusMinutes(30); // Less than 1 hour advance
            
            // When & Then
            assertThatThrownBy(() -> validationService.validateFutureDate(tooCloseTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation must start at least 1 hours in the future");
        }
    }
    
    @Nested
    @DisplayName("rangesOverlap")
    class RangesOverlap {
        
        @Test
        @DisplayName("should return true when ranges overlap")
        void shouldReturnTrueWhenRangesOverlap() {
            // Given
            LocalDateTime start1 = baseTime;
            LocalDateTime end1 = baseTime.plusHours(2);
            LocalDateTime start2 = baseTime.plusHours(1);
            LocalDateTime end2 = baseTime.plusHours(3);
            
            // When
            boolean overlaps = validationService.rangesOverlap(start1, end1, start2, end2);
            
            // Then
            assertThat(overlaps).isTrue();
        }
        
        @Test
        @DisplayName("should return false when ranges do not overlap")
        void shouldReturnFalseWhenRangesDoNotOverlap() {
            // Given
            LocalDateTime start1 = baseTime;
            LocalDateTime end1 = baseTime.plusHours(1);
            LocalDateTime start2 = baseTime.plusHours(2);
            LocalDateTime end2 = baseTime.plusHours(3);
            
            // When
            boolean overlaps = validationService.rangesOverlap(start1, end1, start2, end2);
            
            // Then
            assertThat(overlaps).isFalse();
        }
        
        @Test
        @DisplayName("should return false when one range ends exactly when another starts")
        void shouldReturnFalseWhenOneRangeEndsExactlyWhenAnotherStarts() {
            // Given
            LocalDateTime start1 = baseTime;
            LocalDateTime end1 = baseTime.plusHours(1);
            LocalDateTime start2 = baseTime.plusHours(1);
            LocalDateTime end2 = baseTime.plusHours(2);
            
            // When
            boolean overlaps = validationService.rangesOverlap(start1, end1, start2, end2);
            
            // Then
            assertThat(overlaps).isFalse();
        }
        
        @Test
        @DisplayName("should throw exception when any parameter is null")
        void shouldThrowExceptionWhenAnyParameterIsNull() {
            // Given
            LocalDateTime start1 = baseTime;
            LocalDateTime end1 = baseTime.plusHours(1);
            LocalDateTime start2 = baseTime.plusHours(1);
            LocalDateTime end2 = baseTime.plusHours(2);
            
            // When & Then
            assertThatThrownBy(() -> validationService.rangesOverlap(null, end1, start2, end2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start1 cannot be null");
            
            assertThatThrownBy(() -> validationService.rangesOverlap(start1, null, start2, end2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End1 cannot be null");
            
            assertThatThrownBy(() -> validationService.rangesOverlap(start1, end1, null, end2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start2 cannot be null");
            
            assertThatThrownBy(() -> validationService.rangesOverlap(start1, end1, start2, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End2 cannot be null");
        }
    }
    
    @Nested
    @DisplayName("calculateDuration")
    class CalculateDuration {
        
        @Test
        @DisplayName("should calculate correct duration")
        void shouldCalculateCorrectDuration() {
            // Given
            LocalDateTime startTime = baseTime;
            LocalDateTime endTime = baseTime.plusHours(2).plusMinutes(30);
            
            // When
            Duration duration = validationService.calculateDuration(startTime, endTime);
            
            // Then
            assertThat(duration).isEqualTo(Duration.ofHours(2).plusMinutes(30));
        }
        
        @Test
        @DisplayName("should throw exception when end is before start")
        void shouldThrowExceptionWhenEndIsBeforeStart() {
            // Given
            LocalDateTime startTime = baseTime.plusHours(1);
            LocalDateTime endTime = baseTime;
            
            // When & Then
            assertThatThrownBy(() -> validationService.calculateDuration(startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be after start date");
        }
    }
    
    @Nested
    @DisplayName("getter methods")
    class GetterMethods {
        
        @Test
        @DisplayName("should return correct minimum reservation duration")
        void shouldReturnCorrectMinimumReservationDuration() {
            // When
            Duration minDuration = validationService.getMinReservationDuration();
            
            // Then
            assertThat(minDuration).isEqualTo(Duration.ofHours(1));
        }
        
        @Test
        @DisplayName("should return correct maximum reservation duration")
        void shouldReturnCorrectMaximumReservationDuration() {
            // When
            Duration maxDuration = validationService.getMaxReservationDuration();
            
            // Then
            assertThat(maxDuration).isEqualTo(Duration.ofDays(30));
        }
        
        @Test
        @DisplayName("should return correct minimum advance booking")
        void shouldReturnCorrectMinimumAdvanceBooking() {
            // When
            Duration minAdvance = validationService.getMinAdvanceBooking();
            
            // Then
            assertThat(minAdvance).isEqualTo(Duration.ofHours(1));
        }
    }
}
