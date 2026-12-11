package com.betacom.shop.dto.input;



import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class OrdersReq {
	@NotNull(groups = {ValidationGroup.Update.class} , message = "ord-no-id" )
	private Integer id;
	
	@NotNull(groups = ValidationGroup.Create.class , message = "ord-user-invalid")
	private Integer userId;
	
	@NotBlank(groups = ValidationGroup.Create.class , message = "ord-no-add")	
	private String shippingAddress;
	
	// @Valid: valida anche ogni OrderItemsReq della lista (quantity, variantId)
	@Valid
	@NotEmpty(groups = ValidationGroup.Create.class, message = "ord-no-items")
	private List<OrderItemsReq> items;
}
