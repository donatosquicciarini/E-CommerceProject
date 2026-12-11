package com.betacom.shop.productsvariant;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

import com.betacom.shop.dto.input.ProductsVariantReq;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import com.betacom.shop.models.Categories;
import com.betacom.shop.models.Products;
import com.betacom.shop.repositories.ICategoriesRepository;
import com.betacom.shop.repositories.IProductsRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@SpringBootTest
public class ProductsVariantTestData {

    public static final String PRODOTTO_A = "PROD-A";
    public static final String PRODOTTO_B = "PROD-B";
    public static final String CATEGORIA_MOTOCICLI = "MOTOCICLI";

    @Autowired
    private ICategoriesRepository categoriesRepo;

    @Autowired
    private IProductsRepository productsRepo;

    public void prepare() {
        log.debug("prepare productsVariantTestData");

        Categories catMotocicl = categoriesRepo.findByNameIgnoreCase(CATEGORIA_MOTOCICLI);
        if (catMotocicl == null) {
            catMotocicl = new Categories();
            catMotocicl.setName(CATEGORIA_MOTOCICLI);
            catMotocicl = categoriesRepo.save(catMotocicl);
        }

        Products prodA = productsRepo.findByName(PRODOTTO_A).orElse(null);
        if (prodA == null) {
            prodA = new Products();
            prodA.setCategory(catMotocicl);
            prodA.setName(PRODOTTO_A);
            prodA.setBrand(Brand.VENUM);
            prodA.setDescription(" Prodotto A per test");
            prodA.setPrice(new BigDecimal("199.99"));
            prodA.setActive(true);
            prodA = productsRepo.save(prodA);
        }

        Products prodB = productsRepo.findByName(PRODOTTO_B).orElse(null);
        if (prodB == null) {
            prodB = new Products();
            prodB.setCategory(catMotocicl);
            prodB.setName(PRODOTTO_B);
            prodB.setBrand(Brand.LEONE);
            prodB.setDescription(" Prodotto B per test");
            prodB.setPrice(new BigDecimal("299.99"));
            prodB.setActive(true);
            prodB = productsRepo.save(prodB);
        }
    }

    public Integer productId(String product) {
        switch (product) {
            case PRODOTTO_A: return productsRepo.findByName(PRODOTTO_A).map(Products::getId).orElse(null);
            case PRODOTTO_B: return productsRepo.findByName(PRODOTTO_B).map(Products::getId).orElse(null);
            default: return null;
        }
    }

    public ProductsVariantReq variantReq(Integer productId, Size size, Color color) {
        return ProductsVariantReq.builder()
                .productId(productId)
                .size(size)
                .color(color)
                .stockQuantity(10)
                .active(true)
                .build();
    }
}