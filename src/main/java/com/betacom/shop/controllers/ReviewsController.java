package com.betacom.shop.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.betacom.shop.dto.input.ReviewsReq;
import com.betacom.shop.dto.input.ValidationGroup;
import com.betacom.shop.dto.output.ResponseDTO;
import com.betacom.shop.services.interfaces.IReviewsServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/reviews")
public class ReviewsController {

	private final IReviewsServices reviewsS;

	@PostMapping("/create")
	public ResponseEntity<ResponseDTO> create(
			@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
			@Validated(ValidationGroup.Create.class)
			@RequestBody ReviewsReq req) throws Exception {
		log.debug("create {}", req);
		reviewsS.create(userId.intValue(), req);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Create successfull").build());
	}

	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(
			@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
			@Validated(ValidationGroup.Update.class)
			@RequestBody ReviewsReq req) throws Exception {
		log.debug("update {}", req);
		reviewsS.update(userId.intValue(), req);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Update successfull").build());
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<ResponseDTO> delete(
			@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
			@PathVariable Integer id) throws Exception {
		log.debug("delete {}", id);
		reviewsS.delete(userId.intValue(), id);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Delete successfull").build());
	}

	@GetMapping("/list")
	public ResponseEntity<Object> list() throws Exception {
		log.debug("list");
		return ResponseEntity.ok(reviewsS.list());
	}

	@GetMapping("/getById")
	public ResponseEntity<Object> getById(@RequestParam Integer id) throws Exception {
		log.debug("getById {}", id);
		return ResponseEntity.ok(reviewsS.getById(id));
	}

	@GetMapping("/list/product/{productId}")
	public ResponseEntity<Object> listByProduct(@PathVariable Integer productId) throws Exception {
		log.debug("listByProduct {}", productId);
		return ResponseEntity.ok(reviewsS.listByProduct(productId));
	}

	@GetMapping("/list/user/{userId}")
	public ResponseEntity<Object> listByUser(@PathVariable Integer userId) throws Exception {
		log.debug("listByUser {}", userId);
		return ResponseEntity.ok(reviewsS.listByUser(userId));
	}

	@GetMapping("/average/{productId}")
	public ResponseEntity<Object> averageRating(@PathVariable Integer productId) throws Exception {
		log.debug("averageRating {}", productId);
		return ResponseEntity.ok(reviewsS.averageRating(productId));
	}
}
