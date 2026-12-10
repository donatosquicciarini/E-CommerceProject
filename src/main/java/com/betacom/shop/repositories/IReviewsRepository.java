package com.betacom.shop.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.Reviews;

public interface IReviewsRepository extends JpaRepository<Reviews, Integer> {

	List<Reviews> findByProductId(Integer productId);

	boolean existsByUserIdAndProductId(Integer userId, Integer productId);
}
