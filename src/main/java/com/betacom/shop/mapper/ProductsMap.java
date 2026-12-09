package com.betacom.shop.mapper;

import java.util.List;

import com.betacom.shop.dto.output.ProductsDTO;
import com.betacom.shop.models.Products;

public class ProductsMap {

    public static ProductsDTO buildProductsDTO(Products p) {
        return ProductsDTO.builder()
                .id(p.getId())
                .categoryId(p.getCategories().getId())
                .name(p.getName())
                .brand(p.getBrand())
                .description(p.getDescription())
                .price(p.getPrice())
                .imageUrl(p.getImageUrl())
                .active(p.getActive())
                .build();
    }

    public static List<ProductsDTO> buildProductsDTO(List<Products> lP) {
        return lP.stream()
                .map(p -> buildProductsDTO(p))
                .toList();
    }
}