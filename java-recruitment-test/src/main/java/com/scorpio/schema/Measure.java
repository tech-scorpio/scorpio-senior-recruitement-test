package com.scorpio.schema;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Measure {
    private long id;

    private String name;

    private DataType dataType;

    /** Valeur de la mesure (représentation texte, ex. "22.5", "true"). */
    private String value;
}
