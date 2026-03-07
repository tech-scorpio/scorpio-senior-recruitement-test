package com.scorpio.schema;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum DataType {

    SHORT("Short", Short.class),

    INTEGER("Integer", Integer.class),

    LONG("Long", Long.class),

    FLOAT("Float", Float.class),

    DOUBLE("Double", Double.class),

    BOOLEAN("Boolean", Boolean.class),

    STRING("String", String.class);

    @JsonValue
    private final String value;

    private final Class<?> clazz;

    DataType(String value, Class<?> clazz) {
        this.value = value;
        this.clazz = clazz;
    }

    @JsonCreator
    public static DataType fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Le type de donnée est obligatoire.");
        }
        String normalized = value.trim();
        for (DataType d : values()) {
            if (d.value.equals(normalized)) {
                return d;
            }
        }
        throw new IllegalArgumentException("DataType inconnu: " + value
                + ". Types possibles: Short, Integer, Long, Float, Double, Boolean, String.");
    }

    /**
     * Vérifie qu'une chaîne peut être interprétée comme une valeur valide pour ce type.
     *
     * @param value la valeur à valider (null ou vide accepté = pas de valeur)
     * @throws IllegalArgumentException si value est non vide et ne correspond pas au type
     */
    public void validateValue(String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        String v = value.trim();
        try {
            switch (this) {
                case SHORT -> Short.parseShort(v);
                case INTEGER -> Integer.parseInt(v);
                case LONG -> Long.parseLong(v);
                case FLOAT, DOUBLE -> Double.parseDouble(v);
                case BOOLEAN -> {
                    if (!"true".equalsIgnoreCase(v) && !"false".equalsIgnoreCase(v)) {
                        throw new IllegalArgumentException("Valeur Boolean invalide: " + value + " (attendu: true ou false)");
                    }
                }
                case STRING -> { /* toute chaîne acceptée */ }
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valeur invalide pour le type " + this.value + ": " + value + " - " + e.getMessage());
        }
    }
}
