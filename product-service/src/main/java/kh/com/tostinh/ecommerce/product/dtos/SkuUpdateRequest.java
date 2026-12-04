package kh.com.tostinh.ecommerce.product.dtos;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SkuUpdateRequest(
    @NotBlank(message = "SKU code is required") String skuCode,
    String barcode,
    @NotNull Boolean defaultSku,
    @NotNull Boolean active,
    @NotNull List<@NotNull @Valid SkuOptionSelection> options
) {}
