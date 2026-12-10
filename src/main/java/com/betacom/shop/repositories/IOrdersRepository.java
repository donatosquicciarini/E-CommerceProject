package com.betacom.shop.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.betacom.shop.enums.OrderStatus;
import com.betacom.shop.models.Orders;

public interface IOrdersRepository extends JpaRepository<Orders, Integer> {

	List<Orders> findByUserId(Integer userId);

	boolean existsByUserId(Integer userId);
	
	List<Orders> findByStatus(OrderStatus status);
}
