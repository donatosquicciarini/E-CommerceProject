package com.betacom.shop.models;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "order_items")
public class OrderItems {
	@Id
	@GeneratedValue (strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn (name="order_id", nullable=false)
	private Orders order;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn (name="variant_id", nullable=false)
	private ProductsVariant variant;
	
	@Column (name="quantity", nullable=false)
	private Integer quantity;
	
	@Column (name="purchase_price", nullable=false, precision = 10, scale = 2)
	private BigDecimal purchasePrice;
}
