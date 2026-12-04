package kh.com.tostinh.ecommerce.product.dtos;

import kh.com.tostinh.ecommerce.product.entity.Category;

public record CategoryResponse(Long id, Long parentId, String slug, String nameEn, String nameKh, int sortOrder) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getParentId(), category.getSlug(),
            category.getNameEn(), category.getNameKh(), category.getSortOrder());
    }
}
