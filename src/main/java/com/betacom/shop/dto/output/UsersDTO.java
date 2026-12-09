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
public class UsersDTO {
	
	    private Integer id;
	    private String username;
	    private String firstName;
	    private String lastName;
	    private String email;
	    private Roles role;
	}

