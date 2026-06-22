package com.scorpio;

import com.scorpio.model.Category;
import com.scorpio.model.DataType;
import com.scorpio.model.MeasureSearchResult;
import com.scorpio.service.PlcService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class Plc {

    public static void main(String[] args) {
        PlcService plcService = new PlcService();

        Category root = plcService.loadFromResource("bacnetPlcTree.json");
        log.info("Catégorie racine chargée : {}\n", root.getName());

        // ==================== RECHERCHE PAR NOM ====================
        log.info("=== RECHERCHE PAR NOM ===\n");

        log.info("-- Toutes les mesures --");
        plcService.findAll(root).forEach(r -> log.info("  {}", r));

        log.info("\n-- Nom contenant 'setpoint' --");
        plcService.findByNameContaining(root, "setpoint").forEach(r -> log.info("  {}", r));

        log.info("\n-- Nom exact 'Pump rotation' --");
        MeasureSearchResult exact = plcService.findByNameExact(root, "Pump rotation");
        if (exact != null) log.info("  {}", exact);

        log.info("\n-- Nom commençant par 'Heating' --");
        plcService.findByNameStartingWith(root, "Heating").forEach(r -> log.info("  {}", r));

        log.info("\n-- Nom finissant par '1' --");
        plcService.findByNameEndingWith(root, "1").forEach(r -> log.info("  {}", r));

        log.info("\n-- Nom correspondant au regex '.*setpoint.*' --");
        plcService.findByNameMatching(root, ".*setpoint.*").forEach(r -> log.info("  {}", r));

        // ==================== RECHERCHE PAR ID ====================
        log.info("\n=== RECHERCHE PAR ID ===\n");

        log.info("-- Par id 4991488301727744 --");
        MeasureSearchResult byId = plcService.findById(root, 4991488301727744L);
        if (byId != null) log.info("  {}", byId);

        log.info("\n-- Par liste d'ids --");
        plcService.findByIds(root, List.of(4991488301727744L, 5256415037882368L))
                .forEach(r -> log.info("  {}", r));

        log.info("\n-- Par plage d'id [5000000000000000, 6000000000000000] --");
        plcService.findByIdRange(root, 5000000000000000L, 6000000000000000L)
                .forEach(r -> log.info("  {}", r));

        // ==================== RECHERCHE PAR DATATYPE ====================
        log.info("\n=== RECHERCHE PAR DATATYPE ===\n");

        log.info("-- Par dataType Float --");
        plcService.findByDataType(root, DataType.FLOAT).forEach(r -> log.info("  {}", r));

        log.info("\n-- Par dataTypes Float ou Double --");
        plcService.findByDataTypes(root, DataType.FLOAT, DataType.DOUBLE)
                .forEach(r -> log.info("  {}", r));

        // ==================== RECHERCHE PAR CATEGORIE ====================
        log.info("\n=== RECHERCHE PAR CATEGORIE ===\n");

        log.info("-- Mesures dans catégorie 'PAC-1' --");
        plcService.findByCategoryName(root, "PAC-1").forEach(r -> log.info("  {}", r));

        log.info("\n-- Mesures dans catégorie id 6010898520997888 --");
        plcService.findByCategoryId(root, 6010898520997888L).forEach(r -> log.info("  {}", r));

        log.info("\n-- Catégorie par nom 'binary-value' --");
        Category cat = plcService.getCategoryByName(root, "binary-value");
        if (cat != null) log.info("  id={}, nom={}", cat.getId(), cat.getName());

        log.info("\n-- Toutes les catégories --");
        plcService.getAllCategories(root).forEach(c -> log.info("  {} (id={})", c.getName(), c.getId()));

        // ==================== RECHERCHE COMBINEE ====================
        log.info("\n=== RECHERCHE COMBINEE ===\n");

        log.info("-- Nom contenant 'setpoint' ET dataType Float --");
        plcService.findByNameAndDataType(root, "setpoint", DataType.FLOAT)
                .forEach(r -> log.info("  {}", r));

        log.info("\n-- Dans catégorie 'Analogic-values' avec dataType Float --");
        plcService.findInCategoryByDataType(root, "Analogic-values", DataType.FLOAT)
                .forEach(r -> log.info("  {}", r));

        // ==================== STATISTIQUES ====================
        log.info("\n=== STATISTIQUES ===\n");

        log.info("Nombre total de mesures : {}", plcService.countAllMeasures(root));
        log.info("Nombre de mesures Float : {}", plcService.countByDataType(root, DataType.FLOAT));
        log.info("Nombre de mesures Boolean : {}", plcService.countByDataType(root, DataType.BOOLEAN));
        log.info("Types de données distincts : {}", plcService.getDistinctDataTypes(root));
    }
}
