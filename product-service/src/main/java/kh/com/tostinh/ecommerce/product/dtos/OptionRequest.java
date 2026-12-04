package kh.com.tostinh.ecommerce.product.dtos;

import jakarta.validation.constraints.NotBlank;

public record OptionRequest(@NotBlank String code, @NotBlank String nameEn, @NotBlank String nameKh) {}
