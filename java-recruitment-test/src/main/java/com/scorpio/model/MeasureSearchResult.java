package com.scorpio.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MeasureSearchResult {
    private final Measure measure;
    private final String path;

    @Override
    public String toString() {
        return path + " -> " + measure.getName() + " (" + measure.getDataType().getValue() + ")";
    }
}
