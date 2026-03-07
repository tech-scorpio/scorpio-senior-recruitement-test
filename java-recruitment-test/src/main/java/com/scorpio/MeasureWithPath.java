package com.scorpio;

import com.scorpio.schema.Measure;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Une mesure avec son chemin dans l'arbre (ex. root/PAC-1/analogic-values/Heating setpoint 1).
 */
@Getter
@AllArgsConstructor
public class MeasureWithPath {
    private final Measure measure;
    private final String path;

    @Override
    public String toString() {
        return path + " -> " + measure.getName() + " (id=" + measure.getId() + ", dataType=" + measure.getDataType() + ")";
    }
}
