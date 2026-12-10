package com.betacom.shop.services.interfaces;

import java.math.BigDecimal;
import java.util.List;

import com.betacom.shop.dto.input.OrderItemsReq;
import com.betacom.shop.dto.output.OrderItemsDTO;


public interface IOrderItemsServices {
	BigDecimal create(OrderItemsReq req) throws Exception;
	void update(OrderItemsReq req) throws Exception;
	List<OrderItemsDTO> list() throws Exception;
	
	List<OrderItemsDTO>  listByOrder(Integer orderId) throws Exception;
	List<OrderItemsDTO>  listByVariant(Integer variantId) throws Exception;

}
