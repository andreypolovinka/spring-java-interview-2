package com.polovynka.test.infrastructure.adapter.out;

import com.polovynka.test.domain.model.CarType;
import com.polovynka.test.domain.model.Reservation;
import com.polovynka.test.domain.model.ReservationId;
import com.polovynka.test.domain.model.ReservationStatus;
import com.polovynka.test.domain.port.out.ReservationRepository;

import org.jooq.DSLContext;
import org.jooq.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.polovynka.test.infrastructure.persistence.generated.tables.Reservations.RESERVATIONS;

/**
 * JOOQ-based implementation of ReservationRepository.
 * 
 * <p>This implementation provides persistence operations for reservations
 * using JOOQ for type-safe SQL queries and PostgreSQL as the database.</p>
 */
@Repository
public class JooqReservationRepository implements ReservationRepository {
    
    private final DSLContext dslContext;
    
    @Autowired
    public JooqReservationRepository(DSLContext dslContext) {
        this.dslContext = dslContext;
    }
    
    @Override
    public Reservation save(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }
        
        com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations pojo = reservation.getJooqPojo();
        
        // Set timestamps if not already set
        LocalDateTime now = LocalDateTime.now();
        if (pojo.getCreatedAt() == null) {
            pojo.setCreatedAt(now);
        }
        pojo.setUpdatedAt(now);
        
        // Insert and get the generated ID
        Integer generatedId = dslContext.insertInto(RESERVATIONS)
                .set(RESERVATIONS.CAR_TYPE, pojo.getCarType())
                .set(RESERVATIONS.CUSTOMER_NAME, pojo.getCustomerName())
                .set(RESERVATIONS.START_DATETIME, pojo.getStartDatetime())
                .set(RESERVATIONS.END_DATETIME, pojo.getEndDatetime())
                .set(RESERVATIONS.STATUS, pojo.getStatus())
                .set(RESERVATIONS.CREATED_AT, pojo.getCreatedAt())
                .set(RESERVATIONS.UPDATED_AT, pojo.getUpdatedAt())
                .returningResult(RESERVATIONS.ID)
                .fetchOne()
                .getValue(RESERVATIONS.ID);
        
        // Update the POJO with the generated ID
        pojo.setId(generatedId);
        
        return new Reservation(pojo);
    }
    
    @Override
    public Optional<Reservation> findById(ReservationId id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID cannot be null");
        }
        
        com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations pojo = dslContext.selectFrom(RESERVATIONS)
                .where(RESERVATIONS.ID.eq(id.getValue()))
                .fetchOneInto(com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations.class);
        
        return pojo != null ? Optional.of(new Reservation(pojo)) : Optional.empty();
    }
    
    @Override
    public List<Reservation> findActiveReservationsByCarTypeAndPeriod(CarType carType, 
                                                                     LocalDateTime startDateTime, 
                                                                     LocalDateTime endDateTime) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        if (startDateTime == null) {
            throw new IllegalArgumentException("Start date time cannot be null");
        }
        if (endDateTime == null) {
            throw new IllegalArgumentException("End date time cannot be null");
        }
        if (endDateTime.isBefore(startDateTime) || endDateTime.isEqual(startDateTime)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        
        Result<com.polovynka.test.infrastructure.persistence.generated.tables.records.ReservationsRecord> records = dslContext.selectFrom(RESERVATIONS)
                .where(RESERVATIONS.CAR_TYPE.eq(carType.getValue()))
                .and(RESERVATIONS.STATUS.eq(ReservationStatus.ACTIVE.getValue()))
                .and(RESERVATIONS.START_DATETIME.lt(endDateTime))
                .and(RESERVATIONS.END_DATETIME.gt(startDateTime))
                .fetch();
        
        return records.stream()
                .map(record -> record.into(com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations.class))
                .map(Reservation::new)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Reservation> findByCarType(CarType carType) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        
        Result<com.polovynka.test.infrastructure.persistence.generated.tables.records.ReservationsRecord> records = dslContext.selectFrom(RESERVATIONS)
                .where(RESERVATIONS.CAR_TYPE.eq(carType.getValue()))
                .orderBy(RESERVATIONS.CREATED_AT.desc())
                .fetch();
        
        return records.stream()
                .map(record -> record.into(com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations.class))
                .map(Reservation::new)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Reservation> findByStatus(ReservationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        
        Result<com.polovynka.test.infrastructure.persistence.generated.tables.records.ReservationsRecord> records = dslContext.selectFrom(RESERVATIONS)
                .where(RESERVATIONS.STATUS.eq(status.getValue()))
                .orderBy(RESERVATIONS.CREATED_AT.desc())
                .fetch();
        
        return records.stream()
                .map(record -> record.into(com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations.class))
                .map(Reservation::new)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Reservation> findAll() {
        Result<com.polovynka.test.infrastructure.persistence.generated.tables.records.ReservationsRecord> records = dslContext.selectFrom(RESERVATIONS)
                .orderBy(RESERVATIONS.CREATED_AT.desc())
                .fetch();
        
        return records.stream()
                .map(record -> record.into(com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations.class))
                .map(Reservation::new)
                .collect(Collectors.toList());
    }
    
    @Override
    public Reservation update(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }
        
        com.polovynka.test.infrastructure.persistence.generated.tables.pojos.Reservations pojo = reservation.getJooqPojo();
        pojo.setUpdatedAt(LocalDateTime.now());
        
        int updatedRows = dslContext.update(RESERVATIONS)
                .set(RESERVATIONS.CAR_TYPE, pojo.getCarType())
                .set(RESERVATIONS.CUSTOMER_NAME, pojo.getCustomerName())
                .set(RESERVATIONS.START_DATETIME, pojo.getStartDatetime())
                .set(RESERVATIONS.END_DATETIME, pojo.getEndDatetime())
                .set(RESERVATIONS.STATUS, pojo.getStatus())
                .set(RESERVATIONS.UPDATED_AT, pojo.getUpdatedAt())
                .where(RESERVATIONS.ID.eq(pojo.getId()))
                .execute();
        
        if (updatedRows == 0) {
            throw new IllegalStateException("Reservation with ID " + pojo.getId() + " not found");
        }
        
        return reservation;
    }
    
    @Override
    public void deleteById(ReservationId id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID cannot be null");
        }
        
        int deletedRows = dslContext.deleteFrom(RESERVATIONS)
                .where(RESERVATIONS.ID.eq(id.getValue()))
                .execute();
        
        if (deletedRows == 0) {
            throw new IllegalStateException("Reservation with ID " + id.getValue() + " not found");
        }
    }
    
    @Override
    public boolean existsById(ReservationId id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID cannot be null");
        }
        
        return dslContext.fetchExists(
                dslContext.selectFrom(RESERVATIONS)
                        .where(RESERVATIONS.ID.eq(id.getValue()))
        );
    }
    
    @Override
    public long countActiveReservationsByCarTypeAndPeriod(CarType carType,
                                                         LocalDateTime startDateTime,
                                                         LocalDateTime endDateTime) {
        if (carType == null) {
            throw new IllegalArgumentException("Car type cannot be null");
        }
        if (startDateTime == null) {
            throw new IllegalArgumentException("Start date time cannot be null");
        }
        if (endDateTime == null) {
            throw new IllegalArgumentException("End date time cannot be null");
        }
        if (endDateTime.isBefore(startDateTime) || endDateTime.isEqual(startDateTime)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        
        return dslContext.selectCount()
                .from(RESERVATIONS)
                .where(RESERVATIONS.CAR_TYPE.eq(carType.getValue()))
                .and(RESERVATIONS.STATUS.eq(ReservationStatus.ACTIVE.getValue()))
                .and(RESERVATIONS.START_DATETIME.lt(endDateTime))
                .and(RESERVATIONS.END_DATETIME.gt(startDateTime))
                .fetchOne(0, Long.class);
    }
}