package com.betacom.shop.reviews;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.betacom.shop.TestAuth;
import com.betacom.shop.dto.input.ReviewsReq;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.repositories.IReviewsRepository;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ReviewsControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ReviewsTestData data;

	@Autowired
	private IReviewsRepository reviewsR;

	@BeforeEach
	public void login() throws Exception {
		data.prepare();   // non fa niente se i dati esistono già
		TestAuth.login(data.userId(ReviewsTestData.COMPRATORE), Roles.ADMIN);
	}

	private ReviewsReq review(Integer rating) {
		return ReviewsReq.builder()
				.productId(data.productId(ReviewsTestData.PRODOTTO_A))
				.rating(rating)
				.comment("Recensione dal controller")
				.build();
	}

	@Test
	@Order(1)
	public void createRest() throws Exception {
		log.debug("createRest");

		mockMvc.perform(post("/rest/reviews/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(review(4))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("Create successfull"));
	}

	@Test
	@Order(2)
	public void createRatingNonValido() throws Exception {
		log.debug("createRatingNonValido");
		mockMvc.perform(post("/rest/reviews/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(review(6))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("rev-rating-invalid"));
	}

	@Test
	@Order(3)
	public void createSenzaProdotto() throws Exception {
		log.debug("createSenzaProdotto");
		ReviewsReq req = review(4);
		req.setProductId(null);

		mockMvc.perform(post("/rest/reviews/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("rev-no-prod"));
	}

	@Test
	@Order(4)
	public void updateSenzaId() throws Exception {
		log.debug("updateSenzaId");
		ReviewsReq req = ReviewsReq.builder().rating(3).build();

		mockMvc.perform(patch("/rest/reviews/update")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("rev-no-id"));
	}

	@Test
	@Order(5)
	public void listEMediaPerProdotto() throws Exception {
		log.debug("listEMediaPerProdotto");
		Integer prodA = data.productId(ReviewsTestData.PRODOTTO_A);

		mockMvc.perform(get("/rest/reviews/list/product/{productId}", prodA))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].rating").value(4));

		mockMvc.perform(get("/rest/reviews/average/{productId}", prodA))
			.andExpect(status().isOk())
			.andExpect(content().string("4.0"));
	}

	@Test
	@Order(6)
	public void deleteRest() throws Exception {
		log.debug("deleteRest");
		Integer id = reviewsR.findByUserIdOrderByReviewDateDesc(
				data.userId(ReviewsTestData.COMPRATORE)).get(0).getId();

		mockMvc.perform(delete("/rest/reviews/delete/{id}", id))
			.andExpect(status().isOk());

		mockMvc.perform(get("/rest/reviews/getById").param("id", id.toString()))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("rev-ntfnd"));
	}
}
