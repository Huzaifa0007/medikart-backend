package com.medikart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCartQuantityRequest {

    @NotNull
    private Long cartItemId;

    @NotNull
    @Min(0)
    private Integer quantity;
}