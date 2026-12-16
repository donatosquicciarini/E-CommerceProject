package com.betacom.shop.carts;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.test.web.servlet.ResultActions;

import com.betacom.shop.TestAuth;
import com.betacom.shop.dto.input.CartItemReq;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.enums.Size;
import com.betacom.shop.services.interfaces.ICartsServices;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CartsControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private CartsTestData data;

	@Autowired
	private ICartsServices cartsS;

	@BeforeEach
	public void login() throws Exception {
		data.prepare();   // non fa niente se i dati esistono già
		TestAuth.login(data.userId(), Roles.ADMIN);
	}

	private CartItemReq add(Integer quantity) {
		return CartItemReq.builder()
				.variantId(data.variantId(CartsTestData.PRODOTTO, Size.M))
				.quantity(quantity)
				.build();
	}

	private ResultActions addRest(CartItemReq req) throws Exception {
		return mockMvc.perform(post("/rest/cart/addItem")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)));
	}

	@Test
	@Order(1)
	public void addItemRest() throws Exception {
		log.debug("addItemRest");

		addRest(add(1))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("Creazione riuscita"));
	}

	@Test
	@Order(2)
	public void addItemNonValido() throws Exception {
		log.debug("addItemNonValido");
		addRest(add(0))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("cart-quantity-invalid"));
	}

	@Test
	@Order(3)
	public void getCartRest() throws Exception {
		log.debug("getCartRest");
		mockMvc.perform(get("/rest/cart/getCart"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items.length()").value(1))
			.andExpect(jsonPath("$.items[0].quantity").value(1));
		mockMvc.perform(get("/rest/users/me"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.cartSize").value(1));
	}

	@Test
	@Order(4)
	public void updateItemSenzaId() throws Exception {
		log.debug("updateItemSenzaId");
		mockMvc.perform(patch("/rest/cart/updateItem")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(CartItemReq.builder().quantity(2).build())))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("cart-no-id"));
	}

	@Test
	@Order(5)
	public void deleteItemRest() throws Exception {
		log.debug("deleteItemRest");
		Integer rigaId = cartsS.getCart(data.userId()).getItems().get(0).getId();

		mockMvc.perform(delete("/rest/cart/deleteItem/{id}", rigaId))
			.andExpect(status().isOk());

		mockMvc.perform(delete("/rest/cart/deleteItem/{id}", rigaId))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("cart-item-ntfnd"));
	}
}
