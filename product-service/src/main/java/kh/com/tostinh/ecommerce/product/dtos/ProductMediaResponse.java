package kh.com.tostinh.ecommerce.product.dtos;

import kh.com.tostinh.ecommerce.product.entity.ProductMedia;

public record ProductMediaResponse(
    Long id, Long productId, Long skuId, String objectKey, String altEn, String altKh, int position
) {
    public static ProductMediaResponse from(ProductMedia media) {
        return new ProductMediaResponse(media.getId(), media.getProductId(), media.getSkuId(), media.getObjectKey(),
            media.getAltEn(), media.getAltKh(), media.getPosition());
    }
}
