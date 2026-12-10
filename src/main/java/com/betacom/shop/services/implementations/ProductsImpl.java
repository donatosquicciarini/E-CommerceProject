package com.betacom.shop.services.implementations;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.betacom.shop.dto.input.ProductsReq;
import com.betacom.shop.dto.output.ProductsDTO;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.mapper.ProductsMap;
import com.betacom.shop.models.Categories;
import com.betacom.shop.models.Products;
import com.betacom.shop.repositories.ICategoriesRepository;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.services.interfaces.IProductsServices;

@Service
public class ProductsImpl implements IProductsServices{

	  @Autowired
	    private IProductsRepository productsRepository;

	    @Autowired
	    private ICategoriesRepository categoriesRepository;

	    @Override
	    public ProductsDTO create(ProductsReq req) {

	        Categories category = categoriesRepository.findById(req.getCategoryId())
	                .orElseThrow(() -> new RuntimeException("Categoria non trovata"));

	        Products products = ProductsMap.buildProducts(req, category);

	        Products saved = productsRepository.save(products);

	        return ProductsMap.buildProductsDTO(saved);
	    }

	    @Override
	    public ProductsDTO update(Integer id, ProductsReq req) {

	        Products products = productsRepository.findById(id)
	                .orElseThrow(() -> new RuntimeException("Prodotto non trovato"));

	        Categories category = categoriesRepository.findById(req.getCategoryId())
	                .orElseThrow(() -> new RuntimeException("Categoria non trovata"));

	        ProductsMap.updateProducts(req, products, category);

	        Products saved = productsRepository.save(products);

	        return ProductsMap.buildProductsDTO(saved);
	    }

	    @Override
	    public Optional<ProductsDTO> findById(Integer id) {

	        return productsRepository.findById(id)
	                .map(ProductsMap::buildProductsDTO);
	    }

	    @Override
	    public List<ProductsDTO> findAll() {

	        return productsRepository.findAll()
	                .stream()
	                .map(ProductsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Override
	    public List<ProductsDTO> findByCategoryId(Integer categoryId) {

	        return productsRepository.findByCategoryId(categoryId)
	                .stream()
	                .map(ProductsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Override
	    public List<ProductsDTO> findByBrand(Brand brand) {

	        return productsRepository.findByBrand(brand)
	                .stream()
	                .map(ProductsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Override
	    public List<ProductsDTO> findByNameContainingIgnoreCase(String name) {

	        return productsRepository.findByNameContainingIgnoreCase(name)
	                .stream()
	                .map(ProductsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Override
	    public List<ProductsDTO> findByActive(Boolean active) {

	        return productsRepository.findByActive(active)
	                .stream()
	                .map(ProductsMap::buildProductsDTO)
	                .collect(Collectors.toList());
	    }

	    @Override
	    public ProductsDTO delete(Integer id) {

	        Products products = productsRepository.findById(id)
	                .orElseThrow(() -> new RuntimeException("Prodotto non trovato"));

	        productsRepository.delete(products);

	        return ProductsMap.buildProductsDTO(products);
	    }
}
