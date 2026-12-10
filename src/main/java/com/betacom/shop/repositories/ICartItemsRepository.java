package com.betacom.shop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.CartItems;

public interface ICartItemsRepository extends JpaRepository<CartItems, Integer>{

	
	Optional<CartItems> findByCartIdAndVariantId(Integer cartId, Integer variantId);

	boolean existsByVariantId(Integer variantId);
}
