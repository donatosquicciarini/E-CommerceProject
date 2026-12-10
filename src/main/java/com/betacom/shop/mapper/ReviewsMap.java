package com.betacom.shop.mapper;

import java.util.List;

import com.betacom.shop.dto.output.ReviewsDTO;
import com.betacom.shop.models.Reviews;

public class ReviewsMap {
	
	public static ReviewsDTO buildReviewsDTO(Reviews review) {
		return ReviewsDTO.builder()
				.id(review.getId())
				.rating(review.getRating())
				.comment(review.getComment())
				.reviewDate(review.getReviewDate())
				.userId(review.getUser().getId())
				.username(review.getUser().getUsername())
				.productId(review.getProduct().getId())
				.build();
	}

	public static List<ReviewsDTO> buildReviewsDTO(List<Reviews> lR) {
		return lR.stream()
				.map(r -> buildReviewsDTO(r))
				.toList();
	}
}
