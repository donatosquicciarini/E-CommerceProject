package com.betacom.shop.dto.input;



import java.time.LocalDateTime;

import com.betacom.shop.enums.OrderStatus;
import com.betacom.shop.models.Users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class OrdersReq {
	@NotNull(groups = {ValidationGroup.Update.class} , message = "ord-no-id" )
	private Integer id;
	
	@NotNull(groups = ValidationGroup.Create.class , message = "ord-user-invalid")
	private Integer userId;
	
	@NotBlank(groups = ValidationGroup.Create.class , message = "ord-no-add")	
	private String shippingAddress;
	
	
}
