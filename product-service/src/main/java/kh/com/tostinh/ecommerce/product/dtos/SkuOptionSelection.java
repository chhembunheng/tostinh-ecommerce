package kh.com.tostinh.ecommerce.product.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SkuOptionSelection(@NotNull @Positive Long optionTypeId, @NotNull @Positive Long optionValueId) {}
