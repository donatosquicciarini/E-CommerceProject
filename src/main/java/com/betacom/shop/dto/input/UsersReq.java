package com.betacom.shop.dto.input;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
    private Integer id;

    @NotBlank(message = "Username non presente") @Size(max = 100)
    private String username;

    @NotBlank(message = "Nome non presente") @Size(max = 100)
    private String firstName;

    @NotBlank(message = "Cognome non presente") @Size(max = 100)
    private String lastName;

    @NotBlank(message = "Password non presente") @Size(min = 8, max = 100)
    private String password;

    @NotBlank(message = "Email non presente") @Email @Size(max = 100)
    private String email;

	@NotBlank(message = "Ruolo non presente")
    private String role;
}
