package com.betacom.shop.reviews;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.OrderStatus;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.enums.Size;
import com.betacom.shop.models.Categories;
import com.betacom.shop.models.OrderItems;
import com.betacom.shop.models.Orders;
import com.betacom.shop.models.Products;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.ICategoriesRepository;
import com.betacom.shop.repositories.IOrdersRepository;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.services.interfaces.IUsersServices;

import lombok.RequiredArgsConstructor;

/**
 * Dati di partenza per i test delle recensioni.
 * prepare() crea i dati solo se non esistono ancora, quindi si può chiamare
 * da più classi di test (o lanciare una classe da sola in Eclipse).
 *
 * - "rev_compratore": ha un ordine DELIVERED del prodotto A e uno SHIPPED del prodotto B
 * - "rev_curioso":    non ha ordini
 */
@Component
@RequiredArgsConstructor
public class ReviewsTestData {

	public static final String COMPRATORE = "rev_compratore";
	public static final String CURIOSO = "rev_curioso";
	public static final String PRODOTTO_A = "Guantoni Test A";
	public static final String PRODOTTO_B = "Guantoni Test B";

	private final IUsersServices usersS;
	private final IUsersRepository usersR;
	private final ICategoriesRepository categoriesR;
	private final IProductsRepository productsR;
	private final IProductsVariantRepository variantR;
	private final IOrdersRepository ordersR;

	@Transactional
	public void prepare() throws Exception {
		if (usersR.existsByUsername(COMPRATORE))
			return;

		usersS.create(user(COMPRATORE));
		usersS.create(user(CURIOSO));
		Users compratore = usersR.findByUsername(COMPRATORE).orElseThrow();

		Categories cat = new Categories();
		cat.setName("Categoria test recensioni");
		categoriesR.save(cat);

		ProductsVariant varA = variant(product(PRODOTTO_A, cat), "SKU-REV-A");
		ProductsVariant varB = variant(product(PRODOTTO_B, cat), "SKU-REV-B");

		order(compratore, varA, OrderStatus.DELIVERED);
		order(compratore, varB, OrderStatus.SHIPPED);
	}

	public Integer userId(String username) {
		return usersR.findByUsername(username).orElseThrow().getId();
	}

	public Integer productId(String name) {
		return productsR.findByNameContainingIgnoreCase(name).get(0).getId();
	}

	private UsersReq user(String username) {
		return UsersReq.builder()
				.username(username)
				.firstName("Nome")
				.lastName("Cognome")
				.email(username + "@test.it")
				.password("password123")
				.role(Roles.USER)
				.build();
	}

	private Products product(String name, Categories cat) {
		Products p = new Products();
		p.setName(name);
		p.setCategory(cat);
		p.setBrand(Brand.LEONE);
		p.setPrice(new BigDecimal("50.00"));
		p.setActive(true);
		return productsR.save(p);
	}

	private ProductsVariant variant(Products p, String sku) {
		ProductsVariant v = new ProductsVariant();
		v.setProduct(p);
		v.setSize(Size.M);
		v.setColor(Color.NERO);
		v.setPrice(new BigDecimal("50.00"));
		v.setStock(10);
		v.setSku(sku);
		v.setActive(true);
		return variantR.save(v);
	}

	private void order(Users user, ProductsVariant variant, OrderStatus status) {
		Orders o = new Orders();
		o.setUser(user);
		o.setOrderDate(LocalDateTime.now());
		o.setStatus(status);
		o.setTotal(new BigDecimal("50.00"));
		o.setShippingAddress("Via Test 1");

		OrderItems item = new OrderItems();
		item.setOrder(o);
		item.setVariant(variant);
		item.setQuantity(1);
		item.setPurchasePrice(new BigDecimal("50.00"));
		o.getItems().add(item);

		ordersR.save(o);
	}
}
