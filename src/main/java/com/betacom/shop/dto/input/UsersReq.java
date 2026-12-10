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
	
	@NotNull(groups = {ValidationGroup.Update.class}, message = "Id utente non presente")
    private Integer id;

    @NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "Username non presente")
    @Size(max = 100, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "Username troppo lungo (max 100)")
    private String username;

    @NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class},message = "Nome non presente")
    @Size(max = 100, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "Nome troppo lungo (max 100)")
    private String firstName;

    @NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class},message = "Cognome non presente")
    @Size(max = 100, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "Cognome troppo lungo (max 100)")
    private String lastName;

    @NotBlank(groups = {ValidationGroup.Create.class}, message = "Password non presente") 
    @Size(min = 8, max = 100, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "La password deve avere tra 8 e 100 caratteri")
    private String password;

    @NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class},message = "Email non presente") 
    @Email(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "Email non valida")
    @Size(max = 100, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "Email troppo lunga (max 100)")
    private String email;

    @NotNull(groups = {ValidationGroup.Create.class}, message = "Ruolo non presente")
    private Roles role;
}
