package com.betacom.shop.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.betacom.shop.dto.output.CartItemsDTO;
import com.betacom.shop.dto.output.CartsDTO;
import com.betacom.shop.models.Carts;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class CartsMap {
	private final CartItemsMap cartItemsMap;
	
	public CartsDTO buildCartsDTO(Carts c) {

		List<CartItemsDTO> items = cartItemsMap.buildCartItemsDTO(c.getItems());

		BigDecimal total = items.stream()
				.map(i -> i.getSubtotal())
				.reduce(BigDecimal.ZERO, BigDecimal::add); 

		return CartsDTO.builder()
				.id(c.getId())
				.userId(c.getUser().getId())
				.updatedAt(c.getUpdatedAt())
				.items(items)
				.total(total)
				.build();
	}
}