package com.betacom.shop.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.betacom.shop.exceptions.ShopException;

/*
 * Controlli sull'utente della richiesta corrente.
 * L'id arriva dai controller, che lo leggono dal claim "userId" del JWT
 * (@AuthenticationPrincipal): l'id non cambia mai, lo username sì.
 * Il ruolo arriva dal claim "role" (vedi JwtService e SecurityConfig).
 */
@Component
public class CurrentUser {

	public boolean isAdmin() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && auth.getAuthorities().stream()
				.anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
	}

	// un USER (userId) può agire solo sui propri dati, un ADMIN su tutti
	public void checkOwner(Integer userId, Integer ownerId, String forbiddenKey) {
		if (!isAdmin() && !userId.equals(ownerId))
			throw new ShopException(forbiddenKey);
	}
}
