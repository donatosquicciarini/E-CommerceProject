package com.betacom.shop.dto.input;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class ReviewsReq {

	   @NotNull(groups = {ValidationGroup.Update.class})
	   private Integer id;

	    @NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "Voto non presente") 
	    @Min(value = 1, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "Il voto minimo è 1")
	    @Max(value = 5, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "Il voto massimo è 5")
	    private Integer rating;

	    @Size(max = 1000, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "Commento troppo lungo (max 1000 caratteri)")
	    private String comment;

	    @NotNull(groups = {ValidationGroup.Create.class},message = "Users id non presente")
	    private Integer userId;
	    
	    @NotNull(groups = {ValidationGroup.Create.class},message = "Product id non presente")
	    private Integer productId;
}
