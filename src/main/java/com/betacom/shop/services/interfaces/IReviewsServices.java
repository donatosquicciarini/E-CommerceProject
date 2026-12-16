package com.betacom.shop.services.interfaces;

import java.util.List;

import com.betacom.shop.dto.input.ReviewsReq;
import com.betacom.shop.dto.output.ReviewsDTO;

public interface IReviewsServices {

	void create(Integer userId, ReviewsReq req) throws Exception;
	void update(Integer userId, ReviewsReq req) throws Exception;
	void delete(Integer userId, Integer id) throws Exception;

	List<ReviewsDTO> list() throws Exception;
	ReviewsDTO getById(Integer id) throws Exception;
	List<ReviewsDTO> listByProduct(Integer productId) throws Exception;
	List<ReviewsDTO> listByUser(Integer userId) throws Exception;

	Double averageRating(Integer productId) throws Exception;
}
