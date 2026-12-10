package com.betacom.shop.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.betacom.shop.models.Reviews;

public interface IReviewsRepository extends JpaRepository<Reviews, Integer> {

	List<Reviews> findByProductIdOrderByReviewDateDesc(Integer productId);

	List<Reviews> findByUserIdOrderByReviewDateDesc(Integer userId);

	boolean existsByUserIdAndProductId(Integer userId, Integer productId);

	void deleteByUserId(Integer userId);

	@Query("select avg(r.rating) from Reviews r where r.product.id = :productId")
	Double averageRatingByProductId(@Param("productId") Integer productId);

	boolean existsByProductId(Integer productId);
}
