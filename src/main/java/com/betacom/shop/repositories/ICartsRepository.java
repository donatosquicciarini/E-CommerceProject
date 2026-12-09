package com.betacom.shop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.Carts;

public interface ICartsRepository extends JpaRepository<Carts, Integer> {

	Optional<Carts>findByUserId(Integer userId);
	
}
