package com.betacom.shop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.Categories;

public interface ICategoriesRepository extends JpaRepository<Categories, Integer> {

	boolean existsByName(String name);

	boolean existsByNameAndIdNot(String name, Integer id);
}
