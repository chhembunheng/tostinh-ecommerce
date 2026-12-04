package kh.com.tostinh.ecommerce.product.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductUpdateRequest(
    @NotBlank(message = "Slug is required")
    @Size(max = 128, message = "Slug must be at most 128 characters")
    @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*", message = "Use lowercase letters, numbers, and hyphens")
    String slug,

    @NotBlank(message = "English name is required")
    String nameEn,

    @NotBlank(message = "Khmer name is required")
    String nameKh,

    @NotBlank(message = "English description is required")
    String descriptionEn,

    @NotBlank(message = "Khmer description is required")
    String descriptionKh,

    @NotNull(message = "Tax class ID is required")
    @Positive(message = "Tax class ID must be positive")
    Long taxClassId,

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "draft|active|archived", message = "Status must be draft, active, or archived")
    String status
) {}
