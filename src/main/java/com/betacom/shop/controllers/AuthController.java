package com.betacom.shop.controllers;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betacom.shop.dto.input.LoginReq;
import com.betacom.shop.dto.input.ValidationGroup;
import com.betacom.shop.dto.output.LoginDTO;
import com.betacom.shop.dto.output.LoginResult;
import com.betacom.shop.services.interfaces.IAuthServices;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/rest/utente")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthServices authServices;
    
    @Value("${jwt.refresh-expiration-days}")
    private long refreshExpirationDays;

    @Value("${jwt.cookie-secure}")
    private boolean cookieSecure;
    
    @SecurityRequirements
    @PostMapping("/public/login")
    public ResponseEntity<LoginDTO> login(
            @Validated(ValidationGroup.Create.class) @RequestBody LoginReq req) throws Exception {

        LoginResult result = authServices.login(req);

        return ResponseEntity.ok()
                .header(
                    HttpHeaders.SET_COOKIE,
                    createRefreshCookie(result.refreshToken(), Duration.ofDays(refreshExpirationDays)).toString()
                )
                .body(result.loginDTO());
    }
    
    @SecurityRequirements
    @PostMapping("/public/refresh")
    public ResponseEntity<LoginDTO> refresh(
            @CookieValue(           // springboot recupera il valore del cookie inviato dal browser
                    name = "refresh_token",
                    required = false) String refreshToken) {

        return ResponseEntity.ok(
                authServices.refresh(refreshToken)
        );
    }
    
    @SecurityRequirements
    @PostMapping("/public/logout")
    public ResponseEntity<Void> logout() {

    	   return ResponseEntity.noContent()
    	            .header(
    	                HttpHeaders.SET_COOKIE,
    	                createRefreshCookie("", Duration.ZERO).toString()
    	            )
    	            .build();
    }
    
    /*
     * create refresh cookie partendo del refresh cookie creato dal servizio
     */
    private ResponseCookie createRefreshCookie(String refreshToken, Duration maxAge) {

        return ResponseCookie
                .from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/rest/utente/public")
                .maxAge(maxAge)
                .build();
    }
}