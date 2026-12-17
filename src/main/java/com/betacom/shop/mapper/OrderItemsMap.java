package com.betacom.shop.mapper;

import java.util.List;

import com.betacom.shop.dto.output.OrderItemsDTO;
import com.betacom.shop.models.OrderItems;

public class OrderItemsMap {
	
	public static OrderItemsDTO buildOrderItemsDTO(OrderItems oI) {
		return OrderItemsDTO.builder()
				.id(oI.getId())
				.orderId(oI.getOrder().getId())
				.purchasePrice(oI.getPurchasePrice())
				.quantity(oI.getQuantity())
				.variant(ProductsVariantMap.buildProductsVariantDTO(oI.getVariant()))
				.productName(oI.getVariant().getProduct().getName())
				.imageUrl(oI.getVariant().getProduct().getImageUrl())
				.build();
	}
	
	public static List<OrderItemsDTO>  buildOrderItemsDTO(List<OrderItems> lI) {
		return lI.stream()
				.map(oI -> buildOrderItemsDTO(oI))
				.toList();		
	}

}