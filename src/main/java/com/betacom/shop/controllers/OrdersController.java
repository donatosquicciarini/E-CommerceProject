package com.betacom.shop.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import com.betacom.shop.dto.input.OrdersReq;
import com.betacom.shop.dto.input.ValidationGroup;
import com.betacom.shop.dto.output.ResponseDTO;
import com.betacom.shop.enums.OrderStatus;
import com.betacom.shop.services.interfaces.IOrdersServices;

import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/orders")
public class OrdersController {
	
	private final IOrdersServices ordersS;
	
	@PostMapping("/create")
	public ResponseEntity<ResponseDTO> create(
						@Validated(ValidationGroup.Create.class)
						@RequestBody OrdersReq req) throws Exception{
		ordersS.create(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("Create Sucessfull")
				.build()
				);
	}
	
	// checkout: crea l'ordine dalle righe del carrello dell'utente e lo svuota
	// body: { "userId": 1, "shippingAddress": "Via Roma 1" } — i controlli sono nel service
	@PostMapping("/createFromCart")
	public ResponseEntity<ResponseDTO> createFromCart(
						@RequestBody OrdersReq req) throws Exception{
		ordersS.createFromCart(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("Create Sucessfull")
				.build()
				);
	}

	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(
						@Validated(ValidationGroup.Update.class)
						@RequestBody OrdersReq req) throws Exception{
			ordersS.update(req);
			return ResponseEntity.ok(ResponseDTO.builder()
					.msg("Update Sucessfull")
					.build()
					);
	}
	
	@PatchMapping("/changeStatus")
	public ResponseEntity<ResponseDTO> changeStatus(
						@RequestParam Integer id,
						@RequestParam OrderStatus status) throws Exception{
		ordersS.changeStatus(id, status);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("Status updated")
				.build()
				);
	}

	@GetMapping("/list")
	public ResponseEntity<Object> list() throws Exception{
		return ResponseEntity.ok(ordersS.list());
	}
	
	@GetMapping("/listByStatus")
	public ResponseEntity<Object> listByStatus(@RequestParam OrderStatus status)
			throws Exception{

		return ResponseEntity.ok(ordersS.listByStatus(status));
	}
	
	@GetMapping("/listByUser")
	public ResponseEntity<Object> listByUser(@RequestParam Integer userId)
			throws Exception{

		return ResponseEntity.ok(ordersS.listByUser(userId));
	}
}
