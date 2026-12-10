package com.betacom.shop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.Orders;

public interface IOrdersRepository extends JpaRepository<Orders, Integer>{

}
