package com.betacom.shop.dto.input;

import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;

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

    @NotNull(groups = ValidationGroup.Update.class, message = "var-no-id")
    private Integer id;

    @NotNull(groups = ValidationGroup.Create.class, message = "var-no-prod")
    private Integer productId;

    // taglia e colore si scelgono solo in creazione: l'update li ignora
    @NotNull(groups = ValidationGroup.Create.class, message = "var-no-size")
    private Size size;

    @NotNull(groups = ValidationGroup.Create.class, message = "var-no-color")
    private Color color;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "var-no-stock")
    @Min(value = 0, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "var-stock-invalid")
    private Integer stockQuantity;

    private Boolean active;
}