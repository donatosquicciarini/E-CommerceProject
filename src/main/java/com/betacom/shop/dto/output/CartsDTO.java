package com.betacom.shop.dto.output;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder

public class CartsDTO {
	
	private Integer id;
	private Integer userId;
	private LocalDateTime updatedAt;
	private List<CartItemsDTO> items;
	private BigDecimal total;
	

}
