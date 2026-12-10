package com.betacom.shop.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.OrderItems;

public interface IOrderItemsRepository extends JpaRepository<OrderItems, Integer> {

	List<OrderItems> findByOrderId(Integer orderId);
}
