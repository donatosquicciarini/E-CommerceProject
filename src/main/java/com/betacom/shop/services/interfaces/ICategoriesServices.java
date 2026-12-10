package com.betacom.shop.services.interfaces;

import java.util.List;
import java.util.Optional;

import com.betacom.shop.dto.input.CategoriesReq;
import com.betacom.shop.dto.output.CategoriesDTO;

public interface ICategoriesServices {

    CategoriesDTO create(CategoriesReq req);
    CategoriesDTO update(Integer id, CategoriesReq req);

    Optional<CategoriesDTO> findById(Integer id);

    List<CategoriesDTO> findAll();

    CategoriesDTO delete(Integer id);
}