package com.betacom.shop.services.implementations;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.ReviewsReq;
import com.betacom.shop.dto.output.ReviewsDTO;
import com.betacom.shop.enums.OrderStatus;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.mapper.ReviewsMap;
import com.betacom.shop.models.Products;
import com.betacom.shop.models.Reviews;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.IOrderItemsRepository;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.repositories.IReviewsRepository;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.security.CurrentUser;
import com.betacom.shop.services.interfaces.IReviewsServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class ReviewsImpl implements IReviewsServices {

	private final IReviewsRepository reviewsR;
	private final IUsersRepository usersR;
	private final IProductsRepository productsR;
	private final IOrderItemsRepository orderItemsR;
	private final CurrentUser currentUser;

	@Transactional
	@Override
	public void create(Integer userId, ReviewsReq req) throws Exception {
		log.debug("create {}", req);

		// la recensione è sempre a nome dell'utente loggato
		Users user = usersR.findById(userId)
				.orElseThrow(() -> new ShopException("user-ntfnd"));
		Products product = productsR.findById(req.getProductId())
				.orElseThrow(() -> new ShopException("prod-ntfnd"));

		if (reviewsR.existsByUserIdAndProductId(user.getId(), product.getId()))
			throw new ShopException("rev-fnd");

		// si può recensire solo un prodotto ricevuto (ordine consegnato)
		if (!orderItemsR.existsByOrderUserIdAndVariantProductIdAndOrderStatus(
				user.getId(), product.getId(), OrderStatus.DELIVERED))
			throw new ShopException("rev-not-purchased");

		Reviews review = new Reviews();
		review.setRating(req.getRating());
		review.setComment(req.getComment());
		review.setUser(user);
		review.setProduct(product);
		review.setReviewDate(LocalDateTime.now());
		reviewsR.save(review);
	}

	@Transactional
	@Override
	public void update(Integer userId, ReviewsReq req) throws Exception {
		log.debug("update {}", req);

		Reviews review = reviewsR.findById(req.getId())
				.orElseThrow(() -> new ShopException("rev-ntfnd"));
		currentUser.checkOwner(userId, review.getUser().getId(), "rev-forbidden");

		if (req.getRating() != null) review.setRating(req.getRating());
		if (req.getComment() != null) review.setComment(req.getComment());

		reviewsR.save(review);
	}

	@Transactional
	@Override
	public void delete(Integer userId, Integer id) throws Exception {
		log.debug("delete {}", id);

		Reviews review = reviewsR.findById(id)
				.orElseThrow(() -> new ShopException("rev-ntfnd"));
		currentUser.checkOwner(userId, review.getUser().getId(), "rev-forbidden");
		reviewsR.delete(review);
	}

	@Transactional(readOnly = true)
	@Override
	public List<ReviewsDTO> list() throws Exception {
		log.debug("list");
		return ReviewsMap.buildReviewsDTO(reviewsR.findAll());
	}

	@Transactional(readOnly = true)
	@Override
	public ReviewsDTO getById(Integer id) throws Exception {
		log.debug("getById {}", id);
		Reviews review = reviewsR.findById(id)
				.orElseThrow(() -> new ShopException("rev-ntfnd"));
		return ReviewsMap.buildReviewsDTO(review);
	}

	@Transactional(readOnly = true)
	@Override
	public List<ReviewsDTO> listByProduct(Integer productId) throws Exception {
		log.debug("listByProduct {}", productId);
		if (!productsR.existsById(productId))
			throw new ShopException("prod-ntfnd");
		return ReviewsMap.buildReviewsDTO(reviewsR.findByProductIdOrderByReviewDateDesc(productId));
	}

	@Transactional(readOnly = true)
	@Override
	public List<ReviewsDTO> listByUser(Integer userId) throws Exception {
		log.debug("listByUser {}", userId);
		if (!usersR.existsById(userId))
			throw new ShopException("user-ntfnd");
		return ReviewsMap.buildReviewsDTO(reviewsR.findByUserIdOrderByReviewDateDesc(userId));
	}

	@Transactional(readOnly = true)
	@Override
	public Double averageRating(Integer productId) throws Exception {
		log.debug("averageRating {}", productId);
		if (!productsR.existsById(productId))
			throw new ShopException("prod-ntfnd");
		Double avg = reviewsR.averageRatingByProductId(productId);
		return avg != null ? avg : 0.0;
	}
}
