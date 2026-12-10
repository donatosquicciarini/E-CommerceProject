package com.betacom.shop.users;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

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
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UsersControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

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
		mockMvc.perform(post("/rest/users/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(login("luigi", "password123"))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").exists())
			.andExpect(jsonPath("$.username").value("luigi"))
			.andExpect(jsonPath("$.role").value("USER"));
	}

	@Test
	@Order(5)
	public void loginErratoRest() throws Exception {
		log.debug("loginErratoRest");
		mockMvc.perform(post("/rest/users/login")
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
		mockMvc.perform(get("/rest/users/getById").param("id", "99999"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value("user-ntfnd"));
	}
}
