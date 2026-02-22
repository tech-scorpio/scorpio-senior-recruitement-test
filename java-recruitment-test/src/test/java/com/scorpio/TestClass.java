/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.scorpio;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
/**
 *
 * @author nroumila
 */

public class TestClass {

    
    private final PicServiceImpl pciService = new PicServiceImpl();
    private Category category ;



    @BeforeEach
    void setUp() {
       
        this.category = pciService.loadTree();
    }

    @Test
    void testload()
    {
        assertFalse(category == null);    

    }  


    @Test
    void findMeasureByName_success_with_size_3()
    {
        List<Result> results = pciService.findMeasuresByName(category,"Heating");
        assertTrue(results.size()== 3);

    }

    @Test
    void findMeasureByName_success_with_path()
    {

    List<Result> results = pciService.findMeasuresByName(category,"Heating");
    final boolean pathFound = results.stream().anyMatch(e->StringUtils.equalsIgnoreCase(e.path(), "/root/PAC-2/Analogic-values/"));
    assertTrue(pathFound);

    }


    @Test
    void findMeasureByName_empty_if_notfound()
    {

    List<Result> results = pciService.findMeasuresByName(category,"toto");
    assertTrue(results.isEmpty());
    
    }

    @Test
    void findMeasureByDataType_success_with_size()
    {

    List<Result> results = pciService.findMeasuresByDataType(category,DataType.FLOAT);
    assertTrue(results.size()== 3);
    }


    @Test
    void findMeasureByDataType_success_with_path()
    {

    List<Result> results = pciService.findMeasuresByDataType(category,DataType.FLOAT);
    final boolean pathFound = results.stream().anyMatch(e->StringUtils.equalsIgnoreCase(e.path(), "/root/PAC-2/Analogic-values/"));
    assertTrue(pathFound,"le path [/root/PAC-2/Analogic-values/] n'a pas été retrouvé pour la mesure avec DateType = FLOAT");
    
    }


    @Test
    void findMeasureById_success()
    {

    Measure expectedMeasure = new Measure(6627611130200064L, "Cooling setpoint 1", DataType.FLOAT);    
    List<Result> results = pciService.findMeasuresById(category,6627611130200064L);

     boolean found = results.stream()
                           .anyMatch(r -> r.measure().equals(expectedMeasure));
    assertTrue(found, "La mesure attendue n'a pas  été trouvée dans les résultats");
    }


    @Test
    void findMeasureByName_Categorie_Null_Empty()
    {

    List<Result> results = pciService.findMeasuresByName(null,"TOTO");


    assertTrue(results.isEmpty(),"le resultat doit etre une liste vide");
    }

}
