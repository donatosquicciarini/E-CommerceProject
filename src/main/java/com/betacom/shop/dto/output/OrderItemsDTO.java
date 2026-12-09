package com.betacom.shop.dto.output;

import java.time.LocalDate;
import java.util.List;

import com.betacom.shop.models.Orders;
import com.betacom.shop.models.ProductsVariant;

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
	private ProductsVariant variant;
	private Integer quantity;
	private Long purchasePrice;
}
