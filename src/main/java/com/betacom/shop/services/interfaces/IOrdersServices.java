package com.betacom.shop.services.interfaces;

import java.time.LocalDateTime;
import java.util.List;


import com.betacom.shop.dto.input.OrdersReq;
import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.enums.OrderStatus;

public interface IOrdersServices {
	void create(OrdersReq req) throws Exception;
	void createFromCart(OrdersReq req) throws Exception;
	void update(OrdersReq req) throws Exception;
	void changeStatus(Integer id, OrderStatus status) throws Exception;
	List<OrdersDTO> list() throws Exception;
	
	List<OrdersDTO> listByStatus(OrderStatus status) throws Exception;
	List<OrdersDTO> listByUser(Integer userId) throws Exception;

}
