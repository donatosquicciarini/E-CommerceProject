package com.betacom.shop.models;

import java.time.LocalDateTime;

import com.betacom.shop.enums.OrderStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "orders")
public class Orders {
	
	@Id
	@GeneratedValue (strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@OneToOne
	@JoinColumn(name="user_id", nullable=false, unique=true)
	private Users user;
	
	@Column (name="order_date")
	private LocalDateTime orderDate;
	
	@Column
	private OrderStatus status;
	
	@Column (nullable=false)
	private Long total;
	
	@Column (name="shipping_address", nullable=false)
	private String shippingAddress;
	
}
