package com.betacom.shop.dto.output;

import java.math.BigDecimal;

import com.betacom.shop.enums.Brand;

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
public class ProductsDTO {

    private Integer id;
    private Integer categoryId;
    private String name;
    private Brand brand;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private Boolean active;
}