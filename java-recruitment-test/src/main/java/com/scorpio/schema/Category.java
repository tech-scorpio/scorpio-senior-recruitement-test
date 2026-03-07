package com.scorpio.schema;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Category {
    private long id;

    private String name;

    private List<Category> categories = new ArrayList<>();

    private List<Measure> measures = new ArrayList<>();
}
