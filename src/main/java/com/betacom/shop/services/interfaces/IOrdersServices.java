package com.betacom.shop.services.interfaces;

import java.util.List;

import com.betacom.shop.dto.input.OrdersReq;
import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.enums.OrderStatus;

public interface IOrdersServices {
	void create(Integer userId, OrdersReq req) throws Exception;
	void createFromCart(Integer userId, OrdersReq req) throws Exception;
	void update(Integer userId, OrdersReq req) throws Exception;
	void changeStatus(Integer id, OrderStatus status) throws Exception;
	void pay(Integer userId, Integer id) throws Exception;
	void cancel(Integer userId, Integer id) throws Exception;
	List<OrdersDTO> list() throws Exception;
	
	List<OrdersDTO> listByStatus(OrderStatus status) throws Exception;
	List<OrdersDTO> myOrders(Integer userId) throws Exception;
	OrdersDTO getById(Integer userId, Integer id) throws Exception;

}
