package com.betacom.shop.carts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import com.betacom.shop.dto.input.CartItemReq;
import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.output.CartsDTO;
import com.betacom.shop.enums.Size;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.services.interfaces.ICartsServices;
import com.betacom.shop.services.interfaces.IUsersServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@WithMockUser(username = CartsTestData.CLIENTE, roles = "ADMIN")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CartsServiceTest {

	@Autowired
	private ICartsServices cartsS;

	@Autowired
	private CartsTestData data;

	@Autowired
	private IUsersServices usersS;


	@Autowired
	private IUsersRepository usersR;

	private Integer clienteId() {
		return data.userId();
	}

	private CartItemReq add(String prodotto, Size size, Integer quantity) {
		return CartItemReq.builder()
				.variantId(data.variantId(prodotto, size))
				.quantity(quantity)
				.build();
	}

	private void errore(String codice, CartItemReq req) {
		ShopException ex = assertThrows(ShopException.class, () -> cartsS.addItem(clienteId(), req));
		assertEquals(codice, ex.getMessage());
	}

	@Test
	@Order(1)
	public void setup() throws Exception {
		log.debug("setup");
		data.prepare();
	}

	@Test
	@Order(2)
	public void getCartVuoto() throws Exception {
		log.debug("getCartVuoto");
		CartsDTO cart = cartsS.getCart(clienteId());
		assertEquals(0, cart.getItems().size());
		assertEquals(0, cart.getTotal().compareTo(BigDecimal.ZERO));
	}

	@Test
	@Order(3)
	public void addItem() throws Exception {
		log.debug("addItem");
		cartsS.addItem(clienteId(), add(CartsTestData.PRODOTTO, Size.M, 2));

		CartsDTO cart = cartsS.getCart(clienteId());
		assertEquals(1, cart.getItems().size());
		assertEquals(2, cart.getItems().get(0).getQuantity());
		assertEquals(0, cart.getTotal().compareTo(new BigDecimal("100.00")));
	}

	@Test
	@Order(4)
	public void addItemStessaVariante() throws Exception {
		log.debug("addItemStessaVariante");
		cartsS.addItem(clienteId(), add(CartsTestData.PRODOTTO, Size.M, 3));

		CartsDTO cart = cartsS.getCart(clienteId());
		assertEquals(1, cart.getItems().size());
		assertEquals(5, cart.getItems().get(0).getQuantity());
	}

	@Test
	@Order(5)
	public void addItemErrori() {
		log.debug("addItemErrori");
		errore("cart-quantity-invalid", add(CartsTestData.PRODOTTO, Size.M, 6));
		errore("stock-insuff", add(CartsTestData.PRODOTTO, Size.L, 3));
		errore("var-ntact", add(CartsTestData.PRODOTTO, Size.S, 1));
		errore("prod-ntact", add(CartsTestData.PRODOTTO_SPENTO, Size.M, 1));

		CartItemReq req = add(CartsTestData.PRODOTTO, Size.M, 1);
		req.setVariantId(9999);
		errore("var-ntfnd", req);
	}

	@Test
	@Order(6)
	public void updateItem() throws Exception {
		log.debug("updateItem");
		Integer rigaId = cartsS.getCart(clienteId()).getItems().get(0).getId();

		cartsS.updateItem(clienteId(), CartItemReq.builder().id(rigaId).quantity(1).build());

		assertEquals(1, cartsS.getCart(clienteId()).getItems().get(0).getQuantity());
	}

	@Test
	@Order(7)
	public void deleteItem() throws Exception {
		log.debug("deleteItem");
		Integer rigaId = cartsS.getCart(clienteId()).getItems().get(0).getId();

		cartsS.deleteItem(clienteId(), rigaId);

		assertEquals(0, cartsS.getCart(clienteId()).getItems().size());
	}

	@Test
	@Order(8)
	public void deleteItemInesistente() {
		log.debug("deleteItemInesistente");
		ShopException ex = assertThrows(ShopException.class, () -> cartsS.deleteItem(clienteId(), 9999));
		assertEquals("cart-item-ntfnd", ex.getMessage());
	}

	// ---------- un USER non tocca il carrello degli altri ----------

	private static final String INTRUSO = "cart_intruso";
	private static Integer rigaCliente;

	@Test
	@Order(9)
	public void preparaIntruso() throws Exception {
		log.debug("preparaIntruso");
		// come cliente: una riga nel proprio carrello; poi un secondo utente
		cartsS.addItem(clienteId(), add(CartsTestData.PRODOTTO, Size.M, 1));
		rigaCliente = cartsS.getCart(clienteId()).getItems().get(0).getId();
		usersS.create(UsersReq.builder()
				.username(INTRUSO).firstName("Intruso").lastName("Test")
				.email("cart_intruso@test.it").password("password123")
				.build());
	}

	@Test
	@Order(10)
	@WithMockUser(username = INTRUSO)
	public void intrusoNonToccaCarrelloAltrui() throws Exception {
		log.debug("intrusoNonToccaCarrelloAltrui");
		Integer intrusoId = usersR.findByUsername(INTRUSO).orElseThrow().getId();
		// il proprio carrello è vuoto: non vede quello del cliente
		assertEquals(0, cartsS.getCart(intrusoId).getItems().size());

		forbidden(() -> cartsS.updateItem(intrusoId, CartItemReq.builder().id(rigaCliente).quantity(2).build()));
		forbidden(() -> cartsS.deleteItem(intrusoId, rigaCliente));

		// l'articolo finisce nel carrello dell'intruso, non in quello del cliente
		cartsS.addItem(intrusoId, add(CartsTestData.PRODOTTO, Size.M, 1));
		assertEquals(1, cartsS.getCart(intrusoId).getItems().size());
	}

	@Test
	@Order(11)
	public void pulisciCarrelloCliente() throws Exception {
		log.debug("pulisciCarrelloCliente");
		// il carrello del cliente è condiviso con CartsControllerTest: lo lascio vuoto
		cartsS.deleteItem(clienteId(), rigaCliente);
		assertEquals(0, cartsS.getCart(clienteId()).getItems().size());
	}

	private void forbidden(org.junit.jupiter.api.function.Executable azione) {
		ShopException ex = assertThrows(ShopException.class, azione);
		assertEquals("cart-forbidden", ex.getMessage());
	}
}
