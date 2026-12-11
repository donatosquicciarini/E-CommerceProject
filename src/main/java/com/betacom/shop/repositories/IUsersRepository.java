package com.betacom.shop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.Users;

public interface IUsersRepository extends JpaRepository<Users, Integer> {

	Optional<Users> findByUsername(String username);

	boolean existsByUsername(String username);

	// confronti senza distinguere maiuscole/minuscole
	boolean existsByUsernameIgnoreCase(String username);
	Optional<Users> findByUsernameIgnoreCase(String username);

	boolean existsByEmailIgnoreCase(String email);
}
