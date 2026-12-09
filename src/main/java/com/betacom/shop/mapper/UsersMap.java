package com.betacom.shop.mapper;

import java.util.List;

import com.betacom.shop.dto.output.UsersDTO;
import com.betacom.shop.models.Users;

public class UsersMap {

	public static UsersDTO buildUsersDTO(Users user) {
		return UsersDTO.builder()
				.id(user.getId())
				.username(user.getUsername())
				.firstName(user.getFirstName())
				.lastName(user.getLastName())
				.email(user.getEmail())
				.role(user.getRole())
				.build();
	}

	public static List<UsersDTO> buildUsersDTO(List<Users> lU) {
		return lU.stream()
				.map(u -> buildUsersDTO(u))
				.toList();
	}
}
