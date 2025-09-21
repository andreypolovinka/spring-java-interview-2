package com.polovynka.test.domain.model;

import com.polovynka.test.infrastructure.persistence.generated.tables.pojos.CarInventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class CarInventoryItemTest {

    private CarInventory jooqPojo;

    @BeforeEach
    void setUp() {
        jooqPojo = new CarInventory();
        jooqPojo.setId(1);
        jooqPojo.setCarType("SEDAN");
        jooqPojo.setTotalCount(5);
        jooqPojo.setCreatedAt(LocalDateTime.now());
        jooqPojo.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void shouldCreateCarInventoryFromJooqPojo() {
        // When
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // Then
        assertThat(domainEntity.getId()).isEqualTo(1);
        assertThat(domainEntity.getCarType()).isEqualTo(CarType.SEDAN);
        assertThat(domainEntity.getTotalCount()).isEqualTo(5);
        assertThat(domainEntity.getCreatedAt()).isEqualTo(jooqPojo.getCreatedAt());
        assertThat(domainEntity.getUpdatedAt()).isEqualTo(jooqPojo.getUpdatedAt());
    }

    @Test
    void shouldThrowExceptionForNullJooqPojo() {
        // When & Then
        assertThatThrownBy(() -> new CarInventoryItem(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("JOOQ POJO cannot be null");
    }

    @Test
    void shouldIndicateAvailability() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When & Then
        assertThat(domainEntity.hasAvailableCars()).isTrue();
        assertThat(domainEntity.isOutOfStock()).isFalse();
    }

    @Test
    void shouldIndicateOutOfStock() {
        // Given
        jooqPojo.setTotalCount(0);
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When & Then
        assertThat(domainEntity.hasAvailableCars()).isFalse();
        assertThat(domainEntity.isOutOfStock()).isTrue();
    }

    @Test
    void shouldCalculateAvailableCount() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When
        int availableCount = domainEntity.calculateAvailableCount(2);

        // Then
        assertThat(availableCount).isEqualTo(3);
    }

    @Test
    void shouldCalculateAvailableCountWhenReservedEqualsTotal() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When
        int availableCount = domainEntity.calculateAvailableCount(5);

        // Then
        assertThat(availableCount).isEqualTo(0);
    }

    @Test
    void shouldCalculateAvailableCountWhenReservedExceedsTotal() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When
        int availableCount = domainEntity.calculateAvailableCount(10);

        // Then
        assertThat(availableCount).isEqualTo(0);
    }

    @Test
    void shouldThrowExceptionForNegativeReservedCount() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When & Then
        assertThatThrownBy(() -> domainEntity.calculateAvailableCount(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reserved count cannot be negative, got: -1");
    }

    @Test
    void shouldCheckIfCanAccommodateReservation() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When & Then
        assertThat(domainEntity.canAccommodateReservation(3)).isTrue();
        assertThat(domainEntity.canAccommodateReservation(5)).isTrue();
        assertThat(domainEntity.canAccommodateReservation(6)).isFalse();
    }

    @Test
    void shouldCheckIfCanAccommodateReservationWithZeroReserved() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When & Then
        assertThat(domainEntity.canAccommodateReservation(0)).isTrue();
    }

    @Test
    void shouldThrowExceptionForNegativeReservationCount() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When & Then
        assertThatThrownBy(() -> domainEntity.canAccommodateReservation(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Reservation count cannot be negative, got: -1");
    }

    @Test
    void shouldReturnJooqPojo() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When
        CarInventory returnedPojo = domainEntity.getJooqPojo();

        // Then
        assertThat(returnedPojo).isSameAs(jooqPojo);
    }

    @Test
    void shouldHaveStringRepresentation() {
        // Given
        CarInventoryItem domainEntity = new CarInventoryItem(jooqPojo);

        // When
        String stringRep = domainEntity.toString();

        // Then
        assertThat(stringRep).contains("CarInventoryItem{");
        assertThat(stringRep).contains("id=1");
        assertThat(stringRep).contains("carType=SEDAN");
        assertThat(stringRep).contains("totalCount=5");
    }

    @Test
    void shouldBeEqualWhenSameId() {
        // Given
        CarInventoryItem entity1 = new CarInventoryItem(jooqPojo);
        CarInventoryItem entity2 = new CarInventoryItem(jooqPojo);

        // When & Then
        assertThat(entity1).isEqualTo(entity2);
        assertThat(entity1.hashCode()).isEqualTo(entity2.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenDifferentId() {
        // Given
        CarInventoryItem entity1 = new CarInventoryItem(jooqPojo);
        
        CarInventory differentPojo = new CarInventory();
        differentPojo.setId(2);
        differentPojo.setCarType("SUV");
        differentPojo.setTotalCount(3);
        differentPojo.setCreatedAt(LocalDateTime.now());
        differentPojo.setUpdatedAt(LocalDateTime.now());
        CarInventoryItem entity2 = new CarInventoryItem(differentPojo);

        // When & Then
        assertThat(entity1).isNotEqualTo(entity2);
    }
}
