package com.betacom.shop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.Users;

public interface IUsersRepository extends JpaRepository<Users, Integer> {

	Optional<Users> findByUsername(String username);

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);
}
