package com.betacom.shop.mapper;

import java.util.List;

import com.betacom.shop.dto.output.OrderItemsDTO;
import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.models.OrderItems;
import com.betacom.shop.models.Orders;
import com.betacom.shop.models.ProductsVariant;

public class OrderItemsMap {
	
	public static OrderItemsDTO buildOrderItemsDTO(OrderItems oI) {
		return OrderItemsDTO.builder()
				.id(oI.getId())
				.orderId(oI.getOrder().getId())
				.purchasePrice(oI.getPurchasePrice())
				.quantity(oI.getQuantity())
				.variant(ProductsVariantMapper.buildProductsVariantDTO(oI.getVariant()))
				.build();
	}
	
	public static List<OrderItemsDTO>  buildOrderItemsDTO(List<OrderItems> lI) {
		return lI.stream()
				.map(oI -> buildOrderItemsDTO(oI))
				.toList();		
	}

}