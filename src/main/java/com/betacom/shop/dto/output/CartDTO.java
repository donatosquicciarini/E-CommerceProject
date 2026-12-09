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

public class CartDTO {
	
	private Integer id;
	private Integer userId;
	private LocalDateTime updatedAt;
	private List<CartItemDTO> items;
	private BigDecimal total;
	

}
