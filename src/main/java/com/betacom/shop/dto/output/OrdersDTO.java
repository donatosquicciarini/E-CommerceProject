package com.betacom.shop.dto.output;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


import com.betacom.shop.enums.OrderStatus;
import com.betacom.shop.models.OrderItems;
import com.betacom.shop.models.Orders;
import com.betacom.shop.models.Users;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrdersDTO {
	private Integer id;
	private UsersDTO user;
	private LocalDateTime orderDate;
	private OrderStatus status;
	private Long total;
	private String shippingAddress;
	private List<OrderItemsDTO> items;
}
