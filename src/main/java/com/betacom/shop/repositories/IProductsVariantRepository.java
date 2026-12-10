package com.betacom.shop.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import com.betacom.shop.models.ProductsVariant;

public interface IProductsVariantRepository extends JpaRepository<ProductsVariant, Integer> {

    List<ProductsVariant> findByProductId(Integer productId);

    Optional<ProductsVariant> findByProductIdAndSizeAndColor(Integer productId, Size size, Color color);

    boolean existsByProductIdAndSizeAndColor(Integer productId, Size size, Color color);

    List<ProductsVariant> findBySize(Size size);

    List<ProductsVariant> findByColor(Color color);

    List<ProductsVariant> findByActive(Boolean active);

    boolean existsByProductIdAndSizeAndColorAndIdNot(Integer productId, Size size, Color color, Integer id);

    boolean existsByProductId(Integer productId);
}
