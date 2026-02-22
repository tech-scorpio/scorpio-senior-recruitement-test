package com.scorpio;

import java.io.IOException;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class Plc {

    public static void main(String[] args) throws IOException {

        PicServiceImpl picService = new PicServiceImpl();
        Category category =picService.loadTree();
        System.out.println(category);
        System.out.println("###### FIND BY MEASURE NAME ########");
        List<Result> resultList = picService.findMeasuresByName(category,"Heating");

        System.out.println( resultList);

    }
}
