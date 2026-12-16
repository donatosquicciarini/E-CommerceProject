package com.betacom.shop.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betacom.shop.dto.input.CartItemReq;
import com.betacom.shop.dto.input.ValidationGroup;
import com.betacom.shop.dto.output.CartsDTO;
import com.betacom.shop.dto.output.ResponseDTO;
import com.betacom.shop.services.interfaces.ICartsServices;

import org.springframework.web.bind.annotation.RequestBody;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/rest/cart")
public class CartsController {
	
	private final ICartsServices cS;
	
	@PostMapping ("/addItem")
	public ResponseEntity<ResponseDTO> create(
			@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
			@Validated(ValidationGroup.Create.class)
			@RequestBody CartItemReq req) throws Exception  {
		
		cS.addItem(userId.intValue(), req);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Creazione riuscita").build());
	}
	
	@PatchMapping ("/updateItem")
	public ResponseEntity<ResponseDTO> updateItem (
			@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
			@Validated(ValidationGroup.Update.class)
			@RequestBody CartItemReq req) throws Exception {
	
		cS.updateItem(userId.intValue(), req);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Aggiornamento riuscito").build());
	
	}
	
	@DeleteMapping ("/deleteItem/{id}")
	public ResponseEntity<ResponseDTO> deleteItem (
			@AuthenticationPrincipal(expression = "claims['userId']") Long userId,
			@PathVariable Integer id) throws Exception {
		
		cS.deleteItem(userId.intValue(), id);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Eliminazione Riuscita").build());
	}
	
	// carrello dell'utente loggato
	@GetMapping("/getCart")
	public ResponseEntity<CartsDTO> getCart (
			@AuthenticationPrincipal(expression = "claims['userId']") Long userId) throws Exception {
		
		return ResponseEntity.ok(cS.getCart(userId.intValue()));
	}
	
	

}
