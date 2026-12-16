package com.betacom.shop.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import com.betacom.shop.carts.CartsTestData;
import com.betacom.shop.dto.input.OrderItemsReq;
import com.betacom.shop.dto.input.OrdersReq;
import com.betacom.shop.dto.output.OrderItemsDTO;
import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.enums.Size;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.orders.OrdersTestData;
import com.betacom.shop.services.interfaces.IOrderItemsServices;
import com.betacom.shop.services.interfaces.IOrdersServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@WithMockUser(username = CartsTestData.CLIENTE, roles = "ADMIN")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OrderItemsServiceTest {

	@Autowired
	private IOrderItemsServices orderItemsS;

	@Autowired
	private IOrdersServices ordersS;

	@Autowired
	private OrdersTestData data;

	private static Integer idOrdine;

	// ---------- helper ----------

	private OrderItemsReq req(Integer orderId, String prodotto, Size size, Integer quantity) {
		return OrderItemsReq.builder()
				.orderId(orderId)
				.variantId(data.variantId(prodotto, size))
				.quantity(quantity)
				.build();
	}

	private void errore(String codice, Executable codiceDaEseguire) {
		ShopException ex = assertThrows(ShopException.class, codiceDaEseguire);
		assertEquals(codice, ex.getMessage());
	}

	private Integer variantM() {
		return data.variantId(OrdersTestData.PRODOTTO, Size.M);
	}

	private int stockM() {
		return data.stock(variantM());
	}

	// ---------- setup ----------

	@Test
	@Order(1)
	public void setup() throws Exception {
		log.debug("setup");
		data.prepare();

		// serve un ordine esistente a cui agganciare le righe
		ordersS.create(data.userId(), OrdersReq.builder()
				.shippingAddress("Via Roma 1")
				.items(List.of(req(null, OrdersTestData.PRODOTTO, Size.M, 1)))
				.build());
		idOrdine = ordersS.myOrders(data.userId()).stream()
				.max(Comparator.comparing(OrdersDTO::getId)).orElseThrow().getId();
	}

	// ---------- create ----------

	@Test
	@Order(2)
	public void listByOrderConRigaDellOrdine() throws Exception {
		log.debug("listByOrderConRigaDellOrdine");
		List<OrderItemsDTO> righe = orderItemsS.listByOrder(data.userId(), idOrdine);

		assertEquals(1, righe.size());
		assertEquals(idOrdine, righe.get(0).getOrderId());
		assertEquals(1, righe.get(0).getQuantity());
		assertEquals(variantM(), righe.get(0).getVariant().getId());
	}

	@Test
	@Order(3)
	public void create() throws Exception {
		log.debug("create");
		int stockPrima = stockM();

		BigDecimal totaleRiga = orderItemsS.create(req(idOrdine, OrdersTestData.PRODOTTO, Size.M, 2));

		assertEquals(0, new BigDecimal("100.00").compareTo(totaleRiga), "prezzo 50.00 x 2");
		assertEquals(stockPrima - 2, stockM());

		List<OrderItemsDTO> righe = orderItemsS.listByOrder(data.userId(), idOrdine);
		assertEquals(2, righe.size());
		OrderItemsDTO nuova = righe.stream().max(Comparator.comparing(OrderItemsDTO::getId)).orElseThrow();
		assertEquals(2, nuova.getQuantity());
		assertEquals(0, OrdersTestData.PREZZO.compareTo(nuova.getPurchasePrice()));
	}

	@Test
	@Order(4)
	public void createQuantitaEsattamenteUgualeAlloStock() throws Exception {
		log.debug("createQuantitaEsattamenteUgualeAlloStock");
		Integer variantId = variantM();
		int stockOriginale = stockM();
		data.setStock(variantId, 3);

		try {
			orderItemsS.create(req(idOrdine, OrdersTestData.PRODOTTO, Size.M, 3));
			assertEquals(0, stockM(), "con quantita' = stock lo stock arriva a zero");

			errore("stock-insuff", () -> orderItemsS.create(req(idOrdine, OrdersTestData.PRODOTTO, Size.M, 1)));
		} finally {
			data.setStock(variantId, stockOriginale);
		}
	}

	@Test
	@Order(5)
	public void createErrori() {
		log.debug("createErrori");
		int stockPrima = stockM();

		errore("ordit-quantity-invalid", () -> orderItemsS.create(req(idOrdine, OrdersTestData.PRODOTTO, Size.M, 0)));
		errore("ordit-quantity-invalid", () -> orderItemsS.create(req(idOrdine, OrdersTestData.PRODOTTO, Size.M, -1)));
		errore("ordit-quantity-invalid", () -> orderItemsS.create(req(idOrdine, OrdersTestData.PRODOTTO, Size.M, null)));
		errore("ord-ntfnd", () -> orderItemsS.create(req(9999, OrdersTestData.PRODOTTO, Size.M, 1)));
		errore("var-ntact", () -> orderItemsS.create(req(idOrdine, OrdersTestData.PRODOTTO, Size.S, 1)));
		errore("prod-ntact", () -> orderItemsS.create(req(idOrdine, OrdersTestData.PRODOTTO_SPENTO, Size.M, 1)));
		errore("stock-insuff", () -> orderItemsS.create(req(idOrdine, OrdersTestData.PRODOTTO, Size.L, 3)));

		OrderItemsReq inesistente = req(idOrdine, OrdersTestData.PRODOTTO, Size.M, 1);
		inesistente.setVariantId(9999);
		errore("var-ntfnd", () -> orderItemsS.create(inesistente));

		assertEquals(stockPrima, stockM(), "gli errori non devono toccare lo stock");
	}

	// ---------- list ----------

	@Test
	@Order(6)
	public void listByOrderNonModificatoDagliErrori() throws Exception {
		log.debug("listByOrderNonModificatoDagliErrori");
		// righe create con successo: setup (1), create (2), quantita' uguale allo stock (3).
		// createErrori non deve averne aggiunte altre
		assertEquals(3, orderItemsS.listByOrder(data.userId(), idOrdine).size());
	}

	@Test
	@Order(7)
	public void listByOrderInesistente() throws Exception {
		log.debug("listByOrderInesistente");
		assertEquals(0, orderItemsS.listByOrder(data.userId(), 9999).size());
	}

	@Test
	@Order(8)
	public void listByVariant() throws Exception {
		log.debug("listByVariant");
		List<OrderItemsDTO> righe = orderItemsS.listByVariant(variantM());

		assertTrue(righe.size() >= 2);
		assertTrue(righe.stream().allMatch(r -> r.getVariant().getId().equals(variantM())));
		assertTrue(righe.stream().anyMatch(r -> r.getOrderId().equals(idOrdine)));

		assertEquals(0, orderItemsS.listByVariant(9999).size());
	}

	@Test
	@Order(9)
	public void list() throws Exception {
		log.debug("list");
		assertTrue(orderItemsS.list().size() >= orderItemsS.listByOrder(data.userId(), idOrdine).size());
	}

	// ---------- cleanup ----------

	@Test
	@Order(99)
	public void cleanup() throws Exception {
		log.debug("cleanup");
		data.pulisci();
		assertEquals(0, orderItemsS.listByOrder(data.userId(), idOrdine).size());
	}
}
