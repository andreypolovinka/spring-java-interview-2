package com.polovynka.test.domain.model;

import com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class ReservationTest {

    private Reservations jooqPojo;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    @BeforeEach
    void setUp() {
        startDateTime = LocalDateTime.of(2025, 1, 15, 10, 0);
        endDateTime = LocalDateTime.of(2025, 1, 17, 10, 0);
        
        jooqPojo = new Reservations();
        jooqPojo.setId(123);
        jooqPojo.setCarType("SEDAN");
        jooqPojo.setCustomerName("John Doe");
        jooqPojo.setStartDatetime(startDateTime);
        jooqPojo.setEndDatetime(endDateTime);
        jooqPojo.setStatus("ACTIVE");
        jooqPojo.setCreatedAt(LocalDateTime.now());
        jooqPojo.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void shouldCreateReservationFromJooqPojo() {
        // When
        Reservation reservation = new Reservation(jooqPojo);

        // Then
        assertThat(reservation.getId()).isEqualTo(new ReservationId(123));
        assertThat(reservation.getCarType()).isEqualTo(CarType.SEDAN);
        assertThat(reservation.getCustomerName()).isEqualTo("John Doe");
        assertThat(reservation.getStartDateTime()).isEqualTo(startDateTime);
        assertThat(reservation.getEndDateTime()).isEqualTo(endDateTime);
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(reservation.getCreatedAt()).isEqualTo(jooqPojo.getCreatedAt());
        assertThat(reservation.getUpdatedAt()).isEqualTo(jooqPojo.getUpdatedAt());
    }

    @Test
    void shouldThrowExceptionForNullJooqPojo() {
        // When & Then
        assertThatThrownBy(() -> new Reservation(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("JOOQ POJO cannot be null");
    }

    @Test
    void shouldIndicateActiveStatus() {
        // Given
        jooqPojo.setStatus("ACTIVE");
        Reservation reservation = new Reservation(jooqPojo);

        // When & Then
        assertThat(reservation.isActive()).isTrue();
        assertThat(reservation.isInactive()).isFalse();
    }

    @Test
    void shouldIndicateInactiveStatus() {
        // Given
        jooqPojo.setStatus("INACTIVE");
        Reservation reservation = new Reservation(jooqPojo);

        // When & Then
        assertThat(reservation.isActive()).isFalse();
        assertThat(reservation.isInactive()).isTrue();
    }

    @Test
    void shouldDetectOverlapWithSamePeriod() {
        // Given
        Reservation reservation = new Reservation(jooqPojo);
        LocalDateTime overlapStart = LocalDateTime.of(2025, 1, 15, 10, 0);
        LocalDateTime overlapEnd = LocalDateTime.of(2025, 1, 17, 10, 0);

        // When
        boolean overlaps = reservation.overlapsWith(overlapStart, overlapEnd);

        // Then
        assertThat(overlaps).isTrue();
    }

    @Test
    void shouldDetectOverlapWithPartialPeriod() {
        // Given
        Reservation reservation = new Reservation(jooqPojo);
        LocalDateTime overlapStart = LocalDateTime.of(2025, 1, 16, 10, 0);
        LocalDateTime overlapEnd = LocalDateTime.of(2025, 1, 18, 10, 0);

        // When
        boolean overlaps = reservation.overlapsWith(overlapStart, overlapEnd);

        // Then
        assertThat(overlaps).isTrue();
    }

    @Test
    void shouldNotDetectOverlapWithNonOverlappingPeriod() {
        // Given
        Reservation reservation = new Reservation(jooqPojo);
        LocalDateTime nonOverlapStart = LocalDateTime.of(2025, 1, 18, 10, 0);
        LocalDateTime nonOverlapEnd = LocalDateTime.of(2025, 1, 20, 10, 0);

        // When
        boolean overlaps = reservation.overlapsWith(nonOverlapStart, nonOverlapEnd);

        // Then
        assertThat(overlaps).isFalse();
    }

    @Test
    void shouldNotDetectOverlapWithAdjacentPeriod() {
        // Given
        Reservation reservation = new Reservation(jooqPojo);
        LocalDateTime adjacentStart = LocalDateTime.of(2025, 1, 17, 10, 0);
        LocalDateTime adjacentEnd = LocalDateTime.of(2025, 1, 19, 10, 0);

        // When
        boolean overlaps = reservation.overlapsWith(adjacentStart, adjacentEnd);

        // Then
        assertThat(overlaps).isFalse();
    }

    @Test
    void shouldThrowExceptionForInvalidOverlapPeriod() {
        // Given
        Reservation reservation = new Reservation(jooqPojo);
        LocalDateTime invalidStart = LocalDateTime.of(2025, 1, 20, 10, 0);
        LocalDateTime invalidEnd = LocalDateTime.of(2025, 1, 18, 10, 0);

        // When & Then
        assertThatThrownBy(() -> reservation.overlapsWith(invalidStart, invalidEnd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be after start date");
    }

    @Test
    void shouldCancelActiveReservation() {
        // Given
        Reservation reservation = new Reservation(jooqPojo);
        assertThat(reservation.isActive()).isTrue();

        // When
        reservation.cancel();

        // Then
        assertThat(reservation.isInactive()).isTrue();
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.INACTIVE);
        assertThat(jooqPojo.getStatus()).isEqualTo("INACTIVE");
    }

    @Test
    void shouldThrowExceptionWhenCancellingInactiveReservation() {
        // Given
        jooqPojo.setStatus("INACTIVE");
        Reservation reservation = new Reservation(jooqPojo);

        // When & Then
        assertThatThrownBy(reservation::cancel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot cancel an inactive reservation");
    }

    @Test
    void shouldReturnJooqPojo() {
        // Given
        Reservation reservation = new Reservation(jooqPojo);

        // When
        Reservations returnedPojo = reservation.getJooqPojo();

        // Then
        assertThat(returnedPojo).isSameAs(jooqPojo);
    }

    @Test
    void shouldHaveStringRepresentation() {
        // Given
        Reservation reservation = new Reservation(jooqPojo);

        // When
        String stringRep = reservation.toString();

        // Then
        assertThat(stringRep).contains("Reservation{");
        assertThat(stringRep).contains("id=123");
        assertThat(stringRep).contains("carType=SEDAN");
        assertThat(stringRep).contains("customerName='John Doe'");
    }
}
