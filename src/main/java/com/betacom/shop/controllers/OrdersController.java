package com.betacom.shop.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
						@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
						@Validated(ValidationGroup.Create.class)
						@RequestBody OrdersReq req) throws Exception{
		ordersS.create(userId.intValue(), req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("Create Sucessfull")
				.build()
				);
	}
	
	// checkout: crea l'ordine dalle righe del carrello dell'utente e lo svuota
	// body: { "shippingAddress": "Via Roma 1" } — l'utente è quello del token, i controlli sono nel service
	@PostMapping("/createFromCart")
	public ResponseEntity<ResponseDTO> createFromCart(
						@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
						@RequestBody OrdersReq req) throws Exception{
		ordersS.createFromCart(userId.intValue(), req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("Create Sucessfull")
				.build()
				);
	}

	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(
						@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
						@Validated(ValidationGroup.Update.class)
						@RequestBody OrdersReq req) throws Exception{
			ordersS.update(userId.intValue(), req);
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

	// cliente: pagamento simulato del proprio ordine (PENDING_PAYMENT -> PAID)
	@PatchMapping("/pay/{id}")
	public ResponseEntity<ResponseDTO> pay(
						@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
						@PathVariable Integer id) throws Exception {
		ordersS.pay(userId.intValue(), id);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("Pagamento registrato")
				.build()
				);
	}

	// cliente: annullamento del proprio ordine (da PENDING_PAYMENT o PAID)
	@PatchMapping("/cancel/{id}")
	public ResponseEntity<ResponseDTO> cancel(
						@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
						@PathVariable Integer id) throws Exception {
		ordersS.cancel(userId.intValue(), id);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("Ordine annullato")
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
	
	// ordini dell'utente loggato
	@GetMapping("/myOrders")
	public ResponseEntity<Object> myOrders(
						@AuthenticationPrincipal(expression = "claims['userId']") Long userId)
			throws Exception{

		return ResponseEntity.ok(ordersS.myOrders(userId.intValue()));
	}
	
	// dettaglio di un ordine: i controlli sul proprietario sono nel service
	@GetMapping("/getById")
	public ResponseEntity<Object> getById(
						@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
						@RequestParam Integer id) throws Exception {

		return ResponseEntity.ok(ordersS.getById(userId.intValue(), id));
	}
}
