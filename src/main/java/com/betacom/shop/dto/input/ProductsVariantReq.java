package com.betacom.shop.dto.input;

import java.math.BigDecimal;

import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ProductsVariantReq {

    @NotNull(groups = ValidationGroup.Create.class, message = "prodotto-non-indicato")
    private Integer productId;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "taglia-non-indicata")
    private Size size;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "colore-non-indicato")
    private Color color;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "prezzo-non-indicato")
    @Min(value = 0, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class})
    private BigDecimal price;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "stock-non-indicato")
    @Min(value = 0, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class})
    private Integer stock;

    private String sku;

    private Boolean active;
}