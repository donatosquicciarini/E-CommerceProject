package com.betacom.shop.orders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.betacom.shop.carts.CartsTestData;
import com.betacom.shop.enums.Size;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.repositories.IOrdersRepository;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.services.interfaces.ICartsServices;

/**
 * Dati di test per Orders / OrderItems.
 * Riusa gli stessi dati di CartsTestData (utente, prodotto attivo, prodotto spento, varianti M/L/S):
 *  - (PRODOTTO, M): attiva, prezzo 50.00, stock sufficiente per i test
 *  - (PRODOTTO, L): attiva, stock < 3
 *  - (PRODOTTO, S): variante non attiva
 *  - (PRODOTTO_SPENTO, M): prodotto non attivo
 *
 * NB: CartsTestData (classe, costanti e metodi usati qui) deve essere public.
 * pulisci() rimette a posto stock, ordini e carrello, cosi' i test successivi (es. Carts) non ne risentono.
 */
@Component
public class OrdersTestData {

	public static final String PRODOTTO = CartsTestData.PRODOTTO;
	public static final String PRODOTTO_SPENTO = CartsTestData.PRODOTTO_SPENTO;
	public static final BigDecimal PREZZO = new BigDecimal("50.00");

	@Autowired
	private CartsTestData carts;
	@Autowired
	private IOrdersRepository ordersR;
	@Autowired
	private IProductsVariantRepository variantsR;
	@Autowired
	private ICartsServices cartsS;

	private final Map<Integer, Integer> stockIniziale = new HashMap<>();

	public void prepare() throws Exception {
		carts.prepare();
		stockIniziale.clear();
		for (Size s : new Size[] { Size.M, Size.L }) {
			Integer id = variantId(PRODOTTO, s);
			stockIniziale.put(id, stock(id));
		}
	}

	public Integer userId() {
		return carts.userId();
	}

	public Integer variantId(String prodotto, Size size) {
		return carts.variantId(prodotto, size);
	}

	public int stock(Integer variantId) {
		return variantsR.findById(variantId).orElseThrow().getStockQuantity();
	}

	public void setStock(Integer variantId, int quantity) {
		ProductsVariant v = variantsR.findById(variantId).orElseThrow();
		v.setStockQuantity(quantity);
		variantsR.save(v);
	}

	/** Cancella gli ordini dell'utente, svuota il carrello e ripristina lo stock iniziale. */
	public void pulisci() throws Exception {
		ordersR.deleteAll(ordersR.findByUserId(userId()));

		for (var riga : cartsS.getCart(userId()).getItems()) {
			cartsS.deleteItem(userId(), riga.getId());
		}

		stockIniziale.forEach(this::setStock);
	}
}
