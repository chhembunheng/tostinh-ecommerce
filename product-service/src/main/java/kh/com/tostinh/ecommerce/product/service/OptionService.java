package kh.com.tostinh.ecommerce.product.service;

import kh.com.tostinh.ecommerce.product.dtos.OptionRequest;
import kh.com.tostinh.ecommerce.product.dtos.OptionTypeResponse;
import kh.com.tostinh.ecommerce.product.dtos.OptionValueResponse;
import kh.com.tostinh.ecommerce.product.entity.OptionType;
import kh.com.tostinh.ecommerce.product.entity.OptionValue;
import kh.com.tostinh.ecommerce.product.repository.OptionTypeRepository;
import kh.com.tostinh.ecommerce.product.repository.OptionValueRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class OptionService {

    private final OptionTypeRepository types;
    private final OptionValueRepository values;

    public OptionService(OptionTypeRepository types, OptionValueRepository values) {
        this.types = types;
        this.values = values;
    }

    public Page<OptionTypeResponse> listTypes(Pageable pageable) {
        return types.findAll(pageable).map(OptionTypeResponse::from);
    }

    public OptionTypeResponse getType(Long optionTypeId) {
        return OptionTypeResponse.from(requireType(optionTypeId));
    }

    @Transactional
    public OptionTypeResponse createType(OptionRequest request) {
        OptionType type = new OptionType();
        applyType(type, request);
        return OptionTypeResponse.from(types.saveAndFlush(type));
    }

    @Transactional
    public OptionTypeResponse updateType(Long optionTypeId, OptionRequest request) {
        OptionType type = requireType(optionTypeId);
        applyType(type, request);
        return OptionTypeResponse.from(type);
    }

    @Transactional
    public void deleteType(Long optionTypeId) {
        types.delete(requireType(optionTypeId));
    }

    public Page<OptionValueResponse> listValues(Long optionTypeId, Pageable pageable) {
        requireType(optionTypeId);
        return values.findAllByOptionTypeId(optionTypeId, pageable).map(OptionValueResponse::from);
    }

    public OptionValueResponse getValue(Long optionTypeId, Long optionValueId) {
        return OptionValueResponse.from(requireValue(optionTypeId, optionValueId));
    }

    @Transactional
    public OptionValueResponse createValue(Long optionTypeId, OptionRequest request) {
        requireType(optionTypeId);
        OptionValue value = new OptionValue();
        value.setOptionTypeId(optionTypeId);
        applyValue(value, request);
        return OptionValueResponse.from(values.saveAndFlush(value));
    }

    @Transactional
    public OptionValueResponse updateValue(Long optionTypeId, Long optionValueId, OptionRequest request) {
        OptionValue value = requireValue(optionTypeId, optionValueId);
        applyValue(value, request);
        return OptionValueResponse.from(value);
    }

    @Transactional
    public void deleteValue(Long optionTypeId, Long optionValueId) {
        values.delete(requireValue(optionTypeId, optionValueId));
    }

    private OptionType requireType(Long optionTypeId) {
        return types.findById(optionTypeId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Option type " + optionTypeId + " does not exist."));
    }

    private OptionValue requireValue(Long optionTypeId, Long optionValueId) {
        return values.findByIdAndOptionTypeId(optionValueId, optionTypeId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Option value " + optionValueId + " does not exist for this option type."));
    }

    private void applyType(OptionType type, OptionRequest request) {
        type.setCode(request.code());
        type.setNameEn(request.nameEn());
        type.setNameKh(request.nameKh());
    }

    private void applyValue(OptionValue value, OptionRequest request) {
        value.setCode(request.code());
        value.setNameEn(request.nameEn());
        value.setNameKh(request.nameKh());
    }
}
