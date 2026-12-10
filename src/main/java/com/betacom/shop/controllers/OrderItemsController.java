package com.betacom.shop.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.betacom.shop.services.interfaces.IOrderItemsServices;

import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/orderItems")
public class OrderItemsController {
	
	
	private final IOrderItemsServices orderItemsS;
	
	@GetMapping("/list")
	public ResponseEntity<Object> list() throws Exception{
		return ResponseEntity.ok(orderItemsS.list());
	}
	
	@GetMapping("/listByOrder")
	public ResponseEntity<Object> listByOrder(@RequestParam Integer orderId)
			throws Exception{

		return ResponseEntity.ok(orderItemsS.listByOrder(orderId));
	}
	
	@GetMapping("/listByVariant")
	public ResponseEntity<Object> listByVariant(@RequestParam Integer variantId)
			throws Exception{

		return ResponseEntity.ok(orderItemsS.listByVariant(variantId));
	}

}
