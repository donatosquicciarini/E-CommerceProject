package com.betacom.shop.models;


import java.util.List;

import com.betacom.shop.enums.Roles;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class Users {

	@Id
	@GeneratedValue (strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(
			length=100,
			nullable = false,
			unique = true
			)
	private String username;
	
	@Column(
			name = "first_name",
			length=100,
			nullable = false
			)
	private String firstName;
	
	@Column(
			name = "last_name",
			length=100,
			nullable = false
			)
	private String lastName;
	
	@Column(
			length=100,
			nullable = false
			)
	private String password;
	
	@Column(
			length=100,
			nullable = false,
			unique = true
			)
	private String email;
	
	@Enumerated(EnumType.STRING)
	@Column(
			nullable = false
			)
	private Roles role;
	
	@OneToMany(mappedBy = "user")
	private List<Reviews> reviews;
	
	@OneToOne(mappedBy = "user")
	private Carts cart;
	
	@OneToMany(mappedBy = "user")
	private List<Orders> orders;
}
