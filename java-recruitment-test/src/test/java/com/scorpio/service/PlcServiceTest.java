package com.scorpio.service;

import com.scorpio.exception.PlcException;
import com.scorpio.model.Category;
import com.scorpio.model.DataType;
import com.scorpio.model.MeasureSearchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlcServiceTest {

    private PlcService plcService;
    private Category root;

    @BeforeEach
    void setUp() {
        plcService = new PlcService();
        root = plcService.loadFromResource("bacnetPlcTree.json");
    }

    @Test
    void loadFromResource_shouldLoadRootCategory() {
        assertNotNull(root);
        assertEquals("root", root.getName());
        assertEquals(5630742793027584L, root.getId());
        assertEquals(2, root.getCategories().size());
    }

    @Test
    void loadFromResource_withInvalidPath_shouldThrowException() {
        PlcException exception = assertThrows(PlcException.class,
            () -> plcService.loadFromResource("nonexistent.json"));
        assertTrue(exception.getMessage().contains("Ressource introuvable"));
    }

    @Test
    void loadFromResource_withNullPath_shouldThrowException() {
        PlcException exception = assertThrows(PlcException.class,
            () -> plcService.loadFromResource(null));
        assertTrue(exception.getMessage().contains("null ou vide"));
    }

    @Test
    void loadFromFile_withNonExistentFile_shouldThrowException() {
        PlcException exception = assertThrows(PlcException.class,
            () -> plcService.loadFromFile(Path.of("/nonexistent/path.json")));
        assertTrue(exception.getMessage().contains("n'existe pas"));
    }

    @Test
    void findByNameContaining_shouldFindMeasuresWithSetpoint() {
        List<MeasureSearchResult> results = plcService.findByNameContaining(root, "setpoint");

        assertEquals(4, results.size());
        assertTrue(results.stream().allMatch(r ->
            r.getMeasure().getName().toLowerCase().contains("setpoint")));
    }

    @Test
    void findByNameContaining_shouldBeCaseInsensitive() {
        List<MeasureSearchResult> resultsLower = plcService.findByNameContaining(root, "heating");
        List<MeasureSearchResult> resultsUpper = plcService.findByNameContaining(root, "HEATING");

        assertEquals(resultsLower.size(), resultsUpper.size());
        assertEquals(3, resultsLower.size());
    }

    @Test
    void findByNameContaining_shouldReturnCorrectPaths() {
        List<MeasureSearchResult> results = plcService.findByNameContaining(root, "Start-up");

        assertEquals(1, results.size());
        assertEquals("root/PAC-2/Analogic-values/integer-values", results.get(0).getPath());
        assertEquals("Start-up delay", results.get(0).getMeasure().getName());
    }

    @Test
    void findByNameContaining_withNoMatch_shouldReturnEmptyList() {
        List<MeasureSearchResult> results = plcService.findByNameContaining(root, "nonexistent");

        assertTrue(results.isEmpty());
    }

    @Test
    void findByNameContaining_withNullKeyword_shouldThrowException() {
        PlcException exception = assertThrows(PlcException.class,
            () -> plcService.findByNameContaining(root, null));
        assertTrue(exception.getMessage().contains("null ou vide"));
    }

    @Test
    void findByNameContaining_withNullRoot_shouldThrowException() {
        PlcException exception = assertThrows(PlcException.class,
            () -> plcService.findByNameContaining(null, "test"));
        assertTrue(exception.getMessage().contains("null"));
    }

    @Test
    void findByDataType_shouldFindFloatMeasures() {
        List<MeasureSearchResult> results = plcService.findByDataType(root, DataType.FLOAT);

        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(r ->
            r.getMeasure().getDataType() == DataType.FLOAT));
    }

    @Test
    void findByDataType_shouldFindBooleanMeasures() {
        List<MeasureSearchResult> results = plcService.findByDataType(root, DataType.BOOLEAN);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(r ->
            r.getMeasure().getDataType() == DataType.BOOLEAN));
    }

    @Test
    void findByDataType_shouldFindIntegerMeasures() {
        List<MeasureSearchResult> results = plcService.findByDataType(root, DataType.INTEGER);

        assertEquals(1, results.size());
        assertEquals("Start-up delay", results.get(0).getMeasure().getName());
    }

    @Test
    void findByDataType_withNoMatch_shouldReturnEmptyList() {
        List<MeasureSearchResult> results = plcService.findByDataType(root, DataType.SHORT);

        assertTrue(results.isEmpty());
    }

    @Test
    void findByDataType_withNullDataType_shouldThrowException() {
        PlcException exception = assertThrows(PlcException.class,
            () -> plcService.findByDataType(root, null));
        assertTrue(exception.getMessage().contains("null"));
    }

    @Test
    void findById_shouldFindExistingMeasure() {
        MeasureSearchResult result = plcService.findById(root, 4991488301727744L);

        assertNotNull(result);
        assertEquals("Start-up delay", result.getMeasure().getName());
        assertEquals(DataType.INTEGER, result.getMeasure().getDataType());
        assertEquals("root/PAC-2/Analogic-values/integer-values", result.getPath());
    }

    @Test
    void findById_shouldReturnCorrectPathForNestedMeasure() {
        MeasureSearchResult result = plcService.findById(root, 5383500637143040L);

        assertNotNull(result);
        assertEquals("Pump rotation", result.getMeasure().getName());
        assertEquals("root/PAC-2/Binary-values/defaults", result.getPath());
    }

    @Test
    void findById_withNonExistentId_shouldReturnNull() {
        MeasureSearchResult result = plcService.findById(root, 999999999L);

        assertNull(result);
    }

    @Test
    void findById_withNullRoot_shouldThrowException() {
        PlcException exception = assertThrows(PlcException.class,
            () -> plcService.findById(null, 123L));
        assertTrue(exception.getMessage().contains("null"));
    }

    @Test
    void measureSearchResult_toStringShouldFormatCorrectly() {
        MeasureSearchResult result = plcService.findById(root, 6287015995768832L);

        assertNotNull(result);
        String expected = "root/PAC-1/analogic-values -> Heating setpoint 1 (Float)";
        assertEquals(expected, result.toString());
    }
}
