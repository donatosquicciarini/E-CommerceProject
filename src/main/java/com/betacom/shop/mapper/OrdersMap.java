package com.betacom.shop.mapper;

import java.util.List;


import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.models.Orders;

public class OrdersMap {
	
	public static OrdersDTO buildOrdersDTO(Orders o) {
		return OrdersDTO.builder()
				.id(o.getId())
				.user(UsersMap.buildUsersDTO(o.getUser()))
				.orderDate(o.getOrderDate())
				.status(o.getStatus())
				.total(o.getTotal())
				.shippingAddress(o.getShippingAddress())
				.items(OrderItemsMap.buildOrderItemsDTO(o.getItems()))
				.build();
	}
	
	public static List<OrdersDTO>  buildOrdersDTO(List<Orders> lO) {
		return lO.stream()
				.map(o -> buildOrdersDTO(o))
				.toList();		
	}

}
