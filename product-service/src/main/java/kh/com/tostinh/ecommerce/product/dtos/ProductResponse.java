package kh.com.tostinh.ecommerce.product.dtos;

import java.time.Instant;

public record ProductResponse(
    Long id,
    String slug,
    String nameEn,
    String nameKh,
    String descriptionEn,
    String descriptionKh,
    Long taxClassId,
    String status,
    Instant createdAt
) {
}
