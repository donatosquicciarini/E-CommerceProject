package com.betacom.shop.dto.input;

import java.math.BigDecimal;

import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ProductsVariantReq {

    @NotNull(groups = ValidationGroup.Create.class, message = "var-no-prod")
    private Integer productId;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "var-no-size")
    private Size size;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "var-no-color")
    private Color color;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "var-no-price")
    @DecimalMin(value = "0.00", groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "var-price-invalid")
    private BigDecimal price;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "var-no-stock")
    @Min(value = 0, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "var-stock-invalid")
    private Integer stock;

    private String sku;

    private Boolean active;
}
