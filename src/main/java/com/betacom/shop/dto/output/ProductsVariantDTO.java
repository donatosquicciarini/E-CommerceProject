package com.betacom.shop.dto.output;

import java.math.BigDecimal;

import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;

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
public class ProductsVariantDTO {

    private Integer id;
    private Integer productId;
    private Size size;
    private Color color;
    private BigDecimal price;
    private Integer stock;
    private String sku;
    private Boolean active;
}
