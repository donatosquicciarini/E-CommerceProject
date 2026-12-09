package com.betacom.shop.mapper;

import java.math.BigDecimal;
import java.util.List;

import com.betacom.shop.dto.output.CartItemsDTO;
import com.betacom.shop.models.CartItems;

public class CartItemsMap {

	public static CartItemsDTO buildCartItemsDTO(CartItems c) {
		return CartItemsDTO.builder().id(c.getId()) 
				.quantity(c.getQuantity()) 
				.variantId(c.getVariant().getId()) 
				.size(c.getVariant().getSize().name()) 
				.color(c.getVariant().getColor().name())
				.name(c.getVariant().getProducts().getName()) 
				.imageUrl(c.getVariant().getProducts().getImageUrl()) 
				.price(c.getVariant().getProducts().getPrice()) 
				.subtotal(c.getVariant().getProducts().getPrice().multiply(BigDecimal.valueOf(c.getQuantity()))) // prezzo																							// ×
																												// quantità
				.build();
	}
	
	public static List<CartItemsDTO> buildCartItemsDTOs (List<CartItems> lI) {
		return lI.stream()
				.map(i -> buildCartItemsDTO(i))
				.toList();
	}

}