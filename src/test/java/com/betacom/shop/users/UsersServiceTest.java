package com.betacom.shop.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.betacom.shop.dto.input.LoginReq;
import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.output.LoginDTO;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.services.interfaces.IUsersServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UsersServiceTest {

	@Autowired
	private IUsersServices usersS;

	@Autowired
	private IUsersRepository usersR;

	// richiesta valida riutilizzata dai test
	private UsersReq mario() {
		return UsersReq.builder()
				.username("mario")
				.firstName("Mario")
				.lastName("Rossi")
				.email("mario@test.it")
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
	public void create() throws Exception {
		log.debug("create");
		usersS.create(mario());

		assertTrue(usersS.list().stream().anyMatch(u -> "mario".equals(u.getUsername())));

		// la password in DB deve essere cifrata con BCrypt
		Users user = usersR.findByUsername("mario").orElseThrow();
		assertNotEquals("password123", user.getPassword());
		assertTrue(user.getPassword().startsWith("$2a$"));
	}

	@Test
	@Order(2)
	public void createUsernameDuplicato() {
		log.debug("createUsernameDuplicato");
		UsersReq req = mario();
		req.setEmail("altra@test.it");

		ShopException ex = assertThrows(ShopException.class, () -> usersS.create(req));
		assertEquals("user-username-fnd", ex.getMessage());
	}

	@Test
	@Order(3)
	public void createEmailDuplicata() {
		log.debug("createEmailDuplicata");
		UsersReq req = mario();
		req.setUsername("mario2");

		ShopException ex = assertThrows(ShopException.class, () -> usersS.create(req));
		assertEquals("user-email-fnd", ex.getMessage());
	}

	@Test
	@Order(4)
	public void loginOk() throws Exception {
		log.debug("loginOk");
		LoginDTO dto = usersS.login(login("mario", "password123"));

		assertNotNull(dto.getId());
		assertEquals("mario", dto.getUsername());
		assertEquals(Roles.USER, dto.getRole());
	}

	@Test
	@Order(5)
	public void loginErrato() {
		log.debug("loginErrato");
		// password sbagliata e username inesistente danno lo stesso errore
		ShopException ex = assertThrows(ShopException.class,
				() -> usersS.login(login("mario", "sbagliata")));
		assertEquals("login-invalid", ex.getMessage());

		ex = assertThrows(ShopException.class,
				() -> usersS.login(login("nessuno", "password123")));
		assertEquals("login-invalid", ex.getMessage());
	}

	@Test
	@Order(6)
	public void updateSenzaPassword() throws Exception {
		log.debug("updateSenzaPassword");
		Integer id = usersR.findByUsername("mario").orElseThrow().getId();

		UsersReq req = mario();
		req.setId(id);
		req.setLastName("Bianchi");
		req.setPassword(null);
		usersS.update(req);

		assertEquals("Bianchi", usersS.getById(id).getLastName());
		// senza password nella richiesta, la vecchia deve funzionare ancora
		assertNotNull(usersS.login(login("mario", "password123")));
	}

	@Test
	@Order(7)
	public void getByIdInesistente() {
		log.debug("getByIdInesistente");
		ShopException ex = assertThrows(ShopException.class, () -> usersS.getById(99999));
		assertEquals("user-ntfnd", ex.getMessage());
	}

	@Test
	@Order(8)
	public void delete() throws Exception {
		log.debug("delete");
		UsersReq req = mario();
		req.setUsername("dacancellare");
		req.setEmail("dacancellare@test.it");
		usersS.create(req);
		Integer id = usersR.findByUsername("dacancellare").orElseThrow().getId();

		usersS.delete(id);

		ShopException ex = assertThrows(ShopException.class, () -> usersS.getById(id));
		assertEquals("user-ntfnd", ex.getMessage());
	}
}
