package com.betacom.shop.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import com.betacom.shop.dto.input.CartItemReq;
import com.betacom.shop.dto.input.OrderItemsReq;
import com.betacom.shop.dto.input.OrdersReq;
import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.enums.OrderStatus;
import com.betacom.shop.enums.Size;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.services.interfaces.ICartsServices;
import com.betacom.shop.services.interfaces.IOrderItemsServices;
import com.betacom.shop.services.interfaces.IOrdersServices;
import com.betacom.shop.services.interfaces.IUsersServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@WithMockUser(username = CartsTestData.CLIENTE, roles = "ADMIN")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OrdersServiceTest {

	private static final String INDIRIZZO = "Via Roma 1";

	@Autowired
	private IOrdersServices ordersS;

	@Autowired
	private ICartsServices cartsS;

	@Autowired
	private OrdersTestData data;

	@Autowired
	private IUsersServices usersS;

	@Autowired
	private IOrderItemsServices orderItemsS;

	@Autowired
	private IUsersRepository usersR;

	// id dell'ordine "principale" che attraversa tutti gli stati (creato in createOrdine)
	private static Integer idOrdine;

	// ---------- helper ----------

	private OrderItemsReq riga(String prodotto, Size size, Integer quantity) {
		return OrderItemsReq.builder()
				.variantId(data.variantId(prodotto, size))
				.quantity(quantity)
				.build();
	}

	private OrdersReq ordine(String indirizzo, OrderItemsReq... righe) {
		return OrdersReq.builder()
				.shippingAddress(indirizzo)
				.items(List.of(righe))
				.build();
	}

	private OrdersReq ordineM(Integer quantity) {
		return ordine(INDIRIZZO, riga(OrdersTestData.PRODOTTO, Size.M, quantity));
	}

	private void errore(String codice, Executable codiceDaEseguire) {
		ShopException ex = assertThrows(ShopException.class, codiceDaEseguire);
		assertEquals(codice, ex.getMessage());
	}

	private List<OrdersDTO> ordiniUtente() throws Exception {
		return ordersS.myOrders(data.userId());
	}

	private OrdersDTO ultimoOrdine() throws Exception {
		return ordiniUtente().stream().max(Comparator.comparing(OrdersDTO::getId)).orElseThrow();
	}

	private OrdersDTO ordine(Integer id) throws Exception {
		return ordiniUtente().stream().filter(o -> o.getId().equals(id)).findFirst().orElseThrow();
	}

	private int stockM() {
		return data.stock(data.variantId(OrdersTestData.PRODOTTO, Size.M));
	}

	private void assertTotale(String atteso, BigDecimal reale) {
		assertEquals(0, new BigDecimal(atteso).compareTo(reale), "totale atteso " + atteso + " ma era " + reale);
	}

	// ---------- setup ----------

	@Test
	@Order(1)
	public void setup() throws Exception {
		log.debug("setup");
		data.prepare();
	}

	@Test
	@Order(2)
	public void listVuota() throws Exception {
		log.debug("listVuota");
		assertEquals(0, ordiniUtente().size());
	}

	// ---------- create ----------

	@Test
	@Order(3)
	public void createOrdine() throws Exception {
		log.debug("createOrdine");
		int stockPrima = stockM();

		ordersS.create(data.userId(), ordineM(2));

		assertEquals(1, ordiniUtente().size());
		OrdersDTO o = ultimoOrdine();
		idOrdine = o.getId();
		assertNotNull(o.getOrderDate());
		assertEquals(OrderStatus.PENDING_PAYMENT, o.getStatus());
		assertEquals(INDIRIZZO, o.getShippingAddress());
		assertTotale("100.00", o.getTotal());
		assertEquals(1, o.getItems().size());
		assertEquals(2, o.getItems().get(0).getQuantity());
		assertEquals(0, OrdersTestData.PREZZO.compareTo(o.getItems().get(0).getPurchasePrice()));
		assertEquals(idOrdine, o.getItems().get(0).getOrderId());
		assertEquals(stockPrima - 2, stockM(), "lo stock deve scalare");
	}

	@Test
	@Order(4)
	public void createTotaleConPiuRighe() throws Exception {
		log.debug("createTotaleConPiuRighe");
		int stockPrima = stockM();

		// stessa variante su due righe: ogni riga controlla lo stock e lo scala
		ordersS.create(data.userId(), ordine(INDIRIZZO,
				riga(OrdersTestData.PRODOTTO, Size.M, 1),
				riga(OrdersTestData.PRODOTTO, Size.M, 2)));

		OrdersDTO o = ultimoOrdine();
		assertEquals(2, o.getItems().size());
		assertTotale("150.00", o.getTotal());
		assertEquals(stockPrima - 3, stockM());

		// annullo per rimettere lo stock a posto
		ordersS.changeStatus(o.getId(), OrderStatus.CANCELLED);
		assertEquals(stockPrima, stockM());
	}

	@Test
	@Order(5)
	public void createErroriERollback() throws Exception {
		log.debug("createErroriERollback");
		int ordiniPrima = ordiniUtente().size();
		int stockPrima = stockM();

		errore("ordit-quantity-invalid", () -> ordersS.create(data.userId(), ordineM(0)));
		errore("var-ntact", () -> ordersS.create(data.userId(), ordine(INDIRIZZO, riga(OrdersTestData.PRODOTTO, Size.S, 1))));
		errore("prod-ntact", () -> ordersS.create(data.userId(), ordine(INDIRIZZO, riga(OrdersTestData.PRODOTTO_SPENTO, Size.M, 1))));
		errore("stock-insuff", () -> ordersS.create(data.userId(), ordine(INDIRIZZO, riga(OrdersTestData.PRODOTTO, Size.L, 3))));

		OrderItemsReq inesistente = riga(OrdersTestData.PRODOTTO, Size.M, 1);
		inesistente.setVariantId(9999);
		errore("var-ntfnd", () -> ordersS.create(data.userId(), ordine(INDIRIZZO, inesistente)));

		assertEquals(ordiniPrima, ordiniUtente().size(), "un ordine fallito non deve restare salvato");
		assertEquals(stockPrima, stockM());
	}

	@Test
	@Order(6)
	public void createRigaValidaPoiRigaInvalida_nonCambiaNiente() throws Exception {
		log.debug("createRigaValidaPoiRigaInvalida_nonCambiaNiente");
		int ordiniPrima = ordiniUtente().size();
		int stockPrima = stockM();

		// la prima riga e' valida (scala lo stock), la seconda fallisce: deve tornare tutto com'era
		errore("stock-insuff", () -> ordersS.create(data.userId(), ordine(INDIRIZZO,
				riga(OrdersTestData.PRODOTTO, Size.M, 1),
				riga(OrdersTestData.PRODOTTO, Size.L, 3))));

		assertEquals(ordiniPrima, ordiniUtente().size());
		assertEquals(stockPrima, stockM());
	}

	// ---------- update ----------

	@Test
	@Order(7)
	public void updateIndirizzo() throws Exception {
		log.debug("updateIndirizzo");
		ordersS.update(data.userId(), OrdersReq.builder().id(idOrdine).shippingAddress("Nuova 2").build());
		assertEquals("Nuova 2", ordine(idOrdine).getShippingAddress());

		// null = indirizzo invariato
		ordersS.update(data.userId(), OrdersReq.builder().id(idOrdine).build());
		assertEquals("Nuova 2", ordine(idOrdine).getShippingAddress());
	}

	@Test
	@Order(8)
	public void updateErrori() {
		log.debug("updateErrori");
		errore("ord-ntfnd", () -> ordersS.update(data.userId(), OrdersReq.builder().id(9999).shippingAddress("x").build()));
		errore("ord-no-add", () -> ordersS.update(data.userId(), OrdersReq.builder().id(idOrdine).shippingAddress("   ").build()));
	}

	// ---------- changeStatus: transizioni ----------

	@Test
	@Order(9)
	public void transizioniVietateDaPendingPayment() throws Exception {
		log.debug("transizioniVietateDaPendingPayment");
		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, OrderStatus.SHIPPED));
		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, OrderStatus.DELIVERED));
		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, OrderStatus.PENDING_PAYMENT));
		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, null));

		assertEquals(OrderStatus.PENDING_PAYMENT, ordine(idOrdine).getStatus());
	}

	@Test
	@Order(10)
	public void changeStatusOrdineInesistente() {
		log.debug("changeStatusOrdineInesistente");
		errore("ord-ntfnd", () -> ordersS.changeStatus(9999, OrderStatus.PAID));
	}

	@Test
	@Order(11)
	public void pagato() throws Exception {
		log.debug("pagato");
		ordersS.changeStatus(idOrdine, OrderStatus.PAID);
		assertEquals(OrderStatus.PAID, ordine(idOrdine).getStatus());

		// da PAID l'indirizzo e' ancora modificabile
		ordersS.update(data.userId(), OrdersReq.builder().id(idOrdine).shippingAddress("Da pagato 3").build());
		assertEquals("Da pagato 3", ordine(idOrdine).getShippingAddress());

		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, OrderStatus.PENDING_PAYMENT));
		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, OrderStatus.DELIVERED));
	}

	@Test
	@Order(12)
	public void spedito() throws Exception {
		log.debug("spedito");
		int stockPrima = stockM();

		ordersS.changeStatus(idOrdine, OrderStatus.SHIPPED);
		assertEquals(OrderStatus.SHIPPED, ordine(idOrdine).getStatus());
		assertEquals(stockPrima, stockM(), "solo l'annullamento ripristina lo stock");

		// dopo la spedizione l'indirizzo non si cambia piu'
		errore("ord-not-editable", () -> ordersS.update(data.userId(), OrdersReq.builder().id(idOrdine).shippingAddress("Tardi 4").build()));
		assertEquals("Da pagato 3", ordine(idOrdine).getShippingAddress());

		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, OrderStatus.PAID));
		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, OrderStatus.CANCELLED));
	}

	@Test
	@Order(13)
	public void consegnatoEStatoFinale() throws Exception {
		log.debug("consegnatoEStatoFinale");
		ordersS.changeStatus(idOrdine, OrderStatus.DELIVERED);
		assertEquals(OrderStatus.DELIVERED, ordine(idOrdine).getStatus());

		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, OrderStatus.CANCELLED));
		errore("ord-status-invalid", () -> ordersS.changeStatus(idOrdine, OrderStatus.PAID));
		errore("ord-not-editable", () -> ordersS.update(data.userId(), OrdersReq.builder().id(idOrdine).shippingAddress("x").build()));
	}

	@Test
	@Order(14)
	public void annullamentoRipristinaStock_eStatoFinale() throws Exception {
		log.debug("annullamentoRipristinaStock_eStatoFinale");
		int stockPrima = stockM();

		ordersS.create(data.userId(), ordineM(3));
		OrdersDTO o = ultimoOrdine();
		assertEquals(stockPrima - 3, stockM());

		ordersS.changeStatus(o.getId(), OrderStatus.CANCELLED);

		assertEquals(OrderStatus.CANCELLED, ordine(o.getId()).getStatus());
		assertEquals(stockPrima, stockM(), "i pezzi devono tornare disponibili");

		errore("ord-status-invalid", () -> ordersS.changeStatus(o.getId(), OrderStatus.PENDING_PAYMENT));
		errore("ord-status-invalid", () -> ordersS.changeStatus(o.getId(), OrderStatus.PAID));
		errore("ord-not-editable", () -> ordersS.update(data.userId(), OrdersReq.builder().id(o.getId()).shippingAddress("x").build()));
	}

	@Test
	@Order(15)
	public void annullamentoDaPagato_ripristinaStock() throws Exception {
		log.debug("annullamentoDaPagato_ripristinaStock");
		int stockPrima = stockM();

		ordersS.create(data.userId(), ordineM(1));
		OrdersDTO o = ultimoOrdine();
		ordersS.changeStatus(o.getId(), OrderStatus.PAID);
		ordersS.changeStatus(o.getId(), OrderStatus.CANCELLED);

		assertEquals(stockPrima, stockM());
	}

	// ---------- createFromCart ----------

	@Test
	@Order(16)
	public void createFromCartErrori() {
		log.debug("createFromCartErrori");
		errore("ord-no-add", () -> ordersS.createFromCart(data.userId(), OrdersReq.builder().build()));
		errore("ord-no-add", () -> ordersS.createFromCart(data.userId(), OrdersReq.builder().shippingAddress("  ").build()));
		errore("cart-empty", () -> ordersS.createFromCart(data.userId(), OrdersReq.builder().shippingAddress(INDIRIZZO).build()));
	}

	@Test
	@Order(17)
	public void createFromCartStockInsufficiente_nonCambiaNiente() throws Exception {
		log.debug("createFromCartStockInsufficiente_nonCambiaNiente");
		Integer variantId = data.variantId(OrdersTestData.PRODOTTO, Size.M);
		cartsS.addItem(data.userId(), CartItemReq.builder().variantId(variantId).quantity(2).build());

		int ordiniPrima = ordiniUtente().size();
		int stockOriginale = stockM();
		data.setStock(variantId, 1); // nel frattempo lo stock e' sceso sotto la quantita' nel carrello

		try {
			errore("stock-insuff", () -> ordersS.createFromCart(data.userId(), 
					OrdersReq.builder().shippingAddress(INDIRIZZO).build()));

			assertEquals(ordiniPrima, ordiniUtente().size(), "nessun ordine deve restare");
			assertEquals(1, cartsS.getCart(data.userId()).getItems().size(), "il carrello non va svuotato");
			assertEquals(1, stockM());
		} finally {
			data.setStock(variantId, stockOriginale);
		}
	}

	@Test
	@Order(18)
	public void createFromCart() throws Exception {
		log.debug("createFromCart");
		int ordiniPrima = ordiniUtente().size();
		int stockPrima = stockM();

		// il carrello (M x2) e' quello lasciato dal test precedente; gli items nel body vanno ignorati
		ordersS.createFromCart(data.userId(), ordine(INDIRIZZO, riga(OrdersTestData.PRODOTTO, Size.L, 99)));

		assertEquals(ordiniPrima + 1, ordiniUtente().size());
		OrdersDTO o = ultimoOrdine();
		assertEquals(OrderStatus.PENDING_PAYMENT, o.getStatus());
		assertTotale("100.00", o.getTotal());
		assertEquals(1, o.getItems().size());
		assertEquals(2, o.getItems().get(0).getQuantity());
		assertEquals(data.variantId(OrdersTestData.PRODOTTO, Size.M), o.getItems().get(0).getVariant().getId());
		assertEquals(stockPrima - 2, stockM());
		assertEquals(0, cartsS.getCart(data.userId()).getItems().size(), "il carrello va svuotato");
	}

	// ---------- list ----------

	@Test
	@Order(19)
	public void listByStatus() throws Exception {
		log.debug("listByStatus");
		assertTrue(ordersS.listByStatus(OrderStatus.DELIVERED).stream().anyMatch(o -> o.getId().equals(idOrdine)));
		assertTrue(ordersS.listByStatus(OrderStatus.CANCELLED).stream().allMatch(o -> o.getStatus() == OrderStatus.CANCELLED));
		assertTrue(ordersS.listByStatus(OrderStatus.PENDING_PAYMENT).stream()
				.allMatch(o -> o.getStatus() == OrderStatus.PENDING_PAYMENT));
	}

	@Test
	@Order(20)
	public void listEMyOrders() throws Exception {
		log.debug("listEMyOrders");
		assertTrue(ordersS.list().size() >= ordiniUtente().size());
		assertTrue(ordiniUtente().stream().allMatch(o -> o.getUser() != null));
	}

	// ---------- un USER non tocca gli ordini degli altri ----------

	private static final String INTRUSO = "ord_intruso";

	@Test
	@Order(21)
	public void preparaIntruso() throws Exception {
		log.debug("preparaIntruso");
		usersS.create(UsersReq.builder()
				.username(INTRUSO).firstName("Intruso").lastName("Test")
				.email("ord_intruso@test.it").password("password123")
				.build());
	}

	@Test
	@Order(22)
	@WithMockUser(username = INTRUSO)
	public void intrusoNonToccaOrdiniAltrui() throws Exception {
		log.debug("intrusoNonToccaOrdiniAltrui");
		Integer intrusoId = usersR.findByUsername(INTRUSO).orElseThrow().getId();
		errore("ord-forbidden", () -> ordersS.update(intrusoId, OrdersReq.builder().id(idOrdine).shippingAddress("Via Falsa 1").build()));
		// "i miei ordini" dell'intruso non contengono quelli del cliente
		assertTrue(ordersS.myOrders(intrusoId).isEmpty());
		errore("ord-forbidden", () -> orderItemsS.listByOrder(intrusoId, idOrdine));
		// non può né pagare né annullare un ordine altrui
		errore("ord-forbidden", () -> ordersS.pay(intrusoId, idOrdine));
		errore("ord-forbidden", () -> ordersS.cancel(intrusoId, idOrdine));
	}

	// ---------- il cliente paga e annulla i propri ordini ----------

	@Test
	@Order(23)
	@WithMockUser(username = CartsTestData.CLIENTE)
	public void clientePagaEAnnulla() throws Exception {
		log.debug("clientePagaEAnnulla");
		int stockIniziale = stockM();

		ordersS.create(data.userId(), ordineM(2));
		Integer id = ultimoOrdine().getId();
		assertEquals(stockIniziale - 2, stockM());

		ordersS.pay(data.userId(), id);
		assertEquals(OrderStatus.PAID, ordine(id).getStatus());
		errore("ord-status-invalid", () -> ordersS.pay(data.userId(), id));

		ordersS.cancel(data.userId(), id);
		assertEquals(OrderStatus.CANCELLED, ordine(id).getStatus());
		assertEquals(stockIniziale, stockM());
		errore("ord-status-invalid", () -> ordersS.cancel(data.userId(), id));
		errore("ord-status-invalid", () -> ordersS.pay(data.userId(), id));
	}

	@Test
	@Order(24)
	@WithMockUser(username = CartsTestData.CLIENTE)
	public void clienteAnnullaPrimaDiPagare() throws Exception {
		log.debug("clienteAnnullaPrimaDiPagare");
		int stockIniziale = stockM();

		ordersS.create(data.userId(), ordineM(1));
		Integer id = ultimoOrdine().getId();
		ordersS.cancel(data.userId(), id);
		assertEquals(OrderStatus.CANCELLED, ordine(id).getStatus());
		assertEquals(stockIniziale, stockM());
	}

	@Test
	@Order(25)
	@WithMockUser(username = CartsTestData.CLIENTE)
	public void clienteNonCambiaOrdiniConsegnati() throws Exception {
		log.debug("clienteNonCambiaOrdiniConsegnati");
		// idOrdine è DELIVERED: non si paga e non si annulla più
		errore("ord-status-invalid", () -> ordersS.pay(data.userId(), idOrdine));
		errore("ord-status-invalid", () -> ordersS.cancel(data.userId(), idOrdine));
		errore("ord-ntfnd", () -> ordersS.cancel(data.userId(), 999999));
	}

	// ---------- cleanup ----------

	@Test
	@Order(99)
	public void cleanup() throws Exception {
		log.debug("cleanup");
		data.pulisci();
		assertEquals(0, ordiniUtente().size());
	}
}
