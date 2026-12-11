package com.betacom.shop.dto.input;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class OrderItemsReq {
	// le righe si creano solo insieme all'ordine: nessun vincolo per il gruppo Update
	private Integer id;

	@NotNull(groups = ValidationGroup.Create.class,message = "ordit-no-var")
	private Integer variantId;
	
	// impostato da OrdersImpl.create dopo il salvataggio dell'ordine: il client non lo manda
	private Integer orderId;
	
	@Positive(groups = ValidationGroup.Create.class, message = "ordit-quantity-invalid")
	@NotNull(groups = ValidationGroup.Create.class , message = "ordit-quantity-invalid")	
	private Integer quantity;
	
	
}
