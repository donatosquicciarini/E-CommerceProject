package com.betacom.shop.mapper;

import java.util.List;

import org.springframework.stereotype.Component;


import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.models.Orders;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class OrdersMap {
	private final OrderItemsMap orderItemsMap;
	
	public OrdersDTO buildOrdersDTO(Orders o) {
		return OrdersDTO.builder()
				.id(o.getId())
				.user(UsersMap.buildUsersDTO(o.getUser()))
				.orderDate(o.getOrderDate())
				.status(o.getStatus())
				.total(o.getTotal())
				.shippingAddress(o.getShippingAddress())
				.items(orderItemsMap.buildOrderItemsDTO(o.getItems()))
				.build();
	}
	
	public List<OrdersDTO>  buildOrdersDTO(List<Orders> lO) {
		return lO.stream()
				.map(o -> buildOrdersDTO(o))
				.toList();		
	}

}
