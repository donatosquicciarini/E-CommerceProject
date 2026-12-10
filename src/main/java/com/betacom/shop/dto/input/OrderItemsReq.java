package com.betacom.shop.dto.input;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class OrderItemsReq {
	@NotNull(groups = {ValidationGroup.Update.class} , message = "ordit-no-id" )
	private Integer id;

	@NotNull(groups = ValidationGroup.Create.class,message = "ordit-no-var")
	private Integer variantId;
	
	// impostato da OrdersImpl.create dopo il salvataggio dell'ordine: il client non lo manda
	private Integer orderId;
	
	@Positive(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class} ,message = "ordit-quantity-invalid")
	@NotNull(groups = ValidationGroup.Create.class , message = "ordit-quantity-invalid")	
	private Integer quantity;
	
	
}
