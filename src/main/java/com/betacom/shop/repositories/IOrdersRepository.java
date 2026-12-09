package com.betacom.shop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.betacom.shop.models.Orders;

@Repository
public interface IOrdersRepository extends JpaRepository<Orders, Integer>{

}
