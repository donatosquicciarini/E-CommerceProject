package com.betacom.shop.services.implementations;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.LoginReq;
import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.output.LoginDTO;
import com.betacom.shop.dto.output.UsersDTO;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.mapper.UsersMap;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.ICartsRepository;
import com.betacom.shop.repositories.IOrdersRepository;
import com.betacom.shop.repositories.IReviewsRepository;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.services.interfaces.IUsersServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class UsersImpl implements IUsersServices {

	private final IUsersRepository usersR;
	private final IOrdersRepository ordersR;
	private final IReviewsRepository reviewsR;
	private final ICartsRepository cartsR;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	@Override
	public void create(UsersReq req) throws Exception {
		log.debug("create {}", req.getUsername());

		String username = req.getUsername().trim();
		String email = req.getEmail().trim().toLowerCase();

		if (usersR.existsByUsernameIgnoreCase(username))
			throw new ShopException("user-username-fnd");
		if (usersR.existsByEmailIgnoreCase(email))
			throw new ShopException("user-email-fnd");

		Users user = new Users();
		user.setUsername(username);
		user.setFirstName(req.getFirstName());
		user.setLastName(req.getLastName());
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(req.getPassword()));
		user.setRole(req.getRole());

		usersR.save(user);
	}

	@Transactional
	@Override
	public void update(UsersReq req) throws Exception {
		log.debug("update {}", req.getId());

		Users user = usersR.findById(req.getId())
				.orElseThrow(() -> new ShopException("user-ntfnd"));

		String username = req.getUsername().trim();
		String email = req.getEmail().trim().toLowerCase();

		if (!user.getUsername().equalsIgnoreCase(username) && usersR.existsByUsernameIgnoreCase(username))
			throw new ShopException("user-username-fnd");
		if (!user.getEmail().equalsIgnoreCase(email) && usersR.existsByEmailIgnoreCase(email))
			throw new ShopException("user-email-fnd");

		user.setUsername(username);
		user.setFirstName(req.getFirstName());
		user.setLastName(req.getLastName());
		user.setEmail(email);

		// password vuota o assente = invariata; se c'è, stesse regole della registrazione
		if (req.getPassword() != null && !req.getPassword().isBlank()) {
			if (req.getPassword().length() < 8 || req.getPassword().length() > 50)
				throw new ShopException("user-password-invalid");
			user.setPassword(passwordEncoder.encode(req.getPassword()));
		}

		if (req.getRole() != null)
			user.setRole(req.getRole());

		usersR.save(user);
	}

	@Transactional
	@Override
	public void delete(Integer id) throws Exception {
		log.debug("delete {}", id);

		Users user = usersR.findById(id)
				.orElseThrow(() -> new ShopException("user-ntfnd"));

		if (ordersR.existsByUserId(id))
			throw new ShopException("user-has-orders");

		reviewsR.deleteByUserId(id);
		cartsR.findByUserId(id).ifPresent(cartsR::delete);

		usersR.delete(user);
	}

	@Transactional(readOnly = true)
	@Override
	public List<UsersDTO> list() {
		log.debug("list");
		return UsersMap.buildUsersDTO(usersR.findAll());
	}

	@Transactional(readOnly = true)
	@Override
	public UsersDTO getById(Integer id) throws Exception {
		log.debug("getById {}", id);
		Users user = usersR.findById(id)
				.orElseThrow(() -> new ShopException("user-ntfnd"));
		return UsersMap.buildUsersDTO(user);
	}

	@Transactional(readOnly = true)
	@Override
	public LoginDTO login(LoginReq req) throws Exception {
		log.debug("login {}", req.getUsername());

		// come in registrazione, lo username non distingue maiuscole/minuscole
		Users user = usersR.findByUsernameIgnoreCase(req.getUsername().trim())
				.orElseThrow(() -> new ShopException("login-invalid"));

		if (!passwordEncoder.matches(req.getPassword(), user.getPassword()))
			throw new ShopException("login-invalid");

		return LoginDTO.builder()
				.id(user.getId())
				.username(user.getUsername())
				.role(user.getRole())
				.build();
	}
}
