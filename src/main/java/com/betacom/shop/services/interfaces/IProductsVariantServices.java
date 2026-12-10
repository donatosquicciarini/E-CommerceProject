package com.betacom.shop.services.interfaces;

import java.util.List;
import java.util.Optional;

import com.betacom.shop.dto.input.ProductsVariantReq;
import com.betacom.shop.dto.output.ProductsVariantDTO;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;

public interface IProductsVariantServices {

    ProductsVariantDTO create(ProductsVariantReq req);

    ProductsVariantDTO update(Integer id, ProductsVariantReq req);

    Optional<ProductsVariantDTO> findById(Integer id);

    List<ProductsVariantDTO> findAll();

    List<ProductsVariantDTO> findByProductId(Integer productId);

    List<ProductsVariantDTO> findBySize(Size size);

    List<ProductsVariantDTO> findByColor(Color color);

    List<ProductsVariantDTO> findByActive(Boolean active);

    Optional<ProductsVariantDTO> findBySku(String sku);

    ProductsVariantDTO delete(Integer id);
}