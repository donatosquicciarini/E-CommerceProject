package com.betacom.shop.mapper;

import java.util.List;

import com.betacom.shop.dto.output.CategoriesDTO;
import com.betacom.shop.models.Categories;

public class CategoriesMap {

    public static CategoriesDTO buildCategoriesDTO(Categories c) {
        return CategoriesDTO.builder()
                .id(c.getId())
                .name(c.getName())
                .build();
    }

    public static List<CategoriesDTO> buildCategoriesDTO(List<Categories> lC) {
        return lC.stream()
                .map(c -> buildCategoriesDTO(c))
                .toList();
    }
}