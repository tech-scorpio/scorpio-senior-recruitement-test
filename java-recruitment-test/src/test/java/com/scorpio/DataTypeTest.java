package com.scorpio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.scorpio.schema.DataType;

import static org.junit.jupiter.api.Assertions.*;

class DataTypeTest {

    @Test
    void fromValue_accepte_chaque_type_possible() {
        assertEquals(DataType.SHORT, DataType.fromValue("Short"));
        assertEquals(DataType.INTEGER, DataType.fromValue("Integer"));
        assertEquals(DataType.LONG, DataType.fromValue("Long"));
        assertEquals(DataType.FLOAT, DataType.fromValue("Float"));
        assertEquals(DataType.DOUBLE, DataType.fromValue("Double"));
        assertEquals(DataType.BOOLEAN, DataType.fromValue("Boolean"));
        assertEquals(DataType.STRING, DataType.fromValue("String"));
    }

    @Test
    void fromValue_type_inconnu_throws() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> DataType.fromValue("Unknown"));
        assertTrue(e.getMessage().contains("DataType inconnu"));
        assertTrue(e.getMessage().contains("Types possibles"));
    }

    @Test
    void fromValue_null_ou_vide_throws() {
        assertThrows(IllegalArgumentException.class, () -> DataType.fromValue(null));
        assertThrows(IllegalArgumentException.class, () -> DataType.fromValue(""));
        assertThrows(IllegalArgumentException.class, () -> DataType.fromValue("   "));
    }

    @ParameterizedTest
    @CsvSource({
            "Short, 1",
            "Short, -100",
            "Integer, 0",
            "Integer, 999999",
            "Long, 123456789",
            "Float, 3.14",
            "Float, 1e-5",
            "Double, 2.5",
            "Boolean, true",
            "Boolean, false",
            "Boolean, TRUE",
            "Boolean, FALSE",
            "String, hello",
            "String, 123"
    })
    void validateValue_accepte_valeurs_valides(String typeStr, String value) {
        DataType type = DataType.fromValue(typeStr);
        assertDoesNotThrow(() -> type.validateValue(value));
    }

    @Test
    void validateValue_null_ou_vide_accepte() {
        for (DataType t : DataType.values()) {
            assertDoesNotThrow(() -> t.validateValue(null));
            assertDoesNotThrow(() -> t.validateValue(""));
            assertDoesNotThrow(() -> t.validateValue("   "));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "Short, abc",
            "Short, 99999999999",
            "Integer, 12.5",
            "Integer, xxx",
            "Long, 1.0",
            "Float, notanumber",
            "Double, true",
            "Boolean, oui",
            "Boolean, 1",
            "Boolean, 0"
    })
    void validateValue_valeur_invalide_throws(String typeStr, String value) {
        DataType type = DataType.fromValue(typeStr);
        assertThrows(IllegalArgumentException.class, () -> type.validateValue(value));
    }
}
