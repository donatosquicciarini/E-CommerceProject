package com.betacom.shop.dto.output;

public record LoginResult(
		LoginDTO loginDTO,
		String refreshToken
		) {}
