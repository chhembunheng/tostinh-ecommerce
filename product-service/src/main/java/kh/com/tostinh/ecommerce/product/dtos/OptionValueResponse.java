package kh.com.tostinh.ecommerce.product.dtos;

import kh.com.tostinh.ecommerce.product.entity.OptionValue;

public record OptionValueResponse(Long id, Long optionTypeId, String code, String nameEn, String nameKh) {

    public static OptionValueResponse from(OptionValue value) {
        return new OptionValueResponse(value.getId(), value.getOptionTypeId(), value.getCode(),
            value.getNameEn(), value.getNameKh());
    }
}
