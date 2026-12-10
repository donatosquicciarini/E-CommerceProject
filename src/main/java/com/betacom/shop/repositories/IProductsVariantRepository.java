package com.betacom.shop.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import com.betacom.shop.models.Products;
import com.betacom.shop.models.ProductsVariant;

public interface IProductsVariantRepository extends JpaRepository<ProductsVariant, Integer> {

    List<ProductsVariant> findByProducts(Products products);

    Optional<ProductsVariant> findBySku(String sku);

    List<ProductsVariant> findByProductsIdAndSizeAndColor(Integer productId, Size size, Color color);

    Boolean existsByProductsAndSizeAndColor(Products products, Size size, Color color);

    List<ProductsVariant> findByProductsId(Integer productId);

    List<ProductsVariant> findBySize(Size size);

    List<ProductsVariant> findByColor(Color color);

    List<ProductsVariant> findByActive(Boolean active);
}