package com.betacom.shop.services.implementations;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.betacom.shop.dto.input.ProductsVariantReq;
import com.betacom.shop.dto.output.ProductsVariantDTO;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import com.betacom.shop.mapper.ProductsVariantMapper;
import com.betacom.shop.models.Products;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.services.interfaces.IProductsVariantServices;

@Service
public class ProductsVariantImpl implements IProductsVariantServices {

    @Autowired
    private IProductsVariantRepository variantRepository;

    @Autowired
    private IProductsRepository productsRepository;

    @Override
    public ProductsVariantDTO create(ProductsVariantReq req) {
        Products products = productsRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Prodotto non trovato"));

        ProductsVariant variant = ProductsVariantMapper.buildProductsVariant(req, products);
        ProductsVariant saved = variantRepository.save(variant);
        return ProductsVariantMapper.buildProductsVariantDTO(saved);
    }

    @Override
    public ProductsVariantDTO update(Integer id, ProductsVariantReq req) {
        ProductsVariant variant = variantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Variante non trovata"));
        ProductsVariantMapper.updateProductsVariant(req, variant);
        ProductsVariant saved = variantRepository.save(variant);
        return ProductsVariantMapper.buildProductsVariantDTO(saved);
    }

    @Override
    public Optional<ProductsVariantDTO> findById(Integer id) {
        return variantRepository.findById(id)
                .map(ProductsVariantMapper::buildProductsVariantDTO);
    }

    @Override
    public List<ProductsVariantDTO> findAll() {
        return variantRepository.findAll()
                .stream()
                .map(ProductsVariantMapper::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductsVariantDTO> findByProductId(Integer productId) {
        Products products = new Products();
        products.setId(productId);
        return variantRepository.findByProducts(products)
                .stream()
                .map(ProductsVariantMapper::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductsVariantDTO> findBySize(Size size) {
        return variantRepository.findBySize(size)
                .stream()
                .map(ProductsVariantMapper::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductsVariantDTO> findByColor(Color color) {
        return variantRepository.findByColor(color)
                .stream()
                .map(ProductsVariantMapper::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductsVariantDTO> findByActive(Boolean active) {
        return variantRepository.findByActive(active)
                .stream()
                .map(ProductsVariantMapper::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ProductsVariantDTO> findBySku(String sku) {
        return variantRepository.findBySku(sku)
                .map(ProductsVariantMapper::buildProductsVariantDTO);
    }

    @Override
    public ProductsVariantDTO delete(Integer id) {
        ProductsVariant variant = variantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Variante non trovata"));
        variantRepository.delete(variant);
        return ProductsVariantMapper.buildProductsVariantDTO(variant);
    }
}