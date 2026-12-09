package com.betacom.shop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.betacom.shop.models.OrderItems;

@Repository
public interface IOrderItemsRepository extends JpaRepository<OrderItems, Integer>{

}
