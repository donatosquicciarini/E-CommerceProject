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
import org.springframework.security.test.context.support.WithMockUser;

import com.betacom.shop.dto.input.LoginReq;
import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.output.LoginDTO;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.services.interfaces.IAuthServices;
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

	@Autowired
	private IAuthServices authS;

	// per un ADMIN conta solo il ruolo: l'id non viene confrontato con nulla
	private static final Integer ADMIN_ID = -1;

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
		LoginDTO dto = authS.login(login("mario", "password123")).loginDTO();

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
				() -> authS.login(login("mario", "sbagliata")));
		assertEquals("login-invalid", ex.getMessage());

		ex = assertThrows(ShopException.class,
				() -> authS.login(login("nessuno", "password123")));
		assertEquals("login-invalid", ex.getMessage());
	}

	@Test
	@Order(6)
	@WithMockUser(username = "mario")
	public void updateSenzaPassword() throws Exception {
		log.debug("updateSenzaPassword");
		Integer id = usersR.findByUsername("mario").orElseThrow().getId();

		UsersReq req = mario();
		req.setId(id);
		req.setLastName("Bianchi");
		req.setPassword(null);
		usersS.update(id, req);

		assertEquals("Bianchi", usersS.getById(id, id).getLastName());
		// senza password nella richiesta, la vecchia deve funzionare ancora
		assertNotNull(authS.login(login("mario", "password123")));
	}

	@Test
	@Order(7)
	@WithMockUser(roles = "ADMIN")
	public void getByIdInesistente() {
		log.debug("getByIdInesistente");
		ShopException ex = assertThrows(ShopException.class, () -> usersS.getById(ADMIN_ID, 99999));
		assertEquals("user-ntfnd", ex.getMessage());
	}

	@Test
	@Order(8)
	@WithMockUser(roles = "ADMIN")
	public void delete() throws Exception {
		log.debug("delete");
		UsersReq req = mario();
		req.setUsername("dacancellare");
		req.setEmail("dacancellare@test.it");
		usersS.create(req);
		Integer id = usersR.findByUsername("dacancellare").orElseThrow().getId();

		usersS.delete(id);

		ShopException ex = assertThrows(ShopException.class, () -> usersS.getById(ADMIN_ID, id));
		assertEquals("user-ntfnd", ex.getMessage());
	}

	// ---------- ruoli ----------

	@Test
	@Order(9)
	public void createIgnoraRuoloAdmin() throws Exception {
		log.debug("createIgnoraRuoloAdmin");
		// registrazione pubblica (nessun utente loggato): il ruolo richiesto viene ignorato
		UsersReq req = mario();
		req.setUsername("furbetto");
		req.setEmail("furbetto@test.it");
		req.setRole(Roles.ADMIN);
		usersS.create(req);

		assertEquals(Roles.USER, usersR.findByUsername("furbetto").orElseThrow().getRole());
	}

	@Test
	@Order(10)
	@WithMockUser(roles = "ADMIN")
	public void createAdminDaAdmin() throws Exception {
		log.debug("createAdminDaAdmin");
		UsersReq req = mario();
		req.setUsername("nuovoadmin");
		req.setEmail("nuovoadmin@test.it");
		req.setRole(Roles.ADMIN);
		usersS.create(req);

		assertEquals(Roles.ADMIN, usersR.findByUsername("nuovoadmin").orElseThrow().getRole());
	}

	@Test
	@Order(11)
	@WithMockUser(username = "mario")
	public void updateRuoloDaUserIgnorato() throws Exception {
		log.debug("updateRuoloDaUserIgnorato");
		Users mario = usersR.findByUsername("mario").orElseThrow();

		UsersReq req = mario();
		req.setId(mario.getId());
		req.setPassword(null);
		req.setRole(Roles.ADMIN);
		usersS.update(mario.getId(), req);

		assertEquals(Roles.USER, usersR.findByUsername("mario").orElseThrow().getRole());
	}

	@Test
	@Order(12)
	@WithMockUser(username = "mario")
	public void updateAltroUtenteVietato() {
		log.debug("updateAltroUtenteVietato");
		Integer marioId = usersR.findByUsername("mario").orElseThrow().getId();
		Users altro = usersR.findByUsername("furbetto").orElseThrow();

		UsersReq req = mario();
		req.setId(altro.getId());
		req.setUsername("furbetto");
		req.setEmail("furbetto@test.it");
		req.setPassword(null);

		ShopException ex = assertThrows(ShopException.class, () -> usersS.update(marioId, req));
		assertEquals("user-forbidden", ex.getMessage());
	}
}
