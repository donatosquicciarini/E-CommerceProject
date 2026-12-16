package com.betacom.shop.services.implementations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import com.betacom.shop.dto.input.LoginReq;
import com.betacom.shop.dto.output.LoginDTO;
import com.betacom.shop.dto.output.LoginResult;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.security.JwtService;
import com.betacom.shop.services.interfaces.IAuthServices;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthImpl implements IAuthServices{

    private final AuthenticationManager authenticationManager;
    private final IUsersRepository utenteRepository;
    private final JwtService jwtService;

    @Override
    public LoginResult login(LoginReq req) {

        // come in registrazione, lo username non distingue maiuscole/minuscole
        String username = req.getUsername().trim();

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    username,
                    req.getPassword()
                )
            );
        } catch (AuthenticationException e) {
            // credenziali errate o utente inesistente: stesso messaggio per entrambi
            throw new ShopException("login-invalid");
        }

        Users utente = utenteRepository
            .findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ShopException("login-invalid"));

        String token = jwtService.generateToken(utente);


        LoginDTO dto = LoginDTO.builder()
        		.id(utente.getId())
        		.username(utente.getUsername())
        		.role(utente.getRole())
        		.accessToken(token)
        		.build();
        
        String refreshToken = jwtService.generateRefreshToken(utente);
        
        return new LoginResult(dto, refreshToken);

    }

    @Override
    public LoginDTO refresh(String refreshToken) {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ShopException("refresh-missing");
        }

        // Validazione del refresh token: restituisce l'id dell'utente
        Integer userId = jwtService.validateRefreshToken(refreshToken);

        // Recupero dell'utente per id: se nel frattempo ha cambiato username
        // il nuovo access token avrà quello aggiornato
        Users utente = utenteRepository
                .findById(userId)
                .orElseThrow(() -> new ShopException("user-ntfnd"));

        // Generazione del nuovo access token
        String token = jwtService.generateToken(utente);

        return LoginDTO.builder()
                .id(utente.getId())
                .username(utente.getUsername())
                .role(utente.getRole())
                .accessToken(token)
                .build();
    }
}