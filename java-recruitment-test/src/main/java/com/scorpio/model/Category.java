package com.scorpio;


import java.util.List;

/**
 *
 * @author nroumila
 */
public record Category(
    long id, 
    String name, 
    List<Category> categories, 
    List<Measure> measures
) {}
