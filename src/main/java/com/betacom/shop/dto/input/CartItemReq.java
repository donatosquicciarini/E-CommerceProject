package com.betacom.shop.dto.input;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter

public class CartItemReq {

	@Min(value = 1, groups = {ValidationGroup.Update.class, ValidationGroup.Create.class})
	@NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}) 
	private Integer quantity;
	
	@NotNull(groups = {ValidationGroup.Create.class}) 
	private Integer userId;

	
	@NotNull(groups = {ValidationGroup.Create.class}) 
	private Integer variantId;
	
	
	@NotNull(groups = {ValidationGroup.Update.class}) 
	private Integer id;
	
	
}
	
	


