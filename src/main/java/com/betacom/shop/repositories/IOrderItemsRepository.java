package com.betacom.shop.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.enums.OrderStatus;
import com.betacom.shop.models.OrderItems;

public interface IOrderItemsRepository extends JpaRepository<OrderItems, Integer> {

	List<OrderItems> findByOrderId(Integer orderId);

	// true se l'utente ha un ordine nello stato indicato con una variante del prodotto
	boolean existsByOrderUserIdAndVariantProductIdAndOrderStatus(Integer userId, Integer productId, OrderStatus status);
	
	
	List<OrderItems> findByVariantId(Integer variantId);

	boolean existsByVariantId(Integer variantId);
}
