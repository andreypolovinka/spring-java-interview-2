package com.polovynka.test.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CarTypeTest {

    @Test
    void shouldCreateCarTypeFromValidString() {
        // Given & When
        CarType sedan = CarType.fromString("SEDAN");
        CarType suv = CarType.fromString("SUV");
        CarType van = CarType.fromString("VAN");

        // Then
        assertThat(sedan).isEqualTo(CarType.SEDAN);
        assertThat(suv).isEqualTo(CarType.SUV);
        assertThat(van).isEqualTo(CarType.VAN);
    }

    @Test
    void shouldCreateCarTypeCaseInsensitive() {
        // Given & When
        CarType sedan = CarType.fromString("sedan");
        CarType suv = CarType.fromString("Suv");
        CarType van = CarType.fromString("vAn");

        // Then
        assertThat(sedan).isEqualTo(CarType.SEDAN);
        assertThat(suv).isEqualTo(CarType.SUV);
        assertThat(van).isEqualTo(CarType.VAN);
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "TRUCK", "MOTORCYCLE"})
    void shouldThrowExceptionForInvalidCarType(String invalidType) {
        // When & Then
        assertThatThrownBy(() -> CarType.fromString(invalidType))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid car type: " + invalidType);
    }

    @Test
    void shouldThrowExceptionForEmptyString() {
        // When & Then
        assertThatThrownBy(() -> CarType.fromString(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Car type cannot be empty");
    }

    @Test
    void shouldThrowExceptionForNullCarType() {
        // When & Then
        assertThatThrownBy(() -> CarType.fromString(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Car type cannot be null");
    }

    @Test
    void shouldReturnStringValue() {
        // Given
        CarType sedan = CarType.SEDAN;
        CarType suv = CarType.SUV;
        CarType van = CarType.VAN;

        // When & Then
        assertThat(sedan.getValue()).isEqualTo("SEDAN");
        assertThat(suv.getValue()).isEqualTo("SUV");
        assertThat(van.getValue()).isEqualTo("VAN");
    }

    @Test
    void shouldReturnAllValidTypes() {
        // When
        CarType[] allTypes = CarType.values();

        // Then
        assertThat(allTypes).containsExactly(CarType.SEDAN, CarType.SUV, CarType.VAN);
    }
}
