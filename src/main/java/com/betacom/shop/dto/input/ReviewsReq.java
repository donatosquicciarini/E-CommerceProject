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
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ReviewsReq {

	@NotNull(groups = {ValidationGroup.Update.class}, message = "rev-no-id")
	private Integer id;

	@NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Create.class}, message = "rev-no-rating")
	@Min(value = 1, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "rev-rating-invalid")
	@Max(value = 5, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "rev-rating-invalid")
	private Integer rating;

	@Size(max = 1000, groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "rev-comment-too-long")
	private String comment;

	@NotNull(groups = {ValidationGroup.Create.class}, message = "rev-no-user")
	private Integer userId;

	@NotNull(groups = {ValidationGroup.Create.class}, message = "rev-no-prod")
	private Integer productId;
}
