package com.betacom.shop.dto.output;

import com.betacom.shop.enums.Roles;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LoginDTO {

	private Integer id;
	private String username;
	private Roles role;
	private String  accessToken;
}
