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

    @NotNull(groups = {ValidationGroup.Update.class}, message = "cat-no-id")
    private Integer id;

    @NotBlank(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "cat-no-name")
    private String name;
}
