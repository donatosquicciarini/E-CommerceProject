package com.betacom.shop.exceptions;

public class ShopException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ShopException() {
		super();
	}

	public ShopException(String message) {
		super(message);
	}
}
