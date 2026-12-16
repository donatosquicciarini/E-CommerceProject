package com.betacom.shop.security;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

import jakarta.servlet.http.Cookie;
import lombok.extern.slf4j.Slf4j;

/*
 * Attacchi classici al JWT: ognuno deve finire con 401 (o refresh-invalid per il cookie).
 * I primi due test sono di controllo: con un token giusto la richiesta passa (200)
 * o viene rifiutata solo per il ruolo (403). Così il 401 degli altri dipende davvero
 * dalla falsificazione. Non vengono creati utenti: conta solo il token.
 */
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@WithAnonymousUser
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TokenFalsificatiTest {

	// endpoint ADMIN che non usa CurrentUser: il risultato dipende solo dal token
	private static final String URL_ADMIN = "/rest/users/list";

	@Autowired
	private MockMvc mockMvc;

	// encoder vero del progetto, firma con la chiave privata di src/main/resources/keys
	@Autowired
	private JwtEncoder jwtEncoder;

	// ---------- helper ----------

	// token con gli stessi claims di JwtService.generateToken
	private String token(JwtEncoder encoder, String role, String type, String issuer) {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(issuer)
				.issuedAt(now)
				.expiresAt(now.plus(60, ChronoUnit.MINUTES))
				.subject("attaccante")
				.claim("userId", 1)
				.claim("role", role)
				.claim("type", type)
				.build();
		JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
		return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	private String tokenVero(String role) {
		return token(jwtEncoder, role, "access", "utente-service");
	}

	// encoder con una coppia di chiavi RSA nuova: quella che potrebbe generarsi un attaccante
	private JwtEncoder encoderAttaccante() throws Exception {
		KeyPairGenerator generatore = KeyPairGenerator.getInstance("RSA");
		generatore.initialize(2048);
		KeyPair chiavi = generatore.generateKeyPair();
		RSAKey rsaKey = new RSAKey.Builder((RSAPublicKey) chiavi.getPublic())
				.privateKey((RSAPrivateKey) chiavi.getPrivate())
				.build();
		return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
	}

	// Base64URL senza padding, come nelle tre parti di un JWT
	private String b64(String testo) {
		return Base64.getUrlEncoder().withoutPadding()
				.encodeToString(testo.getBytes(StandardCharsets.UTF_8));
	}

	private String json(String parte) {
		return new String(Base64.getUrlDecoder().decode(parte), StandardCharsets.UTF_8);
	}

	private ResultActions chiamaAdmin(String token) throws Exception {
		return mockMvc.perform(get(URL_ADMIN).header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
	}

	// 401 con il motivo nell'header WWW-Authenticate (scritto da BearerTokenAuthenticationEntryPoint)
	private void rifiutato(String token) throws Exception {
		chiamaAdmin(token)
			.andExpect(status().isUnauthorized())
			.andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, containsString("invalid_token")));
	}

	// ---------- controlli ----------

	@Test
	@Order(1)
	public void tokenValidoFunziona() throws Exception {
		log.debug("tokenValidoFunziona");
		chiamaAdmin(tokenVero("ADMIN")).andExpect(status().isOk());
	}

	@Test
	@Order(2)
	public void ruoloUserNonBasta() throws Exception {
		log.debug("ruoloUserNonBasta");
		// token autentico ma ruolo insufficiente: 403, non 401
		chiamaAdmin(tokenVero("USER")).andExpect(status().isForbidden());
	}

	// ---------- attacchi ----------

	@Test
	@Order(3)
	public void firmatoConUnAltraChiave() throws Exception {
		log.debug("firmatoConUnAltraChiave");
		// claims perfetti, ma la firma non si verifica con la nostra chiave pubblica
		rifiutato(token(encoderAttaccante(), "ADMIN", "access", "utente-service"));
	}

	@Test
	@Order(4)
	public void payloadModificato() throws Exception {
		log.debug("payloadModificato");
		String[] parti = tokenVero("USER").split("\\.");
		String payload = json(parti[1]);
		String payloadAdmin = payload.replace("\"role\":\"USER\"", "\"role\":\"ADMIN\"");
		assertNotEquals(payload, payloadAdmin, "il ruolo nel payload deve essere cambiato");

		// header e firma originali, payload modificato: la firma non corrisponde più
		rifiutato(parti[0] + "." + b64(payloadAdmin) + "." + parti[2]);
	}

	@Test
	@Order(5)
	public void algoritmoNone() throws Exception {
		log.debug("algoritmoNone");
		// token "non firmato": header alg=none e terza parte vuota
		String payloadAdmin = json(tokenVero("ADMIN").split("\\.")[1]);
		rifiutato(b64("{\"alg\":\"none\"}") + "." + b64(payloadAdmin) + ".");
	}

	@Test
	@Order(6)
	public void issuerSbagliato() throws Exception {
		log.debug("issuerSbagliato");
		// firma valida, ma emesso da un altro servizio
		rifiutato(token(jwtEncoder, "ADMIN", "access", "altro-service"));
	}

	@Test
	@Order(7)
	public void refreshUsatoComeAccess() throws Exception {
		log.debug("refreshUsatoComeAccess");
		// firma e issuer validi, ma type=refresh: non vale come access token
		rifiutato(token(jwtEncoder, "ADMIN", "refresh", "utente-service"));
	}

	@Test
	@Order(8)
	public void refreshFalsificato() throws Exception {
		log.debug("refreshFalsificato");
		// cookie del refresh firmato dall'attaccante: il refresh viene rifiutato
		String falso = token(encoderAttaccante(), "ADMIN", "refresh", "utente-service");
		mockMvc.perform(post("/rest/utente/public/refresh").cookie(new Cookie("refresh_token", falso)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("refresh-invalid"));
	}
}
