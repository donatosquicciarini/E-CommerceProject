package com.betacom.shop.services.interfaces;

import java.util.List;
import java.util.Optional;

import com.betacom.shop.dto.input.ProductsReq;
import com.betacom.shop.dto.output.ProductsDTO;
import com.betacom.shop.enums.Brand;

public interface IProductsServices {

    ProductsDTO create(ProductsReq req);
    ProductsDTO update(Integer id, ProductsReq req);

    Optional<ProductsDTO> findById(Integer id);

    List<ProductsDTO> findAll();
    List<ProductsDTO> findByCategoryId(Integer categoryId);
    List<ProductsDTO> findByBrand(Brand brand);
    List<ProductsDTO> findByNameContainingIgnoreCase(String name);
    List<ProductsDTO> findByActive(Boolean active);

    ProductsDTO delete(Integer id);
}