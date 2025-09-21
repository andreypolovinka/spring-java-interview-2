package com.polovynka.test.domain.model;

import java.util.Objects;

/**
 * Value object representing a unique reservation identifier.
 * 
 * <p>This class encapsulates the reservation ID and provides validation
 * to ensure it's a valid non-negative integer.</p>
 */
public final class ReservationId {
    private final Integer value;

    /**
     * Creates a new ReservationId with the specified value.
     * 
     * @param value the reservation ID value
     * @throws IllegalArgumentException if the value is null or negative
     */
    public ReservationId(Integer value) {
        if (value == null) {
            throw new IllegalArgumentException("Reservation ID cannot be null");
        }
        if (value < 0) {
            throw new IllegalArgumentException("Reservation ID must be non-negative, got: " + value);
        }
        this.value = value;
    }

    /**
     * Gets the reservation ID value.
     * 
     * @return the reservation ID value
     */
    public Integer getValue() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ReservationId that = (ReservationId) obj;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "ReservationId{" +
                "value=" + value +
                '}';
    }
}
