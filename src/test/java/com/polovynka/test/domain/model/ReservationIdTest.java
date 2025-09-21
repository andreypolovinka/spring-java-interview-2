package com.polovynka.test.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservationIdTest {

    @Test
    void shouldCreateReservationIdWithValidValue() {
        // Given
        Integer validId = 123;

        // When
        ReservationId reservationId = new ReservationId(validId);

        // Then
        assertThat(reservationId.getValue()).isEqualTo(validId);
    }

    @Test
    void shouldCreateReservationIdWithZero() {
        // Given
        Integer zeroId = 0;

        // When
        ReservationId reservationId = new ReservationId(zeroId);

        // Then
        assertThat(reservationId.getValue()).isEqualTo(zeroId);
    }

    @Test
    void shouldThrowExceptionForNullId() {
        // When & Then
        assertThatThrownBy(() -> new ReservationId(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation ID cannot be null");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -100, Integer.MIN_VALUE})
    void shouldThrowExceptionForNegativeId(int negativeId) {
        // When & Then
        assertThatThrownBy(() -> new ReservationId(negativeId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation ID must be non-negative, got: " + negativeId);
    }

    @Test
    void shouldBeEqualWhenSameValue() {
        // Given
        ReservationId id1 = new ReservationId(123);
        ReservationId id2 = new ReservationId(123);

        // When & Then
        assertThat(id1).isEqualTo(id2);
        assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenDifferentValue() {
        // Given
        ReservationId id1 = new ReservationId(123);
        ReservationId id2 = new ReservationId(456);

        // When & Then
        assertThat(id1).isNotEqualTo(id2);
    }

    @Test
    void shouldNotBeEqualWhenDifferentType() {
        // Given
        ReservationId id1 = new ReservationId(123);
        Integer id2 = 123;

        // When & Then
        assertThat(id1).isNotEqualTo(id2);
    }

    @Test
    void shouldHaveStringRepresentation() {
        // Given
        ReservationId id = new ReservationId(123);

        // When
        String stringRep = id.toString();

        // Then
        assertThat(stringRep).isEqualTo("ReservationId{value=123}");
    }
}
