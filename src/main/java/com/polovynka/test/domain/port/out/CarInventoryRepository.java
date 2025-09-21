package com.polovynka.test.domain.port.out;

import com.polovynka.test.domain.model.CarInventoryItem;
import com.polovynka.test.domain.model.CarType;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing car inventory.
 * 
 * <p>This interface defines the contract for persistence operations
 * related to car inventory, following the Clean Architecture principle
 * of dependency inversion. The domain layer depends on this abstraction,
 * while the infrastructure layer provides the concrete implementation.</p>
 */
public interface CarInventoryRepository {
    
    /**
     * Saves a car inventory item to the database.
     * 
     * @param inventoryItem the inventory item to save
     * @return the saved inventory item with generated ID and timestamps
     * @throws IllegalArgumentException if inventoryItem is null
     */
    CarInventoryItem save(CarInventoryItem inventoryItem);
    
    /**
     * Finds a car inventory item by its ID.
     * 
     * @param id the inventory item ID
     * @return an Optional containing the inventory item if found, empty otherwise
     * @throws IllegalArgumentException if id is null
     */
    Optional<CarInventoryItem> findById(Integer id);
    
    /**
     * Finds a car inventory item by car type.
     * 
     * @param carType the car type to search for
     * @return an Optional containing the inventory item if found, empty otherwise
     * @throws IllegalArgumentException if carType is null
     */
    Optional<CarInventoryItem> findByCarType(CarType carType);
    
    /**
     * Finds all car inventory items.
     * 
     * @return a list of all inventory items
     */
    List<CarInventoryItem> findAll();
    
    /**
     * Updates an existing car inventory item.
     * 
     * @param inventoryItem the inventory item to update
     * @return the updated inventory item
     * @throws IllegalArgumentException if inventoryItem is null
     * @throws IllegalStateException if inventory item with given ID doesn't exist
     */
    CarInventoryItem update(CarInventoryItem inventoryItem);
    
    /**
     * Deletes a car inventory item by its ID.
     * 
     * @param id the inventory item ID to delete
     * @throws IllegalArgumentException if id is null
     * @throws IllegalStateException if inventory item with given ID doesn't exist
     */
    void deleteById(Integer id);
    
    /**
     * Checks if a car inventory item exists with the given ID.
     * 
     * @param id the inventory item ID to check
     * @return true if inventory item exists, false otherwise
     * @throws IllegalArgumentException if id is null
     */
    boolean existsById(Integer id);
    
    /**
     * Checks if a car inventory item exists for the given car type.
     * 
     * @param carType the car type to check
     * @return true if inventory item exists for the car type, false otherwise
     * @throws IllegalArgumentException if carType is null
     */
    boolean existsByCarType(CarType carType);
    
    /**
     * Gets the total count of cars for a specific car type.
     * 
     * <p>This method provides an optimized way to get the total count
     * without loading the full inventory item, useful for availability calculations.</p>
     * 
     * @param carType the car type to get count for
     * @return the total count of cars for the car type, or 0 if not found
     * @throws IllegalArgumentException if carType is null
     */
    int getTotalCountByCarType(CarType carType);
}
