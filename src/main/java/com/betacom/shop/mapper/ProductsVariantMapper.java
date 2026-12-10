package com.betacom.shop.mapper;

import java.util.List;

import com.betacom.shop.dto.input.ProductsVariantReq;
import com.betacom.shop.dto.output.ProductsVariantDTO;
import com.betacom.shop.models.Products;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;

public class ProductsVariantMapper {

    public static ProductsVariantDTO buildProductsVariantDTO(ProductsVariant variant) {
        return ProductsVariantDTO.builder()
                .id(variant.getId())
                .productId(variant.getProducts().getId())
                .size(variant.getSize())
                .color(variant.getColor())
                .price(variant.getPrice())
                .stock(variant.getStock())
                .sku(variant.getSku())
                .active(variant.getActive())
                .build();
    }

    public static List<ProductsVariantDTO> buildProductsVariantDTO(List<ProductsVariant> variants) {
        return variants.stream()
                .map(ProductsVariantMapper::buildProductsVariantDTO)
                .toList();
    }

    public static ProductsVariant buildProductsVariant(ProductsVariantReq req, Products products) {
        ProductsVariant variant = new ProductsVariant();
        variant.setProducts(products);
        variant.setSize(req.getSize());
        variant.setColor(req.getColor());
        variant.setPrice(req.getPrice());
        variant.setStock(req.getStock());
        variant.setSku(req.getSku());
        variant.setActive(req.getActive());
        return variant;
    }

    public static void updateProductsVariant(ProductsVariantReq req, ProductsVariant variant) {
        variant.setSize(req.getSize());
        variant.setColor(req.getColor());
        variant.setPrice(req.getPrice());
        variant.setStock(req.getStock());
        variant.setSku(req.getSku());
        variant.setActive(req.getActive());
    }
}