package com.betacom.shop.dto.input;

import java.math.BigDecimal;

import com.betacom.shop.enums.Brand;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class ProductsReq {

    @NotNull(groups = {ValidationGroup.Update.class}, message = "prod-no-id")
    private Integer id;

    @NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "prod-no-cat")
    private Integer categoryId;

    @NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "prod-no-name")
    private String name;

    @NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "prod-no-brand")
    private Brand brand;

    @Size(max = 1000, groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "prod-description-too-long")
    private String description;

    @NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "prod-no-price")
    @DecimalMin(value = "0.00", groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "prod-price-invalid")
    private BigDecimal price;

    @Size(max = 1000, groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "prod-imageurl-too-long")
    private String imageUrl;

    @NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "prod-no-active")
    private Boolean active;
}
