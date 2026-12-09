package com.betacom.shop.dto.output;
import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CartItemsDTO {

	private Integer id;           
	private Integer variantId;  
	private String name;          
	private String imageUrl;      
	private String size;          
	private String color;         
	private BigDecimal price;     
	private Integer quantity;     
	private BigDecimal subtotal;  
}