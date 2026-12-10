package com.betacom.shop.reviews;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.betacom.shop.dto.input.ReviewsReq;
import com.betacom.shop.dto.output.ReviewsDTO;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.services.interfaces.IReviewsServices;
import com.betacom.shop.services.interfaces.IUsersServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ReviewsServiceTest {

	@Autowired
	private IReviewsServices reviewsS;

	@Autowired
	private IUsersServices usersS;

	@Autowired
	private ReviewsTestData data;

	private ReviewsReq review(Integer userId, Integer productId, Integer rating) {
		return ReviewsReq.builder()
				.userId(userId)
				.productId(productId)
				.rating(rating)
				.comment("Ottimi guantoni")
				.build();
	}

	@Test
	@Order(1)
	public void setup() throws Exception {
		log.debug("setup");
		data.prepare();
	}

	@Test
	@Order(2)
	public void create() throws Exception {
		log.debug("create");
		Integer prodA = data.productId(ReviewsTestData.PRODOTTO_A);
		reviewsS.create(review(data.userId(ReviewsTestData.COMPRATORE), prodA, 4));

		List<ReviewsDTO> lR = reviewsS.listByProduct(prodA);
		assertEquals(1, lR.size());
		assertEquals(4, lR.get(0).getRating());
		assertEquals(ReviewsTestData.COMPRATORE, lR.get(0).getUsername());
	}

	@Test
	@Order(3)
	public void createGiaRecensito() {
		log.debug("createGiaRecensito");
		ReviewsReq req = review(data.userId(ReviewsTestData.COMPRATORE),
				data.productId(ReviewsTestData.PRODOTTO_A), 5);

		ShopException ex = assertThrows(ShopException.class, () -> reviewsS.create(req));
		assertEquals("rev-fnd", ex.getMessage());
	}

	@Test
	@Order(4)
	public void createOrdineNonConsegnato() {
		log.debug("createOrdineNonConsegnato");
		// il prodotto B è in un ordine SHIPPED, non ancora DELIVERED
		ReviewsReq req = review(data.userId(ReviewsTestData.COMPRATORE),
				data.productId(ReviewsTestData.PRODOTTO_B), 3);

		ShopException ex = assertThrows(ShopException.class, () -> reviewsS.create(req));
		assertEquals("rev-not-purchased", ex.getMessage());
	}

	@Test
	@Order(5)
	public void createMaiAcquistato() {
		log.debug("createMaiAcquistato");
		ReviewsReq req = review(data.userId(ReviewsTestData.CURIOSO),
				data.productId(ReviewsTestData.PRODOTTO_A), 3);

		ShopException ex = assertThrows(ShopException.class, () -> reviewsS.create(req));
		assertEquals("rev-not-purchased", ex.getMessage());
	}

	@Test
	@Order(6)
	public void createUtenteOProdottoInesistente() {
		log.debug("createUtenteOProdottoInesistente");
		Integer prodA = data.productId(ReviewsTestData.PRODOTTO_A);
		Integer userId = data.userId(ReviewsTestData.COMPRATORE);

		ShopException ex = assertThrows(ShopException.class,
				() -> reviewsS.create(review(99999, prodA, 3)));
		assertEquals("user-ntfnd", ex.getMessage());

		ex = assertThrows(ShopException.class,
				() -> reviewsS.create(review(userId, 99999, 3)));
		assertEquals("prod-ntfnd", ex.getMessage());
	}

	@Test
	@Order(7)
	public void averageRating() throws Exception {
		log.debug("averageRating");
		assertEquals(4.0, reviewsS.averageRating(data.productId(ReviewsTestData.PRODOTTO_A)));
		// nessuna recensione: deve restituire 0.0, non null
		assertEquals(0.0, reviewsS.averageRating(data.productId(ReviewsTestData.PRODOTTO_B)));
	}

	@Test
	@Order(8)
	public void updateSoloRating() throws Exception {
		log.debug("updateSoloRating");
		ReviewsDTO prima = reviewsS.listByUser(data.userId(ReviewsTestData.COMPRATORE)).get(0);

		ReviewsReq req = ReviewsReq.builder()
				.id(prima.getId())
				.rating(5)
				.build();   // comment null: non deve essere cancellato
		reviewsS.update(req);

		ReviewsDTO dopo = reviewsS.getById(prima.getId());
		assertEquals(5, dopo.getRating());
		assertEquals("Ottimi guantoni", dopo.getComment());
	}

	@Test
	@Order(9)
	public void delete() throws Exception {
		log.debug("delete");
		Integer id = reviewsS.listByUser(data.userId(ReviewsTestData.COMPRATORE)).get(0).getId();

		reviewsS.delete(id);

		ShopException ex = assertThrows(ShopException.class, () -> reviewsS.getById(id));
		assertEquals("rev-ntfnd", ex.getMessage());
	}

	@Test
	@Order(10)
	public void deleteUtenteConOrdini() {
		log.debug("deleteUtenteConOrdini");
		Integer userId = data.userId(ReviewsTestData.COMPRATORE);

		ShopException ex = assertThrows(ShopException.class, () -> usersS.delete(userId));
		assertEquals("user-has-orders", ex.getMessage());
	}
}
