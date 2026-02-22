/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.scorpio;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.NoArgsConstructor;

/**
 *
 * @author nroumila
 */
@NoArgsConstructor
public class PicServiceImpl implements PicService{


    private final ObjectMapper objectMapper = new ObjectMapper();


  

    public Category loadTree(){
        
        try {

            InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("bacnetPlcTree.json");

            Category category = objectMapper.readValue(is, Category.class);
            System.out.println("Fichier de l'automate a été chargé avec succès !");
            
            return category;
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger le fichier", e);
        }
    }



    @Override
    public List<Result> findMeasuresByName(final Category category ,final String name) {
       
        if (category == null || name == null) {
            return Collections.emptyList();
        }
        List<Result> listResult = new ArrayList<>();
        findMeasuresByname(category, name, listResult, "/");
        return listResult; 
    }



    @Override
    public List<Result> findMeasuresByDataType(final Category category , final DataType dataType) {

        // TODO Auto-generated method stub
        if (category == null || dataType == null) {
            return Collections.emptyList();
        }
        List<Result> listResult = new ArrayList<>();
        findMeasuresByDataType(category, dataType, listResult, "/");
        return listResult;     }



    @Override
    public List<Result> findMeasuresById( final Category category , final long id) {
        // TODO Auto-generated method stub
        if (category == null) {
            return Collections.emptyList();
        }
        List<Result> listResult = new ArrayList<>();
        findMeasuresById(category, id, listResult, "/");
        return listResult;      }


    private void findMeasuresByname(Category currenCategory, String name,List<Result> results,String path) {
        // TODO Auto-generated method stub



        String currentPatrh = path.concat(currenCategory.name()).concat("/");
        
        if (currenCategory.measures() != null){
            currenCategory.measures().stream()
            .filter(m -> StringUtils.containsIgnoreCase(m.name(), name))
            .forEach(m -> results.add(new Result(currentPatrh, m)));

        }

        //TODO Async witht Completable future
        if (currenCategory.categories() != null) {
            currenCategory.categories().forEach(c -> findMeasuresByname(c, name, results, currentPatrh));
        }
        
       
    }


        private void findMeasuresByDataType(Category currenCategory, DataType datatype ,List<Result> results,String path) {
        // TODO Auto-generated method stub



        String currentPatrh = path.concat(currenCategory.name()).concat("/");
        
        if (currenCategory.measures() != null){
            currenCategory.measures().stream()
            .filter(m -> m.dataType() == datatype)
            .forEach(m -> results.add(new Result(currentPatrh, m)));

        }

        //TODO Async witht Completable future
        if (currenCategory.categories() != null) {
            currenCategory.categories().forEach(c -> findMeasuresByDataType(c, datatype, results, currentPatrh));
        }
        
       
    }

    private void findMeasuresById(Category currenCategory, Long id ,List<Result> results,String path) {
        // TODO Auto-generated method stub

        String currentPatrh = path.concat(currenCategory.name()).concat("/");
        
        if (currenCategory.measures() != null){
            currenCategory.measures().stream()
            .filter(m -> m.id() == id)
            .forEach(m -> results.add(new Result(currentPatrh, m)));

        }

        //TODO Async witht Completable future
        if (currenCategory.categories() != null) {
            currenCategory.categories().forEach(c -> findMeasuresById(c, id, results, currentPatrh));
        }
        
       
    }
}
