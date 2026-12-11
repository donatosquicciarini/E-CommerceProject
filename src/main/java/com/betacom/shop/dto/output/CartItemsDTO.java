package com.betacom.shop.dto.output;

import java.math.BigDecimal;

import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemsDTO {

	private Integer id;
	private Integer variantId;
	private String name;
	private String imageUrl;
	private Size size;
	private Color color;
	private BigDecimal price;
	private Integer quantity;
	private BigDecimal subtotal;
	// false se variante o prodotto sono disattivati o lo stock non basta: la riga blocca il checkout
	private Boolean available;
}
