package com.betacom.shop.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cart_items",
uniqueConstraints = @UniqueConstraint(columnNames = {"cart_id", "variant_id"}))

public class CartItems {
	
	@Id
	@GeneratedValue (strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn (name="variant_id", nullable=false)
	private ProductsVariant variant;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn (name="cart_id", nullable=false)
	private Carts cart;
	
	@Column (name="quantity", nullable=false)
	private Integer quantity;
	
	

}
