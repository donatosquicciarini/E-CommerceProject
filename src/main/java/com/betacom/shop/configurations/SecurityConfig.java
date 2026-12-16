package com.betacom.shop.configurations;

import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /*
     * URL pubblici: login, refresh, logout, catalogo in lettura e immagini dei prodotti.
     * Il frontend deve chiamare login, refresh e logout SENZA header Authorization:
     * un token scaduto viene rifiutato con 401 anche qui.
     */
    private static final RequestMatcher URL_PUBBLICI = new OrRequestMatcher(
            pathPattern("/rest/utente/public/**"),
            pathPattern(HttpMethod.GET, "/rest/products/**"),
            pathPattern(HttpMethod.GET, "/rest/products-variants/**"),
            pathPattern(HttpMethod.GET, "/rest/categories/**"),
            pathPattern(HttpMethod.GET, "/rest/reviews/**"),
            pathPattern(HttpMethod.GET, "/rest/utilities/public/**"),
            pathPattern(HttpMethod.GET, "/images/**"));

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            @Qualifier("jwtDecoder") JwtDecoder jwtDecoder) throws Exception {

        return http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // login, refresh, logout e catalogo consultabile senza login
                .requestMatchers(URL_PUBBLICI).permitAll()
                // registrazione
                .requestMatchers(HttpMethod.POST, "/rest/users/create").permitAll()
                // gestione del catalogo (i GET restano pubblici: la regola sopra viene prima)
                .requestMatchers(
                        "/rest/products/**",
                        "/rest/products-variants/**",
                        "/rest/categories/**",
                        "/rest/utilities/admin/**").hasRole("ADMIN")
                // gestione ordini e liste globali
                .requestMatchers(
                        "/rest/orders/changeStatus",
                        "/rest/orders/list",
                        "/rest/orders/listByStatus",
                        "/rest/orderItems/list",
                        "/rest/orderItems/listByVariant").hasRole("ADMIN")
                .requestMatchers("/rest/users/list", "/rest/users/delete/**").hasRole("ADMIN")
                .requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()

            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt
                        .decoder(jwtDecoder)
                        .jwtAuthenticationConverter(jwtAuthenticationConverter)
            ))

            .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String role = jwt.getClaimAsString("role");
            if (role == null || role.isBlank()) {
                return List.of();
            }

            return List.of(new SimpleGrantedAuthority("ROLE_" + role));
        });

        return converter;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }
    
	@Bean
	PasswordEncoder getPasswordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	WebMvcConfigurer corsConfigure() {
		return new WebMvcConfigurer() {

			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/**")
				.allowedOrigins("http://localhost:4200")
				.allowedMethods("GET", "POST", "PATCH", "DELETE", "PUT")
				.allowedHeaders("*")
				.allowCredentials(true);
			}
		};
	}
}
