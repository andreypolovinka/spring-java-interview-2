package com.polovynka.test.infrastructure.adapter.out;

import com.polovynka.test.domain.model.CarInventoryItem;
import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.port.out.CarInventoryRepository;

import org.jooq.DSLContext;
import org.jooq.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.polovynka.test.infrastructure.persistence.generated.tables.CarInventory.CAR_INVENTORY;

/**
 * JOOQ-based implementation of CarInventoryRepository.
 * 
 * <p>This implementation provides persistence operations for car inventory
 * using JOOQ for type-safe SQL queries and PostgreSQL as the database.</p>
 */
@Repository
public class JooqCarInventoryRepository implements CarInventoryRepository {
    
    private final DSLContext dslContext;
    
    @Autowired
    public JooqCarInventoryRepository(DSLContext dslContext) {
        this.dslContext = dslContext;
    }
    
    @Override
    public CarInventoryItem save(CarInventoryItem inventoryItem) {
        if (inventoryItem == null) {
            throw new IllegalArgumentException("Inventory item cannot be null");
        }
        
        com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory pojo = inventoryItem.getJooqPojo();
        
        // Set timestamps if not already set
        LocalDateTime now = LocalDateTime.now();
        if (pojo.getCreatedAt() == null) {
            pojo.setCreatedAt(now);
        }
        pojo.setUpdatedAt(now);
        
        // Insert and get the generated ID
        Integer generatedId = dslContext.insertInto(CAR_INVENTORY)
                .set(CAR_INVENTORY.CAR_TYPE, pojo.getCarType())
                .set(CAR_INVENTORY.TOTAL_COUNT, pojo.getTotalCount())
                .set(CAR_INVENTORY.CREATED_AT, pojo.getCreatedAt())
                .set(CAR_INVENTORY.UPDATED_AT, pojo.getUpdatedAt())
                .returningResult(CAR_INVENTORY.ID)
                .fetchOne()
                .getValue(CAR_INVENTORY.ID);
        
        // Update the POJO with the generated ID
        pojo.setId(generatedId);
        
        return new CarInventoryItem(pojo);
    }
    
    @Override
    public Optional<CarInventoryItem> findById(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Inventory item ID cannot be null");
        }
        
        com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory pojo = dslContext.selectFrom(CAR_INVENTORY)
                .where(CAR_INVENTORY.ID.eq(id))
                .fetchOneInto(com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory.class);
        
        return pojo != null ? Optional.of(new CarInventoryItem(pojo)) : Optional.empty();
    }
    
    @Override
    public Optional<CarInventoryItem> findByCarType(CarType carType) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        
        com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory pojo = dslContext.selectFrom(CAR_INVENTORY)
                .where(CAR_INVENTORY.CAR_TYPE.eq(carType.getValue()))
                .fetchOneInto(com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory.class);
        
        return pojo != null ? Optional.of(new CarInventoryItem(pojo)) : Optional.empty();
    }
    
    @Override
    public List<CarInventoryItem> findAll() {
        Result<com.polovynka.test.infrastructure.persistence.generated.tables.records.CarInventoryRecord> records = dslContext.selectFrom(CAR_INVENTORY)
                .orderBy(CAR_INVENTORY.CAR_TYPE.asc())
                .fetch();
        
        return records.stream()
                .map(record -> record.into(com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory.class))
                .map(CarInventoryItem::new)
                .collect(Collectors.toList());
    }
    
    @Override
    public CarInventoryItem update(CarInventoryItem inventoryItem) {
        if (inventoryItem == null) {
            throw new IllegalArgumentException("Inventory item cannot be null");
        }
        
        com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory pojo = inventoryItem.getJooqPojo();
        pojo.setUpdatedAt(LocalDateTime.now());
        
        int updatedRows = dslContext.update(CAR_INVENTORY)
                .set(CAR_INVENTORY.CAR_TYPE, pojo.getCarType())
                .set(CAR_INVENTORY.TOTAL_COUNT, pojo.getTotalCount())
                .set(CAR_INVENTORY.UPDATED_AT, pojo.getUpdatedAt())
                .where(CAR_INVENTORY.ID.eq(pojo.getId()))
                .execute();
        
        if (updatedRows == 0) {
            throw new IllegalStateException("Inventory item with ID " + pojo.getId() + " not found");
        }
        
        return inventoryItem;
    }
    
    @Override
    public void deleteById(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Inventory item ID cannot be null");
        }
        
        int deletedRows = dslContext.deleteFrom(CAR_INVENTORY)
                .where(CAR_INVENTORY.ID.eq(id))
                .execute();
        
        if (deletedRows == 0) {
            throw new IllegalStateException("Inventory item with ID " + id + " not found");
        }
    }
    
    @Override
    public boolean existsById(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Inventory item ID cannot be null");
        }
        
        return dslContext.fetchExists(
                dslContext.selectFrom(CAR_INVENTORY)
                        .where(CAR_INVENTORY.ID.eq(id))
        );
    }
    
    @Override
    public boolean existsByCarType(CarType carType) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        
        return dslContext.fetchExists(
                dslContext.selectFrom(CAR_INVENTORY)
                        .where(CAR_INVENTORY.CAR_TYPE.eq(carType.getValue()))
        );
    }
    
    @Override
    public int getTotalCountByCarType(CarType carType) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        
        Integer count = dslContext.select(CAR_INVENTORY.TOTAL_COUNT)
                .from(CAR_INVENTORY)
                .where(CAR_INVENTORY.CAR_TYPE.eq(carType.getValue()))
                .fetchOne(0, Integer.class);
        
        return count != null ? count : 0;
    }
}