package com.polovynka.test.domain.model;

import java.util.Arrays;

/**
 * Represents the type of car available for rental.
 * 
 * <p>This enum provides type-safe representation of car types
 * and includes validation logic for string conversion.</p>
 */
public enum CarType {
    SEDAN("SEDAN"),
    SUV("SUV"),
    VAN("VAN");

    private final String value;

    CarType(String value) {
        this.value = value;
    }

    /**
     * Gets the string value of this car type.
     * 
     * @return the string representation of the car type
     */
    public String getValue() {
        return value;
    }

    /**
     * Creates a CarType from a string value.
     * 
     * <p>This method is case-insensitive and will trim whitespace.</p>
     * 
     * @param carTypeString the string representation of the car type
     * @return the corresponding CarType enum value
     * @throws IllegalArgumentException if the string is null, empty, or invalid
     */
    public static CarType fromString(String carTypeString) {
        if (carTypeString == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        
        String trimmed = carTypeString.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Car type cannot be empty");
        }

        return Arrays.stream(values())
                .filter(type -> type.value.equalsIgnoreCase(trimmed))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid car type: " + carTypeString));
    }

    @Override
    public String toString() {
        return value;
    }
}
