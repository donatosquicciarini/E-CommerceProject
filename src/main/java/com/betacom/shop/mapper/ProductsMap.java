package com.betacom.shop.mapper;

import java.util.List;

import com.betacom.shop.dto.input.ProductsReq;
import com.betacom.shop.dto.output.ProductsDTO;
import com.betacom.shop.models.Categories;
import com.betacom.shop.models.Products;

public class ProductsMap {

    public static ProductsDTO buildProductsDTO(Products p) {
        return ProductsDTO.builder()
                .id(p.getId())
                .categoryId(p.getCategory().getId())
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
                .map(ProductsMap::buildProductsDTO)
                .toList();
    }

    public static Products buildProducts(ProductsReq req, Categories category) {

        Products products = new Products();

        products.setCategory(category);
        products.setName(req.getName());
        products.setBrand(req.getBrand());
        products.setDescription(req.getDescription());
        products.setPrice(req.getPrice());
        products.setImageUrl(req.getImageUrl());
        products.setActive(req.getActive());

        return products;
    }

    public static void updateProducts(ProductsReq req, Products products, Categories category) {

        products.setCategory(category);
        products.setName(req.getName());
        products.setBrand(req.getBrand());
        // campi facoltativi: cambiano solo se il client li manda
        if (req.getDescription() != null) products.setDescription(req.getDescription());
        products.setPrice(req.getPrice());
        if (req.getImageUrl() != null) products.setImageUrl(req.getImageUrl());
        products.setActive(req.getActive());
    }
}