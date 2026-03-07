package com.scorpio;

import com.scorpio.schema.Category;
import com.scorpio.schema.DataType;
import com.scorpio.schema.Measure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BacnetTreeIndexTest {

    private BacnetTreeIndex index;

    @BeforeEach
    void setUp() {
        index = new BacnetTreeIndex(buildMinimalTree());
    }

    private static Category buildMinimalTree() {
        Category root = new Category();
        root.setId(1);
        root.setName("root");

        Category pac1 = new Category();
        pac1.setId(2);
        pac1.setName("PAC-1");

        Measure m1 = new Measure();
        m1.setId(10);
        m1.setName("Heating setpoint 1");
        m1.setDataType(DataType.FLOAT);
        pac1.getMeasures().add(m1);

        Measure m2 = new Measure();
        m2.setId(20);
        m2.setName("Pump rotation");
        m2.setDataType(DataType.BOOLEAN);
        pac1.getMeasures().add(m2);

        Category sub = new Category();
        sub.setId(3);
        sub.setName("analogic-values");
        Measure m3 = new Measure();
        m3.setId(30);
        m3.setName("Heating setpoint 2");
        m3.setDataType(DataType.DOUBLE);
        sub.getMeasures().add(m3);
        pac1.getCategories().add(sub);

        root.getCategories().add(pac1);
        return root;
    }

    @Test
    void findMeasureById_O1() {
        assertEquals(10, index.findMeasureById(10).orElseThrow().getMeasure().getId());
        assertTrue(index.findMeasureById(999).isEmpty());
    }

    @Test
    void findMeasuresByDataType_O1() {
        List<MeasureWithPath> floatMeasures = index.findMeasuresByDataType(DataType.FLOAT);
        assertEquals(1, floatMeasures.size());
        assertTrue(index.findMeasuresByDataType(DataType.STRING).isEmpty());
    }

    @Test
    void findCategoryByPath_O1() {
        assertTrue(index.findCategoryByPath("root/PAC-1").isPresent());
        assertEquals("analogic-values", index.findCategoryByPath("root/PAC-1/analogic-values").orElseThrow().getName());
        assertTrue(index.findCategoryByPath("root/Inexistant").isEmpty());
    }

    @Test
    void findMeasuresByNameContaining_index_et_fallback() {
        List<MeasureWithPath> setpoint = index.findMeasuresByNameContaining("setpoint");
        assertEquals(2, setpoint.size());
        assertEquals(1, index.findMeasuresByNameContaining("Pump").size());
        assertTrue(index.findMeasuresByNameContaining("inexistant").isEmpty());
    }

    @Test
    void findMeasureByPath_O1() {
        Optional<MeasureWithPath> m = index.findMeasureByPath("root/PAC-1/analogic-values/Heating setpoint 2");
        assertTrue(m.isPresent());
        assertEquals(30, m.get().getMeasure().getId());
    }

    @Test
    void addMeasure_met_a_jour_les_index() {
        index.addMeasure("root/PAC-1", "NouvelleMesure", DataType.INTEGER, 99L, "42");
        assertEquals("root/PAC-1/NouvelleMesure", index.findMeasureById(99).orElseThrow().getPath());
        assertTrue(index.findMeasuresByDataType(DataType.INTEGER).stream().anyMatch(m -> m.getMeasure().getId() == 99));
        assertEquals(1, index.findMeasuresByNameContaining("NouvelleMesure").size());
    }

    @Test
    void addCategory_met_a_jour_byPath() {
        index.addCategory("root/PAC-1", "NouvelleCat");
        assertTrue(index.findCategoryByPath("root/PAC-1/NouvelleCat").isPresent());
    }

    @Test
    void setMeasureValueById_sans_rebuild_index() {
        assertTrue(index.setMeasureValueById(10, "19.5"));
        assertEquals("19.5", index.findMeasureById(10).orElseThrow().getMeasure().getValue());
    }
}
