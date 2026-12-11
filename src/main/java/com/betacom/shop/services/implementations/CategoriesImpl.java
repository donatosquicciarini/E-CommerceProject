package com.betacom.shop.services.implementations;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.CategoriesReq;
import com.betacom.shop.dto.output.CategoriesDTO;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.mapper.CategoriesMap;
import com.betacom.shop.models.Categories;
import com.betacom.shop.repositories.ICategoriesRepository;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.services.interfaces.ICategoriesServices;

@Service
public class CategoriesImpl implements ICategoriesServices {

    @Autowired
    private ICategoriesRepository categoriesRepository;

    @Autowired
    private IProductsRepository productsRepository;

    @Transactional
    @Override
    public CategoriesDTO create(CategoriesReq req) {

        // senza spazi iniziali/finali: "Guanti" e "Guanti " sono la stessa categoria
        req.setName(req.getName().trim());

        if (categoriesRepository.existsByNameIgnoreCase(req.getName()))
            throw new ShopException("cat-fnd");

        Categories categories = CategoriesMap.buildCategories(req);

        Categories saved = categoriesRepository.save(categories);

        return CategoriesMap.buildCategoriesDTO(saved);
    }

    @Transactional
    @Override
    public CategoriesDTO update(Integer id, CategoriesReq req) {

        Categories categories = categoriesRepository.findById(id)
                .orElseThrow(() -> new ShopException("cat-ntfnd"));

        req.setName(req.getName().trim());

        if (categoriesRepository.existsByNameIgnoreCaseAndIdNot(req.getName(), id))
            throw new ShopException("cat-fnd");

        CategoriesMap.updateCategories(req, categories);

        Categories saved = categoriesRepository.save(categories);

        return CategoriesMap.buildCategoriesDTO(saved);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<CategoriesDTO> findById(Integer id) {

        return categoriesRepository.findById(id)
                .map(CategoriesMap::buildCategoriesDTO);
    }

    @Transactional(readOnly = true)
    @Override
    public List<CategoriesDTO> findAll() {

        return categoriesRepository.findAll()
                .stream()
                .map(CategoriesMap::buildCategoriesDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public CategoriesDTO delete(Integer id) {

        Categories categories = categoriesRepository.findById(id)
                .orElseThrow(() -> new ShopException("cat-ntfnd"));

        if (productsRepository.existsByCategoryId(id))
            throw new ShopException("cat-has-prod");

        categoriesRepository.delete(categories);

        return CategoriesMap.buildCategoriesDTO(categories);
    }
}