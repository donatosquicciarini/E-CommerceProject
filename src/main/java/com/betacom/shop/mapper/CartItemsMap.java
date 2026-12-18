package com.betacom.shop.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.betacom.shop.dto.output.CartItemsDTO;
import com.betacom.shop.models.CartItems;
import com.betacom.shop.services.interfaces.IUploadServices;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class CartItemsMap {
	private final IUploadServices uploadS;

	public CartItemsDTO buildCartItemsDTO(CartItems c) {
		return CartItemsDTO.builder()
				.id(c.getId())
				.quantity(c.getQuantity())
				.variantId(c.getVariant().getId())
				.size(c.getVariant().getSize())
				.color(c.getVariant().getColor())
				.name(c.getVariant().getProduct().getName())
				.imageUrl(c.getVariant().getProduct().getImageUrl() == null ? null : uploadS.buildUrl(c.getVariant().getProduct().getImageUrl()))
				.price(c.getVariant().getProduct().getPrice())
				// prezzo variante × quantità
				.subtotal(c.getVariant().getProduct().getPrice().multiply(BigDecimal.valueOf(c.getQuantity())))
				// stessi controlli del checkout (OrderItemsImpl.create)
				.available(Boolean.TRUE.equals(c.getVariant().getActive())
						&& Boolean.TRUE.equals(c.getVariant().getProduct().getActive())
						&& c.getQuantity() <= c.getVariant().getStockQuantity())
				.build();
	}

	public List<CartItemsDTO> buildCartItemsDTO(List<CartItems> lI) {
		return lI.stream()
				.map(i -> buildCartItemsDTO(i))
				.toList();
	}

}
