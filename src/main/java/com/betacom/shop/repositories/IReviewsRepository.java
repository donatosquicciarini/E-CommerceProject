package com.betacom.shop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.Reviews;

public interface IReviewsRepository extends JpaRepository<Reviews, Integer>{

}
