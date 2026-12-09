package com.betacom.shop.dto.input;

import com.betacom.shop.models.Orders;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class OrderItemsReq {
	@NotNull(groups = {ValidationGroup.Update.class} , message = "ordit-no-id" )
	private Integer id;
	
	@NotNull(groups = ValidationGroup.Create.class , message = "ordit-orderid-invalid")	
	private Integer orderId;

	@NotNull(groups = ValidationGroup.Create.class,message = "ordit-no-var")
	private Integer variantId;
	
	@Positive(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class} ,message = "ordit-quantity-invalid")
	@NotNull(groups = ValidationGroup.Create.class , message = "ordit-quantity-invalid")	
	private Integer quantity;
	
	
}
