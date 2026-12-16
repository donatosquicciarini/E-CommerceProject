package com.betacom.shop.security;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.IUsersRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final IUsersRepository utenteRepository;
    /*
     * Quando un utente tenta il login
     *  Spring Security chiama loadUserByUsername().
     */
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Users utente = utenteRepository
        		.findByUsernameIgnoreCase(username.trim())
        		.orElseThrow(() -> new UsernameNotFoundException("Utente non trovato"));

        return User.builder()
            .username(utente.getUsername())
            .password(utente.getPassword())
            .roles(utente.getRole().name())
            .build();
    }
}
