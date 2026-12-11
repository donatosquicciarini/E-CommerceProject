package com.betacom.shop.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.betacom.shop.dto.output.ResponseDTO;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.services.interfaces.IMessaggiService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestControllerAdvice
public class ExceptionManager {

	private final IMessaggiService msgS;


	@ExceptionHandler(ShopException.class)
	public ResponseEntity<ResponseDTO> handlerShopException(ShopException e) {
		return ResponseEntity.badRequest().body(ResponseDTO.builder()
				.msg(msgS.get(e.getMessage()))
				.build());
	}


	@ExceptionHandler(Exception.class)
	public ResponseEntity<ResponseDTO> handlerException(Exception e) {
		log.error("Errore inatteso", e);
		return ResponseEntity.badRequest().body(ResponseDTO.builder()
				.msg(msgS.get("generic-error"))
				.build());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ResponseDTO> handlerValidationException(MethodArgumentNotValidException e) {
		String msg = e.getBindingResult()
				.getFieldErrors()
				.stream()
				.findFirst()
				.map(FieldError::getDefaultMessage)
				.orElse("Errore di validazione");
		return ResponseEntity.badRequest().body(ResponseDTO.builder()
				.msg(msgS.get(msg))
				.build());
	}
}
