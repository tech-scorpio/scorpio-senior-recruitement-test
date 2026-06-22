package com.scorpio.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Measure {
    private long id;

    private String name;

    private DataType dataType;
}
