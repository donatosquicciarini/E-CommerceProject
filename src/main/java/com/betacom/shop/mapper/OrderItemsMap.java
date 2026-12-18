package com.betacom.shop.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.betacom.shop.dto.output.OrderItemsDTO;
import com.betacom.shop.models.OrderItems;
import com.betacom.shop.services.interfaces.IUploadServices;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class OrderItemsMap {
	private final IUploadServices uploadS;
	
	public OrderItemsDTO buildOrderItemsDTO(OrderItems oI) {
		return OrderItemsDTO.builder()
				.id(oI.getId())
				.orderId(oI.getOrder().getId())
				.purchasePrice(oI.getPurchasePrice())
				.quantity(oI.getQuantity())
				.variant(ProductsVariantMap.buildProductsVariantDTO(oI.getVariant()))
				.productName(oI.getVariant().getProduct().getName())
				.imageUrl(oI.getVariant().getProduct().getImageUrl() == null ? null : uploadS.buildUrl(oI.getVariant().getProduct().getImageUrl()))
				.build();
	}
	
	public List<OrderItemsDTO>  buildOrderItemsDTO(List<OrderItems> lI) {
		return lI.stream()
				.map(oI -> buildOrderItemsDTO(oI))
				.toList();		
	}

}