package kh.com.tostinh.ecommerce.product.dtos;

import kh.com.tostinh.ecommerce.product.entity.OptionType;

public record OptionTypeResponse(Long id, String code, String nameEn, String nameKh) {

    public static OptionTypeResponse from(OptionType type) {
        return new OptionTypeResponse(type.getId(), type.getCode(), type.getNameEn(), type.getNameKh());
    }
}
