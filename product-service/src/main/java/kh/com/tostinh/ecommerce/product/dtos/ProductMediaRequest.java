package kh.com.tostinh.ecommerce.product.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductMediaRequest(
    @Positive Long skuId,
    @NotBlank String objectKey,
    @NotNull String altEn,
    @NotNull String altKh,
    @NotNull @PositiveOrZero Integer position
) {}
