package kh.com.tostinh.ecommerce.product.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
    @Positive Long parentId,
    @NotBlank @Size(max = 128) @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*") String slug,
    @NotBlank String nameEn,
    @NotBlank String nameKh,
    @PositiveOrZero Integer sortOrder
) {}
