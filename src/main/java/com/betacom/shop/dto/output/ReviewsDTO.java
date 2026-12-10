package com.betacom.shop.dto.output;

import java.time.LocalDateTime;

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
public class ReviewsDTO {
    private Integer id;
    private Integer rating;
    private String comment;
    private LocalDateTime reviewDate;
    private Integer userId;
    private String username;
    private Integer productId;
}
