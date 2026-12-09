package com.betacom.shop.dto.input;

import java.math.BigDecimal;

import com.betacom.shop.enums.Brand;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @NotNull(groups = {ValidationGroup.Update.class},message = "Id prodotto non presente")
    private Integer id;

    @NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "Id categoria non presente")
    private Integer categoryId;

    @NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "Nome prodotto non presente")
    private String name;

    @NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "Brand non presente")
    private Brand brand;

    private String description;

    @NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "Prezzo non presente")
    @DecimalMin(value = "0.00", groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "Il prezzo non può essere negativo")
    private BigDecimal price;

    private String imageUrl;

    @NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "Stato prodotto non presente")
    private Boolean active;
}