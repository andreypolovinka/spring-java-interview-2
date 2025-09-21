package com.polovynka.test.domain.model;

import com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing a car reservation.
 * 
 * <p>This class wraps the JOOQ POJO and adds domain-specific behavior
 * and validation. It provides business logic for reservation management
 * while maintaining a clean separation from persistence concerns.</p>
 */
public final class Reservation {
    private final Reservations jooqPojo;

    /**
     * Creates a new Reservation from a JOOQ POJO.
     * 
     * @param jooqPojo the JOOQ POJO containing reservation data
     * @throws IllegalArgumentException if the POJO is null
     */
    public Reservation(Reservations jooqPojo) {
        if (jooqPojo == null) {
            throw new IllegalArgumentException("JOOQ POJO cannot be null");
        }
        this.jooqPojo = jooqPojo;
    }

    /**
     * Gets the reservation ID.
     * 
     * @return the reservation ID as a value object
     */
    public ReservationId getId() {
        return new ReservationId(jooqPojo.getId());
    }

    /**
     * Gets the car type.
     * 
     * @return the car type as a domain enum
     */
    public CarType getCarType() {
        return CarType.fromString(jooqPojo.getCarType());
    }

    /**
     * Gets the customer name.
     * 
     * @return the customer name
     */
    public String getCustomerName() {
        return jooqPojo.getCustomerName();
    }

    /**
     * Gets the start date and time.
     * 
     * @return the start date and time
     */
    public LocalDateTime getStartDateTime() {
        return jooqPojo.getStartDatetime();
    }

    /**
     * Gets the end date and time.
     * 
     * @return the end date and time
     */
    public LocalDateTime getEndDateTime() {
        return jooqPojo.getEndDatetime();
    }

    /**
     * Gets the reservation status.
     * 
     * @return the reservation status as a domain enum
     */
    public ReservationStatus getStatus() {
        return ReservationStatus.fromString(jooqPojo.getStatus());
    }

    /**
     * Gets the creation timestamp.
     * 
     * @return when the reservation was created
     */
    public LocalDateTime getCreatedAt() {
        return jooqPojo.getCreatedAt();
    }

    /**
     * Gets the last update timestamp.
     * 
     * @return when the reservation was last updated
     */
    public LocalDateTime getUpdatedAt() {
        return jooqPojo.getUpdatedAt();
    }

    /**
     * Checks if the reservation is active.
     * 
     * @return true if the reservation is active, false otherwise
     */
    public boolean isActive() {
        return getStatus() == ReservationStatus.ACTIVE;
    }

    /**
     * Checks if the reservation is inactive.
     * 
     * @return true if the reservation is inactive, false otherwise
     */
    public boolean isInactive() {
        return getStatus() == ReservationStatus.INACTIVE;
    }

    /**
     * Checks if this reservation overlaps with the given time period.
     * 
     * <p>Two periods overlap if they share any common time, excluding
     * the exact end time of one period matching the start time of another.</p>
     * 
     * @param startDateTime the start of the period to check
     * @param endDateTime the end of the period to check
     * @return true if the periods overlap, false otherwise
     * @throws IllegalArgumentException if end date is not after start date
     */
    public boolean overlapsWith(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (endDateTime.isBefore(startDateTime) || endDateTime.isEqual(startDateTime)) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        LocalDateTime reservationStart = getStartDateTime();
        LocalDateTime reservationEnd = getEndDateTime();

        // Two periods overlap if: start1 < end2 AND start2 < end1
        return reservationStart.isBefore(endDateTime) && startDateTime.isBefore(reservationEnd);
    }

    /**
     * Cancels this reservation by setting its status to INACTIVE.
     * 
     * @throws IllegalStateException if the reservation is already inactive
     */
    public void cancel() {
        if (isInactive()) {
            throw new IllegalStateException("Cannot cancel an inactive reservation");
        }
        
        jooqPojo.setStatus(ReservationStatus.INACTIVE.getValue());
        jooqPojo.setUpdatedAt(LocalDateTime.now());
    }

    /**
     * Gets the underlying JOOQ POJO.
     * 
     * <p>This method is provided for persistence layer integration.
     * Direct modification of the POJO should be avoided in domain logic.</p>
     * 
     * @return the JOOQ POJO
     */
    public Reservations getJooqPojo() {
        return jooqPojo;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Reservation that = (Reservation) obj;
        return Objects.equals(jooqPojo.getId(), that.jooqPojo.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(jooqPojo.getId());
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + getId().getValue() +
                ", carType=" + getCarType() +
                ", customerName='" + getCustomerName() + '\'' +
                ", startDateTime=" + getStartDateTime() +
                ", endDateTime=" + getEndDateTime() +
                ", status=" + getStatus() +
                '}';
    }
}
