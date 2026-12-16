package com.betacom.shop.orders;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.betacom.shop.carts.CartsTestData;
import com.betacom.shop.dto.input.CartItemReq;
import com.betacom.shop.dto.input.OrderItemsReq;
import com.betacom.shop.dto.input.OrdersReq;
import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.enums.Size;
import com.betacom.shop.services.interfaces.ICartsServices;
import com.betacom.shop.services.interfaces.IOrdersServices;

import com.betacom.shop.TestAuth;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OrdersControllerTest {

	private static final String INDIRIZZO = "Via Roma 1";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private OrdersTestData data;

	@Autowired
	private CartsTestData carts;

	@Autowired
	private IOrdersServices ordersS;

	@Autowired
	private ICartsServices cartsS;

	@BeforeEach
	public void login() throws Exception {
		carts.prepare();   // non fa niente se i dati esistono già
		TestAuth.login(carts.userId(), Roles.ADMIN);
	}

	// ---------- helper ----------

	private OrderItemsReq riga(String prodotto, Size size, Integer quantity) {
		return OrderItemsReq.builder()
				.variantId(data.variantId(prodotto, size))
				.quantity(quantity)
				.build();
	}

	private OrdersReq ordine(String indirizzo, List<OrderItemsReq> righe) {
		return OrdersReq.builder().shippingAddress(indirizzo).items(righe).build();
	}

	private OrdersReq ordineM(Integer quantity) {
		return ordine(INDIRIZZO, List.of(riga(OrdersTestData.PRODOTTO, Size.M, quantity)));
	}

	private ResultActions send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder,
			Object body) throws Exception {
		return mockMvc.perform(builder.contentType(MediaType.APPLICATION_JSON)
				.content(body instanceof String s ? s : objectMapper.writeValueAsString(body)));
	}

	private ResultActions createRest(Object body) throws Exception {
		return send(post("/rest/orders/create"), body);
	}

	private ResultActions createFromCartRest(OrdersReq body) throws Exception {
		return send(post("/rest/orders/createFromCart"), body);
	}

	private ResultActions updateRest(OrdersReq body) throws Exception {
		return send(patch("/rest/orders/update"), body);
	}

	private ResultActions changeStatusRest(Object id, String status) throws Exception {
		return mockMvc.perform(patch("/rest/orders/changeStatus")
				.param("id", String.valueOf(id)).param("status", status));
	}

	private Integer idUltimoOrdine() throws Exception {
		return ordersS.myOrders(data.userId()).stream()
				.max(Comparator.comparing(OrdersDTO::getId)).orElseThrow().getId();
	}

	private int numeroOrdini() throws Exception {
		return ordersS.myOrders(data.userId()).size();
	}

	private static Integer idOrdine;

	// ---------- create ----------

	@Test
	@Order(1)
	public void createRest() throws Exception {
		log.debug("createRest");
		data.prepare();

		createRest(ordineM(2))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("Create Sucessfull"));

		idOrdine = idUltimoOrdine();

		mockMvc.perform(get("/rest/orders/myOrders"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].id").value(idOrdine))
			.andExpect(jsonPath("$[0].status").value("PENDING_PAYMENT"))
			.andExpect(jsonPath("$[0].total").value(100.0))
			.andExpect(jsonPath("$[0].shippingAddress").value(INDIRIZZO))
			.andExpect(jsonPath("$[0].items.length()").value(1))
			.andExpect(jsonPath("$[0].items[0].quantity").value(2));
	}

	@Test
	@Order(2)
	public void createNonValido() throws Exception {
		log.debug("createNonValido");
		List<OrderItemsReq> ok = List.of(riga(OrdersTestData.PRODOTTO, Size.M, 1));

		createRest(ordine("   ", ok))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-no-add"));

		createRest(ordine(INDIRIZZO, List.of()))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-no-items"));

		createRest(ordine(INDIRIZZO, List.of(riga(OrdersTestData.PRODOTTO, Size.M, 0))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ordit-quantity-invalid"));

		createRest(ordine(INDIRIZZO, List.of(riga(OrdersTestData.PRODOTTO, Size.M, null))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ordit-quantity-invalid"));

		OrderItemsReq senzaVariante = riga(OrdersTestData.PRODOTTO, Size.M, 1);
		senzaVariante.setVariantId(null);
		createRest(ordine(INDIRIZZO, List.of(senzaVariante)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ordit-no-var"));

		createRest("{non-json").andExpect(status().is4xxClientError());

		assertEquals(1, numeroOrdini(), "le richieste non valide non devono creare ordini");
	}

	@Test
	@Order(3)
	public void createErroriDiBusiness() throws Exception {
		log.debug("createErroriDiBusiness");
		createRest(ordine(INDIRIZZO, List.of(riga(OrdersTestData.PRODOTTO, Size.L, 3))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("stock-insuff"));

		createRest(ordine(INDIRIZZO, List.of(riga(OrdersTestData.PRODOTTO, Size.S, 1))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("var-ntact"));

		createRest(ordine(INDIRIZZO, List.of(riga(OrdersTestData.PRODOTTO_SPENTO, Size.M, 1))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("prod-ntact"));

		assertEquals(1, numeroOrdini());
	}

	// ---------- update ----------

	@Test
	@Order(4)
	public void updateRest() throws Exception {
		log.debug("updateRest");
		updateRest(OrdersReq.builder().id(idOrdine).shippingAddress("Nuova 2").build())
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("Update Sucessfull"));

		mockMvc.perform(get("/rest/orders/myOrders"))
			.andExpect(jsonPath("$[0].shippingAddress").value("Nuova 2"));
	}

	@Test
	@Order(5)
	public void updateNonValido() throws Exception {
		log.debug("updateNonValido");
		updateRest(OrdersReq.builder().shippingAddress("x").build())
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-no-id"));

		updateRest(OrdersReq.builder().id(9999).shippingAddress("x").build())
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-ntfnd"));

		updateRest(OrdersReq.builder().id(idOrdine).shippingAddress("   ").build())
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-no-add"));
	}

	// ---------- changeStatus ----------

	@Test
	@Order(6)
	public void changeStatusRest() throws Exception {
		log.debug("changeStatusRest");
		changeStatusRest(idOrdine, "PAID")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("Status updated"));

		mockMvc.perform(get("/rest/orders/listByStatus").param("status", "PAID"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].id").value(hasItem(idOrdine)));
	}

	@Test
	@Order(7)
	public void changeStatusNonValido() throws Exception {
		log.debug("changeStatusNonValido");
		changeStatusRest(idOrdine, "PENDING_PAYMENT")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-status-invalid"));

		changeStatusRest(9999, "PAID")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-ntfnd"));

		// parametri non validi o mancanti: dipende dal tuo exception handler, qui basta un 4xx
		changeStatusRest(idOrdine, "BOH").andExpect(status().is4xxClientError());
		mockMvc.perform(patch("/rest/orders/changeStatus").param("status", "PAID"))
			.andExpect(status().is4xxClientError());
	}

	@Test
	@Order(8)
	public void updateDopoSpedizione() throws Exception {
		log.debug("updateDopoSpedizione");
		changeStatusRest(idOrdine, "SHIPPED").andExpect(status().isOk());

		updateRest(OrdersReq.builder().id(idOrdine).shippingAddress("Tardi 3").build())
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-not-editable"));
	}

	// ---------- createFromCart ----------

	@Test
	@Order(9)
	public void createFromCartErrori() throws Exception {
		log.debug("createFromCartErrori");
		createFromCartRest(OrdersReq.builder().shippingAddress("  ").build())
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-no-add"));

		createFromCartRest(OrdersReq.builder().shippingAddress(INDIRIZZO).build())
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("cart-empty"));
	}

	@Test
	@Order(10)
	public void createFromCartRest() throws Exception {
		log.debug("createFromCartRest");
		int ordiniPrima = numeroOrdini();
		cartsS.addItem(data.userId(), CartItemReq.builder()
				.variantId(data.variantId(OrdersTestData.PRODOTTO, Size.M))
				.quantity(2)
				.build());

		createFromCartRest(OrdersReq.builder().shippingAddress(INDIRIZZO).build())
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("Create Sucessfull"));

		assertEquals(ordiniPrima + 1, numeroOrdini());
		assertEquals(0, cartsS.getCart(data.userId()).getItems().size());

		// il carrello e' vuoto: un secondo checkout deve fallire
		createFromCartRest(OrdersReq.builder().shippingAddress(INDIRIZZO).build())
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("cart-empty"));
	}

	// ---------- list ----------

	@Test
	@Order(11)
	public void listRest() throws Exception {
		log.debug("listRest");
		mockMvc.perform(get("/rest/orders/list"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].id").value(hasItem(idOrdine)));
	}

	@Test
	@Order(12)
	public void listByStatusNonValido() throws Exception {
		log.debug("listByStatusNonValido");
		mockMvc.perform(get("/rest/orders/listByStatus").param("status", "BOH")).andExpect(status().is4xxClientError());
	}

	// ---------- il cliente paga e annulla ----------

	@Test
	@Order(13)
	public void clientePagaEAnnullaRest() throws Exception {
		log.debug("clientePagaEAnnullaRest");
		TestAuth.login(data.userId(), Roles.USER);
		createRest(ordineM(1)).andExpect(status().isOk());
		Integer id = idUltimoOrdine();

		mockMvc.perform(patch("/rest/orders/pay/" + id))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("Pagamento registrato"));
		mockMvc.perform(patch("/rest/orders/cancel/" + id))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("Ordine annullato"));
		mockMvc.perform(patch("/rest/orders/cancel/" + id))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("ord-status-invalid"));
	}

	@Test
	@Order(14)
	public void changeStatusVietatoAlCliente() throws Exception {
		log.debug("changeStatusVietatoAlCliente");
		TestAuth.login(data.userId(), Roles.USER);
		changeStatusRest(idOrdine, "DELIVERED").andExpect(status().isForbidden());
	}

	// ---------- cleanup ----------

	@Test
	@Order(99)
	public void cleanup() throws Exception {
		log.debug("cleanup");
		data.pulisci();
		assertEquals(0, numeroOrdini());
	}
}
