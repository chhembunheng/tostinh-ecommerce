package kh.com.tostinh.ecommerce.product.dtos;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductCategoryRequest(@NotNull List<@NotNull @Positive Long> categoryIds) {}
