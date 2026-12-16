package com.betacom.shop.services.implementations;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.output.MeDTO;
import com.betacom.shop.dto.output.UsersDTO;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.mapper.UsersMap;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.ICartsRepository;
import com.betacom.shop.repositories.IOrdersRepository;
import com.betacom.shop.repositories.IReviewsRepository;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.security.CurrentUser;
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
	private final CurrentUser currentUser;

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
		// solo un ADMIN può scegliere il ruolo; la registrazione pubblica crea sempre USER
		user.setRole(currentUser.isAdmin() && req.getRole() != null ? req.getRole() : Roles.USER);

		usersR.save(user);
	}

	@Transactional
	@Override
	public void update(Integer userId, UsersReq req) throws Exception {
		log.debug("update {}", req.getId());

		Users user = usersR.findById(req.getId())
				.orElseThrow(() -> new ShopException("user-ntfnd"));

		// un USER può modificare solo il proprio profilo
		currentUser.checkOwner(userId, user.getId(), "user-forbidden");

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

		// il ruolo lo cambia solo un ADMIN
		if (currentUser.isAdmin() && req.getRole() != null)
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
	public MeDTO me(Integer userId) throws Exception {
		log.debug("me {}", userId);
		Users user = usersR.findById(userId)
				.orElseThrow(() -> new ShopException("user-ntfnd"));
		// il carrello nasce al primo utilizzo: può non esistere ancora
		int cartSize = cartsR.findByUserId(userId)
				.map(c -> c.getItems().size())
				.orElse(0);
		return MeDTO.builder()
				.id(user.getId())
				.username(user.getUsername())
				.role(user.getRole())
				.cartSize(cartSize)
				.build();
	}

	@Transactional(readOnly = true)
	@Override
	public UsersDTO getById(Integer userId, Integer id) throws Exception {
		log.debug("getById {}", id);
		// un USER può leggere solo il proprio profilo
		currentUser.checkOwner(userId, id, "user-forbidden");
		Users user = usersR.findById(id)
				.orElseThrow(() -> new ShopException("user-ntfnd"));
		return UsersMap.buildUsersDTO(user);
	}

}
