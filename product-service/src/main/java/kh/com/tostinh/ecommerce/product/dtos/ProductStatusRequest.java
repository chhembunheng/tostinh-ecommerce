package kh.com.tostinh.ecommerce.product.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ProductStatusRequest(
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "draft|active|archived", message = "Status must be draft, active, or archived")
    String status
) {}
