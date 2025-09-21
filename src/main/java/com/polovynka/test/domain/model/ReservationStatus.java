package com.polovynka.test.domain.model;

import java.util.Arrays;

/**
 * Represents the status of a reservation.
 * 
 * <p>Reservations can be either ACTIVE (booked and valid) or INACTIVE (cancelled).</p>
 */
public enum ReservationStatus {
    ACTIVE("ACTIVE"),
    INACTIVE("INACTIVE");

    private final String value;

    ReservationStatus(String value) {
        this.value = value;
    }

    /**
     * Gets the string value of this reservation status.
     * 
     * @return the string representation of the reservation status
     */
    public String getValue() {
        return value;
    }

    /**
     * Creates a ReservationStatus from a string value.
     * 
     * <p>This method is case-insensitive and will trim whitespace.</p>
     * 
     * @param statusString the string representation of the reservation status
     * @return the corresponding ReservationStatus enum value
     * @throws IllegalArgumentException if the string is null, empty, or invalid
     */
    public static ReservationStatus fromString(String statusString) {
        if (statusString == null) {
            throw new IllegalArgumentException("Reservation status cannot be null");
        }
        
        String trimmed = statusString.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Reservation status cannot be empty");
        }

        return Arrays.stream(values())
                .filter(status -> status.value.equalsIgnoreCase(trimmed))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid reservation status: " + statusString));
    }

    @Override
    public String toString() {
        return value;
    }
}
