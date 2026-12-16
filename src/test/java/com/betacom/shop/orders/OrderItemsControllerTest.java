package com.betacom.shop.orders;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.betacom.shop.TestAuth;
import com.betacom.shop.carts.CartsTestData;
import com.betacom.shop.dto.input.OrderItemsReq;
import com.betacom.shop.dto.input.OrdersReq;
import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.enums.Size;
import com.betacom.shop.orders.OrdersTestData;
import com.betacom.shop.services.interfaces.IOrdersServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OrderItemsControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OrdersTestData data;

	@Autowired
	private CartsTestData carts;

	@Autowired
	private IOrdersServices ordersS;

	private static Integer idOrdine;

	@BeforeEach
	public void login() throws Exception {
		carts.prepare();   // non fa niente se i dati esistono già
		TestAuth.login(carts.userId(), Roles.ADMIN);
	}

	private Integer variantM() {
		return data.variantId(OrdersTestData.PRODOTTO, Size.M);
	}

	@Test
	@Order(1)
	public void setup() throws Exception {
		log.debug("setup");
		data.prepare();

		// un ordine con due righe (M x1 e M x2) su cui leggere
		ordersS.create(data.userId(), OrdersReq.builder()
				.shippingAddress("Via Roma 1")
				.items(List.of(
						OrderItemsReq.builder().variantId(variantM()).quantity(1).build(),
						OrderItemsReq.builder().variantId(variantM()).quantity(2).build()))
				.build());
		idOrdine = ordersS.myOrders(data.userId()).stream()
				.max(Comparator.comparing(OrdersDTO::getId)).orElseThrow().getId();
	}

	@Test
	@Order(2)
	public void listByOrderRest() throws Exception {
		log.debug("listByOrderRest");
		mockMvc.perform(get("/rest/orderItems/listByOrder").param("orderId", String.valueOf(idOrdine)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[*].orderId").value(hasItem(idOrdine)))
			.andExpect(jsonPath("$[*].quantity").value(hasItems(1, 2)))
			.andExpect(jsonPath("$[0].purchasePrice").value(50.0))
			.andExpect(jsonPath("$[0].variant.id").value(variantM()));
	}

	@Test
	@Order(3)
	public void listByOrderInesistente() throws Exception {
		log.debug("listByOrderInesistente");
		mockMvc.perform(get("/rest/orderItems/listByOrder").param("orderId", "9999"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@Order(4)
	public void listByVariantRest() throws Exception {
		log.debug("listByVariantRest");
		mockMvc.perform(get("/rest/orderItems/listByVariant").param("variantId", String.valueOf(variantM())))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].orderId").value(hasItem(idOrdine)));

		mockMvc.perform(get("/rest/orderItems/listByVariant").param("variantId", "9999"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@Order(5)
	public void listRest() throws Exception {
		log.debug("listRest");
		mockMvc.perform(get("/rest/orderItems/list"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].orderId").value(hasItem(idOrdine)));
	}

	@Test
	@Order(6)
	public void parametriMancantiONonValidi() throws Exception {
		log.debug("parametriMancantiONonValidi");
		// lo status esatto dipende dal tuo exception handler: qui basta un 4xx
		mockMvc.perform(get("/rest/orderItems/listByOrder")).andExpect(status().is4xxClientError());
		mockMvc.perform(get("/rest/orderItems/listByOrder").param("orderId", "abc")).andExpect(status().is4xxClientError());
		mockMvc.perform(get("/rest/orderItems/listByVariant")).andExpect(status().is4xxClientError());
	}

	@Test
	@Order(99)
	public void cleanup() throws Exception {
		log.debug("cleanup");
		data.pulisci();
		assertEquals(0, ordersS.myOrders(data.userId()).size());
	}
}
