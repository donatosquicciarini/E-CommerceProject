package com.betacom.shop.dto.output;

import com.betacom.shop.enums.Roles;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeDTO {

	private Integer id;
	private String username;
	private Roles role;
	// numero di righe nel carrello
	private Integer cartSize;
}
