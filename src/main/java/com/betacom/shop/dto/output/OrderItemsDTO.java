package com.betacom.shop.dto.output;

import java.math.BigDecimal;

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
	private String productName;
	private String imageUrl;
	private Integer quantity;
	private BigDecimal purchasePrice;
}
