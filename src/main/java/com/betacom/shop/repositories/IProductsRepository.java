package com.betacom.shop.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.enums.Brand;
import com.betacom.shop.models.Products;

public interface IProductsRepository extends JpaRepository<Products, Integer> {

    List<Products> findByCategoryId(Integer categoryId);

    List<Products> findByBrand(Brand brand);

    List<Products> findByNameContainingIgnoreCase(String name);

    List<Products> findByActive(Boolean active);

    boolean existsByCategoryId(Integer categoryId);

    Optional<Products> findByName(String name);
}