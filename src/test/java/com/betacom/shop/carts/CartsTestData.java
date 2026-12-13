package com.betacom.shop.carts;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.enums.Size;
import com.betacom.shop.models.Categories;
import com.betacom.shop.models.Products;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.repositories.ICategoriesRepository;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.services.interfaces.IUsersServices;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CartsTestData {

	public static final String CLIENTE = "cart_cliente";
	public static final String PRODOTTO = "Cart Guantone Attivo";
	public static final String PRODOTTO_SPENTO = "Cart Guantone Spento";

	private final IUsersServices usersS;
	private final IUsersRepository usersR;
	private final ICategoriesRepository categoriesR;
	private final IProductsRepository productsR;
	private final IProductsVariantRepository variantR;

	@Transactional
	public void prepare() throws Exception {
		if (usersR.existsByUsername(CLIENTE))
			return;

		usersS.create(UsersReq.builder()
				.username(CLIENTE)
				.firstName("Nome")
				.lastName("Cognome")
				.email(CLIENTE + "@test.it")
				.password("password123")
				.role(Roles.USER)
				.build());

		Categories cat = new Categories();
		cat.setName("Categoria test carrello");
		categoriesR.save(cat);

		Products attivo = product(PRODOTTO, cat, true);
		variant(attivo, Size.M, 20, true);
		variant(attivo, Size.L, 2, true);
		variant(attivo, Size.S, 20, false);

		Products spento = product(PRODOTTO_SPENTO, cat, false);
		variant(spento, Size.M, 20, true);
	}

	public Integer userId() {
		return usersR.findByUsername(CLIENTE).orElseThrow().getId();
	}

	public Integer variantId(String prodotto, Size size) {
		Integer productId = productsR.findByNameContainingIgnoreCase(prodotto).get(0).getId();
		return variantR.findByProductIdAndSizeAndColor(productId, size, Color.NERO).orElseThrow().getId();
	}

	private Products product(String name, Categories cat, boolean active) {
		Products p = new Products();
		p.setName(name);
		p.setCategory(cat);
		p.setBrand(Brand.LEONE);
		p.setPrice(new BigDecimal("50.00"));
		p.setActive(active);
		return productsR.save(p);
	}

	private void variant(Products p, Size size, int stock, boolean active) {
		ProductsVariant v = new ProductsVariant();
		v.setProduct(p);
		v.setSize(size);
		v.setColor(Color.NERO);
		v.setStockQuantity(stock);
		v.setActive(active);
		variantR.save(v);
	}
}
