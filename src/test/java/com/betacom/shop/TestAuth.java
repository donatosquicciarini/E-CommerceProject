package com.betacom.shop;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.test.context.TestSecurityContextHolder;

import com.betacom.shop.enums.Roles;

/*
 * I controller leggono l'utente dal claim "userId" del token: @WithMockUser non ne ha uno.
 * login() imposta un utente con un JWT finto, valido fino alla fine del test.
 */
public final class TestAuth {

	private TestAuth() {
	}

	public static void login(Integer userId, Roles role) {
		Jwt jwt = Jwt.withTokenValue("token-di-test")
				.header("alg", "none")
				// come nei token veri: i numeri JSON vengono letti come Long
				.claim("userId", userId.longValue())
				.claim("role", role.name())
				.build();
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(new JwtAuthenticationToken(jwt,
				List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))));
		TestSecurityContextHolder.setContext(context);
	}
}
