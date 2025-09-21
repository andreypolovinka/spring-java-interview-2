package com.polovynka.test.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservationStatusTest {

    @Test
    void shouldCreateReservationStatusFromValidString() {
        // Given & When
        ReservationStatus active = ReservationStatus.fromString("ACTIVE");
        ReservationStatus inactive = ReservationStatus.fromString("INACTIVE");

        // Then
        assertThat(active).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(inactive).isEqualTo(ReservationStatus.INACTIVE);
    }

    @Test
    void shouldCreateReservationStatusCaseInsensitive() {
        // Given & When
        ReservationStatus active = ReservationStatus.fromString("active");
        ReservationStatus inactive = ReservationStatus.fromString("InActive");

        // Then
        assertThat(active).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(inactive).isEqualTo(ReservationStatus.INACTIVE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"PENDING", "CANCELLED", "COMPLETED"})
    void shouldThrowExceptionForInvalidReservationStatus(String invalidStatus) {
        // When & Then
        assertThatThrownBy(() -> ReservationStatus.fromString(invalidStatus))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid reservation status: " + invalidStatus);
    }

    @Test
    void shouldThrowExceptionForEmptyString() {
        // When & Then
        assertThatThrownBy(() -> ReservationStatus.fromString(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation status cannot be empty");
    }

    @Test
    void shouldThrowExceptionForNullReservationStatus() {
        // When & Then
        assertThatThrownBy(() -> ReservationStatus.fromString(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation status cannot be null");
    }

    @Test
    void shouldReturnStringValue() {
        // Given
        ReservationStatus active = ReservationStatus.ACTIVE;
        ReservationStatus inactive = ReservationStatus.INACTIVE;

        // When & Then
        assertThat(active.getValue()).isEqualTo("ACTIVE");
        assertThat(inactive.getValue()).isEqualTo("INACTIVE");
    }

    @Test
    void shouldReturnAllValidStatuses() {
        // When
        ReservationStatus[] allStatuses = ReservationStatus.values();

        // Then
        assertThat(allStatuses).containsExactly(ReservationStatus.ACTIVE, ReservationStatus.INACTIVE);
    }
}
