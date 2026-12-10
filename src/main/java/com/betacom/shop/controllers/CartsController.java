package com.betacom.shop.controllers;

import org.springframework.http.ResponseEntity;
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

import io.swagger.v3.oas.annotations.parameters.RequestBody;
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
			@Validated(ValidationGroup.Create.class)
			@RequestBody CartItemReq req) throws Exception  {
		
		cS.addItem(req);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Creazione riuscita").build());
	}
	
	@PatchMapping ("/updateItem")
	public ResponseEntity<ResponseDTO> updateItem (
			@Validated(ValidationGroup.Update.class)
			@RequestBody CartItemReq req) throws Exception {
	
		cS.updateItem(req);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Aggiornamento riuscito").build());
	
	}
	
	@DeleteMapping ("/deleteItem/{id}")
	public ResponseEntity<ResponseDTO> deleteItem (
			@PathVariable Integer id) throws Exception {
		
		cS.deleteItem(id);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Eliminazione Riuscita").build());
	}
	
	@GetMapping("/getCart/{userId}")
	public ResponseEntity<CartsDTO> getCart (
			@PathVariable Integer userId) throws Exception {
		
		return ResponseEntity.ok(cS.getCart(userId));
	}
	
	

}
