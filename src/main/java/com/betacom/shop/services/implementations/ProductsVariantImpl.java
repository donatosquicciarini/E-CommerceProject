package com.betacom.shop.services.implementations;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.ProductsVariantReq;
import com.betacom.shop.dto.output.ProductsVariantDTO;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.mapper.ProductsVariantMap;
import com.betacom.shop.models.Products;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.repositories.ICartItemsRepository;
import com.betacom.shop.repositories.IOrderItemsRepository;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.services.interfaces.IProductsVariantServices;

@Service
public class ProductsVariantImpl implements IProductsVariantServices {

    @Autowired
    private IProductsVariantRepository variantRepository;

    @Autowired
    private IProductsRepository productsRepository;

    @Autowired
    private IOrderItemsRepository orderItemsRepository;

    @Autowired
    private ICartItemsRepository cartItemsRepository;

    @Transactional
    @Override
    public ProductsVariantDTO create(ProductsVariantReq req) {
        Products products = productsRepository.findById(req.getProductId())
                .orElseThrow(() -> new ShopException("prod-ntfnd"));

        // stessa taglia e colore già presenti per questo prodotto
        if (variantRepository.existsByProductIdAndSizeAndColor(products.getId(), req.getSize(), req.getColor()))
            throw new ShopException("var-fnd");

        ProductsVariant variant = ProductsVariantMap.buildProductsVariant(req, products);
        ProductsVariant saved = variantRepository.save(variant);
        return ProductsVariantMap.buildProductsVariantDTO(saved);
    }

    @Transactional
    @Override
    public ProductsVariantDTO update(ProductsVariantReq req) {
        ProductsVariant variant = variantRepository.findById(req.getId())
                .orElseThrow(() -> new ShopException("var-ntfnd"));

        if (variantRepository.existsByProductIdAndSizeAndColorAndIdNot(
                variant.getProduct().getId(), req.getSize(), req.getColor(), variant.getId()))
            throw new ShopException("var-fnd");

        ProductsVariantMap.updateProductsVariant(req, variant);
        ProductsVariant saved = variantRepository.save(variant);
        return ProductsVariantMap.buildProductsVariantDTO(saved);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<ProductsVariantDTO> findById(Integer id) {
        return variantRepository.findById(id)
                .map(ProductsVariantMap::buildProductsVariantDTO);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ProductsVariantDTO> findAll() {
        return variantRepository.findAll()
                .stream()
                .map(ProductsVariantMap::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Override
    public List<ProductsVariantDTO> findByProductId(Integer productId) {
        return variantRepository.findByProductId(productId)
                .stream()
                .map(ProductsVariantMap::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Override
    public List<ProductsVariantDTO> findBySize(Size size) {
        return variantRepository.findBySize(size)
                .stream()
                .map(ProductsVariantMap::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Override
    public List<ProductsVariantDTO> findByColor(Color color) {
        return variantRepository.findByColor(color)
                .stream()
                .map(ProductsVariantMap::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Override
    public List<ProductsVariantDTO> findByActive(Boolean active) {
        return variantRepository.findByActive(active)
                .stream()
                .map(ProductsVariantMap::buildProductsVariantDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public ProductsVariantDTO delete(Integer id) {
        ProductsVariant variant = variantRepository.findById(id)
                .orElseThrow(() -> new ShopException("var-ntfnd"));

        // una variante già ordinata o presente in un carrello non si può cancellare: va disattivata
        if (orderItemsRepository.existsByVariantId(id) || cartItemsRepository.existsByVariantId(id))
            throw new ShopException("var-in-use");

        variantRepository.delete(variant);
        return ProductsVariantMap.buildProductsVariantDTO(variant);
    }
}