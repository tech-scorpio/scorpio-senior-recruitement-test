/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

package com.scorpio;

import java.util.List;

/**
 *
 * @author nroumila
 */
public interface PicService {


    public  List<Result>  findMeasuresByName(final Category category ,final String name);
    
    public  List<Result>  findMeasuresByDataType(final Category category ,final DataType dataType);

    public  List<Result>  findMeasuresById(final Category category ,final long id);
}
