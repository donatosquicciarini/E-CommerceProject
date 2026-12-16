package com.betacom.shop.users;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

import jakarta.servlet.http.Cookie;

import com.betacom.shop.TestAuth;
import com.betacom.shop.dto.input.LoginReq;
import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.output.UsersDTO;
import com.betacom.shop.enums.Roles;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UsersControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private JwtEncoder jwtEncoder;

	private UsersReq luigi() {
		return UsersReq.builder()
				.username("luigi")
				.firstName("Luigi")
				.lastName("Verdi")
				.email("luigi@test.it")
				.password("password123")
				.role(Roles.USER)
				.build();
	}

	private LoginReq login(String username, String password) {
		LoginReq req = new LoginReq();
		req.setUsername(username);
		req.setPassword(password);
		return req;
	}

	@Test
	@Order(1)
	public void createRest() throws Exception {
		log.debug("createRest");
		mockMvc.perform(post("/rest/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(luigi())))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("Create successfull"));
	}

	@Test
	@Order(2)
	public void createSenzaEmail() throws Exception {
		log.debug("createSenzaEmail");
		UsersReq req = luigi();
		req.setUsername("luigi2");
		req.setEmail(null);

		mockMvc.perform(post("/rest/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("user-no-email"));
	}

	@Test
	@Order(3)
	public void createPasswordCorta() throws Exception {
		log.debug("createPasswordCorta");
		UsersReq req = luigi();
		req.setUsername("luigi3");
		req.setEmail("luigi3@test.it");
		req.setPassword("abc");

		mockMvc.perform(post("/rest/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("user-password-invalid"));
	}

	@Test
	@Order(4)
	public void loginRest() throws Exception {
		log.debug("loginRest");
		mockMvc.perform(post("/rest/utente/public/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(login("luigi", "password123"))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").exists())
			.andExpect(jsonPath("$.username").value("luigi"))
			.andExpect(jsonPath("$.role").value("USER"))
			.andExpect(jsonPath("$.accessToken").isNotEmpty())
			.andExpect(cookie().exists("refresh_token"))
			.andExpect(cookie().httpOnly("refresh_token", true));
	}

	@Test
	@Order(5)
	public void loginErratoRest() throws Exception {
		log.debug("loginErratoRest");
		mockMvc.perform(post("/rest/utente/public/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(login("luigi", "sbagliata"))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("login-invalid"));
	}

	@Test
	@Order(6)
	public void listRest() throws Exception {
		log.debug("listRest");
		MvcResult result = mockMvc.perform(get("/rest/users/list"))
			.andExpect(status().isOk())
			.andReturn();

		List<UsersDTO> lU = objectMapper.readValue(
				result.getResponse().getContentAsString(),
				new TypeReference<List<UsersDTO>>() {});

		assertFalse(lU.isEmpty());
	}

	@Test
	@Order(7)
	public void getByIdInesistenteRest() throws Exception {
		log.debug("getByIdInesistenteRest");
		TestAuth.login(1, Roles.ADMIN);
		mockMvc.perform(get("/rest/users/getById").param("id", "99999"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("user-ntfnd"));
	}

	@Test
	@Order(8)
	@WithAnonymousUser
	public void registrazioneNonPuoCreareAdmin() throws Exception {
		log.debug("registrazioneNonPuoCreareAdmin");
		UsersReq req = luigi();
		req.setUsername("hacker");
		req.setEmail("hacker@test.it");
		req.setRole(Roles.ADMIN);

		mockMvc.perform(post("/rest/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
			.andExpect(status().isOk());

		// il ruolo richiesto viene ignorato: l'utente è USER
		mockMvc.perform(post("/rest/utente/public/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(login("hacker", "password123"))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("USER"));
	}

	// ---------- l'utente si riconosce per id, non per username ----------

	private void registra(String username, String email) throws Exception {
		UsersReq req = luigi();
		req.setUsername(username);
		req.setEmail(email);
		mockMvc.perform(post("/rest/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
			.andExpect(status().isOk());
	}

	@Test
	@Order(9)
	@WithAnonymousUser
	public void rinominaNonCambiaIdentita() throws Exception {
		log.debug("rinominaNonCambiaIdentita");
		registra("ren_alice", "ren_alice@test.it");

		// login vero: access token, id e cookie del refresh
		MvcResult res = mockMvc.perform(post("/rest/utente/public/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(login("ren_alice", "password123"))))
			.andExpect(status().isOk())
			.andReturn();
		String body = res.getResponse().getContentAsString();
		Integer aliceId = JsonPath.read(body, "$.id");
		String bearer = "Bearer " + JsonPath.read(body, "$.accessToken");
		Cookie refreshCookie = res.getResponse().getCookie("refresh_token");

		// alice cambia il proprio username
		UsersReq rinomina = UsersReq.builder()
				.id(aliceId).username("ren_alice2")
				.firstName("Alice").lastName("Rossi").email("ren_alice@test.it")
				.build();
		mockMvc.perform(patch("/rest/users/update")
				.header(HttpHeaders.AUTHORIZATION, bearer)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(rinomina)))
			.andExpect(status().isOk());

		// il vecchio token (sub = ren_alice) continua a funzionare
		mockMvc.perform(get("/rest/users/getById").param("id", aliceId.toString())
				.header(HttpHeaders.AUTHORIZATION, bearer))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.username").value("ren_alice2"));

		// /me dà i dati aggiornati, non quelli scritti nel token
		mockMvc.perform(get("/rest/users/me")
				.header(HttpHeaders.AUTHORIZATION, bearer))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(aliceId))
			.andExpect(jsonPath("$.username").value("ren_alice2"))
			.andExpect(jsonPath("$.role").value("USER"))
			.andExpect(jsonPath("$.cartSize").value(0));

		// un altro utente si registra con il vecchio username di alice
		registra("ren_alice", "ren_bob@test.it");

		// il vecchio refresh token resta di alice, non del nuovo utente
		mockMvc.perform(post("/rest/utente/public/refresh").cookie(refreshCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(aliceId))
			.andExpect(jsonPath("$.username").value("ren_alice2"))
			.andExpect(jsonPath("$.accessToken").isNotEmpty());
	}

	// ---------- token scaduto nell'header: 401 anche sugli URL pubblici ----------

	// access token firmato con la chiave vera ma scaduto da un'ora
	private String bearerScaduto() {
		Instant emesso = Instant.now().minus(2, ChronoUnit.HOURS);
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("utente-service")
				.issuedAt(emesso)
				.expiresAt(emesso.plus(60, ChronoUnit.MINUTES))
				.subject("scad_user")
				.claim("userId", 1)
				.claim("role", "USER")
				.claim("type", "access")
				.build();
		JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
		return "Bearer " + jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	@Test
	@Order(10)
	@WithAnonymousUser
	public void refreshConTokenScadutoNellHeader() throws Exception {
		log.debug("refreshConTokenScadutoNellHeader");
		registra("scad_user", "scad_user@test.it");
		Cookie refreshCookie = mockMvc.perform(post("/rest/utente/public/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(login("scad_user", "password123"))))
			.andExpect(status().isOk())
			.andReturn().getResponse().getCookie("refresh_token");

		// vecchio token nell'header: rifiutato anche con un cookie valido
		mockMvc.perform(post("/rest/utente/public/refresh")
				.cookie(refreshCookie)
				.header(HttpHeaders.AUTHORIZATION, bearerScaduto()))
			.andExpect(status().isUnauthorized());

		// il frontend deve chiamare il refresh senza header: basta il cookie
		mockMvc.perform(post("/rest/utente/public/refresh")
				.cookie(refreshCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.username").value("scad_user"))
			.andExpect(jsonPath("$.accessToken").isNotEmpty());
	}

	@Test
	@Order(11)
	@WithAnonymousUser
	public void logoutConTokenScaduto() throws Exception {
		log.debug("logoutConTokenScaduto");
		mockMvc.perform(post("/rest/utente/public/logout")
				.header(HttpHeaders.AUTHORIZATION, bearerScaduto()))
			.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/rest/utente/public/logout"))
			.andExpect(status().isNoContent())
			.andExpect(cookie().maxAge("refresh_token", 0));
	}

	@Test
	@Order(12)
	@WithAnonymousUser
	public void catalogoConTokenScaduto() throws Exception {
		log.debug("catalogoConTokenScaduto");
		mockMvc.perform(get("/rest/products/list")
				.header(HttpHeaders.AUTHORIZATION, bearerScaduto()))
			.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/rest/products/list"))
			.andExpect(status().isOk());
	}

	@Test
	@Order(13)
	@WithAnonymousUser
	public void endpointProtettoConTokenScaduto() throws Exception {
		log.debug("endpointProtettoConTokenScaduto");
		// sugli URL protetti il token scaduto viene ancora rifiutato
		mockMvc.perform(get("/rest/cart/getCart")
				.header(HttpHeaders.AUTHORIZATION, bearerScaduto()))
			.andExpect(status().isUnauthorized());
	}

	// ---------- /me ----------

	@Test
	@Order(14)
	@WithAnonymousUser
	public void meSenzaToken() throws Exception {
		log.debug("meSenzaToken");
		mockMvc.perform(get("/rest/users/me"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	@Order(15)
	public void meUtenteInesistente() throws Exception {
		log.debug("meUtenteInesistente");
		TestAuth.login(999999, Roles.USER);
		mockMvc.perform(get("/rest/users/me"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("user-ntfnd"));
	}
}
