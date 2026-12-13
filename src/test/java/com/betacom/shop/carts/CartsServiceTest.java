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

import com.betacom.shop.dto.input.CartItemReq;
import com.betacom.shop.dto.output.CartsDTO;
import com.betacom.shop.enums.Size;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.services.interfaces.ICartsServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CartsServiceTest {

	@Autowired
	private ICartsServices cartsS;

	@Autowired
	private CartsTestData data;

	private CartItemReq add(String prodotto, Size size, Integer quantity) {
		return CartItemReq.builder()
				.userId(data.userId())
				.variantId(data.variantId(prodotto, size))
				.quantity(quantity)
				.build();
	}

	private void errore(String codice, CartItemReq req) {
		ShopException ex = assertThrows(ShopException.class, () -> cartsS.addItem(req));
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
		CartsDTO cart = cartsS.getCart(data.userId());
		assertEquals(0, cart.getItems().size());
		assertEquals(0, cart.getTotal().compareTo(BigDecimal.ZERO));
	}

	@Test
	@Order(3)
	public void addItem() throws Exception {
		log.debug("addItem");
		cartsS.addItem(add(CartsTestData.PRODOTTO, Size.M, 2));

		CartsDTO cart = cartsS.getCart(data.userId());
		assertEquals(1, cart.getItems().size());
		assertEquals(2, cart.getItems().get(0).getQuantity());
		assertEquals(0, cart.getTotal().compareTo(new BigDecimal("100.00")));
	}

	@Test
	@Order(4)
	public void addItemStessaVariante() throws Exception {
		log.debug("addItemStessaVariante");
		cartsS.addItem(add(CartsTestData.PRODOTTO, Size.M, 3));

		CartsDTO cart = cartsS.getCart(data.userId());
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
		Integer rigaId = cartsS.getCart(data.userId()).getItems().get(0).getId();

		cartsS.updateItem(CartItemReq.builder().id(rigaId).quantity(1).build());

		assertEquals(1, cartsS.getCart(data.userId()).getItems().get(0).getQuantity());
	}

	@Test
	@Order(7)
	public void deleteItem() throws Exception {
		log.debug("deleteItem");
		Integer rigaId = cartsS.getCart(data.userId()).getItems().get(0).getId();

		cartsS.deleteItem(rigaId);

		assertEquals(0, cartsS.getCart(data.userId()).getItems().size());
	}

	@Test
	@Order(8)
	public void deleteItemInesistente() {
		log.debug("deleteItemInesistente");
		ShopException ex = assertThrows(ShopException.class, () -> cartsS.deleteItem(9999));
		assertEquals("cart-item-ntfnd", ex.getMessage());
	}
}
