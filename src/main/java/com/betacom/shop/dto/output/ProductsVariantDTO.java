package com.betacom.shop.dto.output;

import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ProductsVariantDTO {

    private Integer id;
    private Integer productId;
    private Size size;
    private Color color;
    private Integer stockQuantity;
    private Boolean active;
}