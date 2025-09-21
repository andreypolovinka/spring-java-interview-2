package com.polovynka.test.domain.model;

import com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing car inventory.
 * 
 * <p>This class wraps the JOOQ POJO and adds domain-specific behavior
 * for inventory management. It provides business logic for availability
 * calculations while maintaining a clean separation from persistence concerns.</p>
 */
public final class CarInventoryItem {
    private final CarInventory jooqPojo;

    /**
     * Creates a new CarInventoryItem from a JOOQ POJO.
     * 
     * @param jooqPojo the JOOQ POJO containing inventory data
     * @throws IllegalArgumentException if the POJO is null
     */
    public CarInventoryItem(CarInventory jooqPojo) {
        if (jooqPojo == null) {
            throw new IllegalArgumentException("JOOQ POJO cannot be null");
        }
        this.jooqPojo = jooqPojo;
    }

    /**
     * Gets the inventory ID.
     * 
     * @return the inventory ID
     */
    public Integer getId() {
        return jooqPojo.getId();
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
     * Gets the total count of cars in inventory.
     * 
     * @return the total count
     */
    public Integer getTotalCount() {
        return jooqPojo.getTotalCount();
    }

    /**
     * Gets the creation timestamp.
     * 
     * @return when the inventory record was created
     */
    public LocalDateTime getCreatedAt() {
        return jooqPojo.getCreatedAt();
    }

    /**
     * Gets the last update timestamp.
     * 
     * @return when the inventory record was last updated
     */
    public LocalDateTime getUpdatedAt() {
        return jooqPojo.getUpdatedAt();
    }

    /**
     * Checks if there are available cars in inventory.
     * 
     * @return true if total count is greater than 0, false otherwise
     */
    public boolean hasAvailableCars() {
        return getTotalCount() > 0;
    }

    /**
     * Checks if the inventory is out of stock.
     * 
     * @return true if total count is 0, false otherwise
     */
    public boolean isOutOfStock() {
        return getTotalCount() == 0;
    }

    /**
     * Calculates the available count after reserving a certain number of cars.
     * 
     * @param reservedCount the number of cars already reserved
     * @return the number of cars still available
     * @throws IllegalArgumentException if reserved count is negative
     */
    public int calculateAvailableCount(int reservedCount) {
        if (reservedCount < 0) {
            throw new IllegalArgumentException("Reserved count cannot be negative, got: " + reservedCount);
        }
        
        int totalCount = getTotalCount();
        return Math.max(0, totalCount - reservedCount);
    }

    /**
     * Checks if this inventory can accommodate a reservation for the given number of cars.
     * 
     * @param reservationCount the number of cars to reserve
     * @return true if there are enough cars available, false otherwise
     * @throws IllegalArgumentException if reservation count is negative
     */
    public boolean canAccommodateReservation(int reservationCount) {
        if (reservationCount < 0) {
            throw new IllegalArgumentException("Reservation count cannot be negative, got: " + reservationCount);
        }
        
        return getTotalCount() >= reservationCount;
    }

    /**
     * Gets the underlying JOOQ POJO.
     * 
     * <p>This method is provided for persistence layer integration.
     * Direct modification of the POJO should be avoided in domain logic.</p>
     * 
     * @return the JOOQ POJO
     */
    public CarInventory getJooqPojo() {
        return jooqPojo;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CarInventoryItem that = (CarInventoryItem) obj;
        return Objects.equals(jooqPojo.getId(), that.jooqPojo.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(jooqPojo.getId());
    }

    @Override
    public String toString() {
        return "CarInventoryItem{" +
                "id=" + getId() +
                ", carType=" + getCarType() +
                ", totalCount=" + getTotalCount() +
                '}';
    }
}
