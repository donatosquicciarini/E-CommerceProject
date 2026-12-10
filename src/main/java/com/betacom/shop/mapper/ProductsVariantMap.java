package com.betacom.shop.mapper;

import java.util.List;

import com.betacom.shop.dto.input.ProductsVariantReq;
import com.betacom.shop.dto.output.ProductsVariantDTO;
import com.betacom.shop.models.Products;
import com.betacom.shop.models.ProductsVariant;

public class ProductsVariantMap {

    public static ProductsVariantDTO buildProductsVariantDTO(ProductsVariant variant) {
        return ProductsVariantDTO.builder()
                .id(variant.getId())
                .productId(variant.getProduct().getId())
                .size(variant.getSize())
                .color(variant.getColor())
                .stockQuantity(variant.getStockQuantity())
                .active(variant.getActive())
                .build();
    }

    public static List<ProductsVariantDTO> buildProductsVariantDTO(List<ProductsVariant> variants) {
        return variants.stream()
                .map(ProductsVariantMap::buildProductsVariantDTO)
                .toList();
    }

    public static ProductsVariant buildProductsVariant(ProductsVariantReq req, Products product) {
        ProductsVariant variant = new ProductsVariant();
        variant.setProduct(product);
        variant.setSize(req.getSize());
        variant.setColor(req.getColor());
        variant.setStockQuantity(req.getStockQuantity());
        // se non specificato, la variante nasce attiva
        variant.setActive(req.getActive() != null ? req.getActive() : true);
        return variant;
    }

    public static void updateProductsVariant(ProductsVariantReq req, ProductsVariant variant) {
        variant.setSize(req.getSize());
        variant.setColor(req.getColor());
        variant.setStockQuantity(req.getStockQuantity());
        // active cambia solo se il client lo manda
        if (req.getActive() != null) variant.setActive(req.getActive());
    }
}