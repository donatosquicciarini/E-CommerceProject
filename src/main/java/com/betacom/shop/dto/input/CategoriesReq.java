package com.betacom.shop.dto.input;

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
public class CategoriesReq {

    @NotNull(groups = {ValidationGroup.Update.class}, message = "Id categoria non presente")
    private Integer id;

    @NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "Nome categoria non presente")
    private String name;
}