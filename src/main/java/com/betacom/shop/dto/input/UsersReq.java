package com.betacom.shop.dto.input;

import com.betacom.shop.enums.Roles;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsersReq {

	@NotNull(groups = {ValidationGroup.Update.class}, message = "user-no-id")
	private Integer id;

	@NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "user-no-username")
	@Size(max = 100, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "user-username-too-long")
	private String username;

	@NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "user-no-firstname")
	@Size(max = 100, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "user-firstname-too-long")
	private String firstName;

	@NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "user-no-lastname")
	@Size(max = 100, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "user-lastname-too-long")
	private String lastName;

	@NotBlank(groups = {ValidationGroup.Create.class}, message = "user-no-password")
	// in Update la password è facoltativa (vuota = invariata): la lunghezza si controlla in UsersImpl.update
	@Size(min = 8, max = 50, groups = {ValidationGroup.Create.class}, message = "user-password-invalid")
	private String password;

	@NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "user-no-email")
	@Email(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "user-email-invalid")
	@Size(max = 100, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "user-email-too-long")
	private String email;

	// facoltativo: viene applicato solo se la richiesta arriva da un ADMIN (vedi UsersImpl)
	private Roles role;
}
