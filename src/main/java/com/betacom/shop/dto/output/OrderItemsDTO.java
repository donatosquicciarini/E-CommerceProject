package com.betacom.shop.dto.output;

import com.betacom.shop.dto.output.ProductsVariantDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderItemsDTO {
	private Integer id;
	private Integer orderId;
	private ProductsVariantDTO variant;
	private Integer quantity;
	private Long purchasePrice;
}
