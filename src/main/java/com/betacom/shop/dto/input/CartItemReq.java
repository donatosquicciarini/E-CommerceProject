package com.betacom.shop.dto.input;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class CartItemReq {

	// pezzi massimi della stessa variante in una riga del carrello
	public static final int MAX_QUANTITY = 10;

	@NotNull(groups = {ValidationGroup.Update.class}, message = "cart-no-id")
	private Integer id;

	@NotNull(groups = {ValidationGroup.Create.class}, message = "cart-no-user")
	private Integer userId;

	@NotNull(groups = {ValidationGroup.Create.class}, message = "cart-no-var")
	private Integer variantId;

	@NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "cart-no-quantity")
	@Min(value = 1, groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "cart-quantity-invalid")
	@Max(value = MAX_QUANTITY, groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "cart-quantity-invalid")
	private Integer quantity;
}
