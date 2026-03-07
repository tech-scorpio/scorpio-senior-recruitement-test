package com.scorpio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scorpio.schema.Category;
import com.scorpio.schema.DataType;
import com.scorpio.schema.Measure;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BacnetTreeSearchTest {

    private Category root;
    private BacnetTreeSearch search;

    @BeforeEach
    void setUp() {
        root = buildMinimalTree();
        search = new BacnetTreeSearch();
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

    // --- findMeasuresByNameContaining ---

    @Test
    void findMeasuresByNameContaining_trouve_plusieurs_mesures() {
        List<MeasureWithPath> result = search.findMeasuresByNameContaining(root, "setpoint");
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(m -> m.getPath().contains("Heating setpoint 1")));
        assertTrue(result.stream().anyMatch(m -> m.getPath().contains("Heating setpoint 2")));
    }

    @Test
    void findMeasuresByNameContaining_insensible_casse() {
        List<MeasureWithPath> result = search.findMeasuresByNameContaining(root, "HEATING");
        assertEquals(2, result.size());
    }

    @Test
    void findMeasuresByNameContaining_aucun_resultat() {
        List<MeasureWithPath> result = search.findMeasuresByNameContaining(root, "inexistant");
        assertTrue(result.isEmpty());
    }

    @Test
    void findMeasuresByNameContaining_mot_vide_retourne_liste_vide() {
        assertTrue(search.findMeasuresByNameContaining(root, "").isEmpty());
        assertTrue(search.findMeasuresByNameContaining(root, "   ").isEmpty());
        assertTrue(search.findMeasuresByNameContaining(root, null).isEmpty());
    }

    @Test
    void findMeasuresByNameContaining_chemin_correct() {
        List<MeasureWithPath> result = search.findMeasuresByNameContaining(root, "Pump");
        assertEquals(1, result.size());
        assertEquals("root/PAC-1/Pump rotation", result.get(0).getPath());
    }

    // --- findMeasuresByDataType ---

    @Test
    void findMeasuresByDataType_trouve_par_type() {
        List<MeasureWithPath> result = search.findMeasuresByDataType(root, DataType.FLOAT);
        assertEquals(1, result.size());
        assertEquals(DataType.FLOAT, result.get(0).getMeasure().getDataType());
        assertTrue(result.get(0).getPath().contains("Heating setpoint 1"));
    }

    @Test
    void findMeasuresByDataType_type_absent_retourne_liste_vide() {
        List<MeasureWithPath> result = search.findMeasuresByDataType(root, DataType.STRING);
        assertTrue(result.isEmpty());
    }

    @Test
    void findMeasuresByDataType_dataType_null_retourne_liste_vide() {
        assertTrue(search.findMeasuresByDataType(root, null).isEmpty());
    }

    // --- findMeasureById ---

    @Test
    void findMeasureById_trouve_la_mesure() {
        Optional<MeasureWithPath> opt = search.findMeasureById(root, 10);
        assertTrue(opt.isPresent());
        assertEquals(10, opt.get().getMeasure().getId());
        assertTrue(opt.get().getPath().endsWith("Heating setpoint 1"));
    }

    @Test
    void findMeasureById_id_absent_retourne_empty() {
        assertTrue(search.findMeasureById(root, 999).isEmpty());
    }

    // --- findCategoryByPath ---

    @Test
    void findCategoryByPath_trouve_racine() {
        Optional<Category> opt = search.findCategoryByPath(root, "root");
        assertTrue(opt.isPresent());
        assertEquals(root, opt.get());
    }

    @Test
    void findCategoryByPath_trouve_sous_categorie() {
        Optional<Category> opt = search.findCategoryByPath(root, "root/PAC-1");
        assertTrue(opt.isPresent());
        assertEquals("PAC-1", opt.get().getName());
    }

    @Test
    void findCategoryByPath_trouve_categorie_profonde() {
        Optional<Category> opt = search.findCategoryByPath(root, "root/PAC-1/analogic-values");
        assertTrue(opt.isPresent());
        assertEquals("analogic-values", opt.get().getName());
    }

    @Test
    void findCategoryByPath_chemin_inexistant_retourne_empty() {
        assertTrue(search.findCategoryByPath(root, "root/PAC-2").isEmpty());
        assertTrue(search.findCategoryByPath(root, "root/PAC-1/inexistant").isEmpty());
    }

    @Test
    void findCategoryByPath_root_null_retourne_empty() {
        assertTrue(search.findCategoryByPath(null, "root").isEmpty());
    }

    @Test
    void findCategoryByPath_path_vide_retourne_empty() {
        assertTrue(search.findCategoryByPath(root, "").isEmpty());
        assertTrue(search.findCategoryByPath(root, null).isEmpty());
    }

    // --- addMeasure ---

    @Test
    void addMeasure_ajoute_et_retourne_chemin() {
        Optional<MeasureWithPath> added = search.addMeasure(root, "root/PAC-1/analogic-values", "NouvelleMesure", DataType.INTEGER);
        assertTrue(added.isPresent());
        assertTrue(added.get().getPath().endsWith("NouvelleMesure"));
        assertEquals(DataType.INTEGER, added.get().getMeasure().getDataType());
        assertTrue(added.get().getMeasure().getId() > 0);

        List<MeasureWithPath> found = search.findMeasuresByNameContaining(root, "NouvelleMesure");
        assertEquals(1, found.size());
    }

    @Test
    void addMeasure_avec_id_explicite() {
        Optional<MeasureWithPath> added = search.addMeasure(root, "root/PAC-1", "MesureAvecId", DataType.BOOLEAN, 12345L);
        assertTrue(added.isPresent());
        assertEquals(12345L, added.get().getMeasure().getId());
        assertEquals("MesureAvecId", added.get().getMeasure().getName());
    }

    @Test
    void addMeasure_categorie_inexistante_retourne_empty() {
        assertTrue(search.addMeasure(root, "root/Inexistant", "M", DataType.FLOAT).isEmpty());
    }

    @Test
    void addMeasure_nom_vide_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                search.addMeasure(root, "root/PAC-1", "", DataType.FLOAT));
    }

    @Test
    void addMeasure_dataType_null_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                search.addMeasure(root, "root/PAC-1", "M", null));
    }

    // --- addCategory ---

    @Test
    void addCategory_ajoute_sous_categorie() {
        Optional<String> path = search.addCategory(root, "root/PAC-1", "NouvelleSousCat");
        assertTrue(path.isPresent());
        assertEquals("root/PAC-1/NouvelleSousCat", path.get());
        Optional<Category> found = search.findCategoryByPath(root, "root/PAC-1/NouvelleSousCat");
        assertTrue(found.isPresent());
        assertEquals("NouvelleSousCat", found.get().getName());
    }

    @Test
    void addCategory_parent_inexistant_retourne_empty() {
        assertTrue(search.addCategory(root, "root/Inexistant", "Sub").isEmpty());
    }

    @Test
    void addCategory_nom_vide_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                search.addCategory(root, "root/PAC-1", ""));
    }

    @Test
    void addCategory_puis_addMeasure_dans_nouvelle_cat() {
        search.addCategory(root, "root/PAC-1", "MaCat");
        Optional<MeasureWithPath> m = search.addMeasure(root, "root/PAC-1/MaCat", "MesureDansNouvelleCat", DataType.FLOAT);
        assertTrue(m.isPresent());
        assertTrue(m.get().getPath().contains("MaCat"));
        assertTrue(m.get().getPath().endsWith("MesureDansNouvelleCat"));
    }

    // --- valeur des mesures ---

    @Test
    void addMeasure_avec_valeur() {
        Optional<MeasureWithPath> added = search.addMeasure(root, "root/PAC-1", "MesureAvecValeur", DataType.FLOAT, 999L, "22.5");
        assertTrue(added.isPresent());
        assertEquals("22.5", added.get().getMeasure().getValue());
    }

    @Test
    void setMeasureValueById_et_read() {
        search.findMeasureById(root, 10).orElseThrow().getMeasure().setValue("19.5");
        Optional<MeasureWithPath> m = search.findMeasureById(root, 10);
        assertTrue(m.isPresent());
        assertEquals("19.5", m.get().getMeasure().getValue());
        assertTrue(search.setMeasureValueById(root, 10, "20.0"));
        assertEquals("20.0", search.findMeasureById(root, 10).orElseThrow().getMeasure().getValue());
    }

    @Test
    void findMeasureByPath_et_setValueByPath() {
        Optional<MeasureWithPath> m = search.findMeasureByPath(root, "root/PAC-1/analogic-values/Heating setpoint 2");
        assertTrue(m.isPresent());
        assertTrue(search.setMeasureValueByPath(root, "root/PAC-1/analogic-values/Heating setpoint 2", "15.75"));
        assertEquals("15.75", search.findMeasureByPath(root, "root/PAC-1/analogic-values/Heating setpoint 2").orElseThrow().getMeasure().getValue());
    }

    @Test
    void addMeasure_valeur_incompatible_avec_type_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                search.addMeasure(root, "root/PAC-1", "Bad", DataType.FLOAT, 888L, "not-a-number"));
    }

    @Test
    void setMeasureValueById_valeur_incompatible_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                search.setMeasureValueById(root, 10, "not-a-float"));
    }
}
