package com.betacom.shop.services.implementations;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.ProductsReq;
import com.betacom.shop.dto.output.ProductsDTO;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.mapper.ProductsMap;
import com.betacom.shop.models.Categories;
import com.betacom.shop.models.Products;
import com.betacom.shop.repositories.ICategoriesRepository;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.repositories.IReviewsRepository;
import com.betacom.shop.services.interfaces.IProductsServices;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductsImpl implements IProductsServices{

	    private final IProductsRepository productsRepository;
	    private final ICategoriesRepository categoriesRepository;
	    private final IProductsVariantRepository variantRepository;
	    private final IReviewsRepository reviewsRepository;
	    private final ProductsMap productsMap;

	    @Transactional
	    @Override
	    public ProductsDTO create(ProductsReq req) {

	        Categories category = categoriesRepository.findById(req.getCategoryId())
	                .orElseThrow(() -> new ShopException("cat-ntfnd"));

	        Products products = ProductsMap.buildProducts(req, category);

	        Products saved = productsRepository.save(products);

	        return productsMap.buildProductsDTO(saved);
	    }

	    @Transactional
	    @Override
	    public ProductsDTO update(Integer id, ProductsReq req) {

	        Products products = productsRepository.findById(id)
	                .orElseThrow(() -> new ShopException("prod-ntfnd"));

	        Categories category = categoriesRepository.findById(req.getCategoryId())
	                .orElseThrow(() -> new ShopException("cat-ntfnd"));

	        ProductsMap.updateProducts(req, products, category);

	        Products saved = productsRepository.save(products);

	        return productsMap.buildProductsDTO(saved);
	    }

	    @Transactional(readOnly = true)
	    @Override
	    public Optional<ProductsDTO> findById(Integer id) {

	        return productsRepository.findById(id)
	                .map(productsMap::buildProductsDTO);
	    }

	    @Transactional(readOnly = true)
	    @Override
	    public List<ProductsDTO> findAll() {

	        return productsRepository.findAll()
	                .stream()
	                .map(productsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Transactional(readOnly = true)
	    @Override
	    public List<ProductsDTO> findByCategoryId(Integer categoryId) {

	        return productsRepository.findByCategoryId(categoryId)
	                .stream()
	                .map(productsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Transactional(readOnly = true)
	    @Override
	    public List<ProductsDTO> findByBrand(Brand brand) {

	        return productsRepository.findByBrand(brand)
	                .stream()
	                .map(productsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Transactional(readOnly = true)
	    @Override
	    public List<ProductsDTO> findByNameContainingIgnoreCase(String name) {

	        return productsRepository.findByNameContainingIgnoreCase(name)
	                .stream()
	                .map(productsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Transactional(readOnly = true)
	    @Override
	    public List<ProductsDTO> findByActive(Boolean active) {

	        return productsRepository.findByActive(active)
	                .stream()
	                .map(productsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Transactional
	    @Override
	    public ProductsDTO delete(Integer id) {

	        Products products = productsRepository.findById(id)
	                .orElseThrow(() -> new ShopException("prod-ntfnd"));

	        // un prodotto con varianti o recensioni non si può cancellare: va disattivato
	        if (variantRepository.existsByProductId(id))
	            throw new ShopException("prod-has-var");
	        if (reviewsRepository.existsByProductId(id))
	            throw new ShopException("prod-has-rev");

	        productsRepository.delete(products);

	        return productsMap.buildProductsDTO(products);
	    }
}
