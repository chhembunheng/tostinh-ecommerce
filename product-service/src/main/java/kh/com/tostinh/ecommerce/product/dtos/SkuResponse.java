package kh.com.tostinh.ecommerce.product.dtos;

import java.util.List;

public record SkuResponse(
    Long id, Long productId, String skuCode, boolean defaultSku, boolean active,
    String barcode, List<SkuOptionSelection> options
) {}
