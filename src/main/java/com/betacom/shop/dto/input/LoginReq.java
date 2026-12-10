package com.betacom.shop.dto.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginReq {

	@NotBlank(groups = {ValidationGroup.Create.class}, message = "login-no-username")
	private String username;

	@NotBlank(groups = {ValidationGroup.Create.class}, message = "login-no-password")
	private String password;

	@Override
	public String toString() {
		return "LoginReq [username=" + username + "]";
	}
}
