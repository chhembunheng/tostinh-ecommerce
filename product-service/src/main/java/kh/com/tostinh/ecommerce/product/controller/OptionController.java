package kh.com.tostinh.ecommerce.product.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import kh.com.tostinh.ecommerce.product.dtos.CatalogPageResponse;
import kh.com.tostinh.ecommerce.product.dtos.OptionRequest;
import kh.com.tostinh.ecommerce.product.dtos.OptionTypeResponse;
import kh.com.tostinh.ecommerce.product.dtos.OptionValueResponse;
import kh.com.tostinh.ecommerce.product.service.OptionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/option-types")
public class OptionController {

    private final OptionService service;

    public OptionController(OptionService service) {
        this.service = service;
    }

    @GetMapping
    public CatalogPageResponse<OptionTypeResponse> listTypes(
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return CatalogPageResponse.from(service.listTypes(PageRequest.of(page, size, Sort.by("id"))));
    }

    @PostMapping
    public ResponseEntity<OptionTypeResponse> createType(@Valid @RequestBody OptionRequest request) {
        OptionTypeResponse type = service.createType(request);
        return CatalogResponses.created(type.id(), type);
    }

    @GetMapping("/{optionTypeId}")
    public OptionTypeResponse getType(@PathVariable @Positive Long optionTypeId) {
        return service.getType(optionTypeId);
    }

    @PutMapping("/{optionTypeId}")
    public OptionTypeResponse updateType(@PathVariable @Positive Long optionTypeId, @Valid @RequestBody OptionRequest request) {
        return service.updateType(optionTypeId, request);
    }

    @DeleteMapping("/{optionTypeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteType(@PathVariable @Positive Long optionTypeId) {
        service.deleteType(optionTypeId);
    }

    @GetMapping("/{optionTypeId}/values")
    public CatalogPageResponse<OptionValueResponse> listValues(
        @PathVariable @Positive Long optionTypeId,
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return CatalogPageResponse.from(service.listValues(optionTypeId, PageRequest.of(page, size, Sort.by("id"))));
    }

    @PostMapping("/{optionTypeId}/values")
    public ResponseEntity<OptionValueResponse> createValue(
        @PathVariable @Positive Long optionTypeId, @Valid @RequestBody OptionRequest request
    ) {
        OptionValueResponse value = service.createValue(optionTypeId, request);
        return CatalogResponses.created(value.id(), value);
    }

    @GetMapping("/{optionTypeId}/values/{optionValueId}")
    public OptionValueResponse getValue(@PathVariable @Positive Long optionTypeId, @PathVariable @Positive Long optionValueId) {
        return service.getValue(optionTypeId, optionValueId);
    }

    @PutMapping("/{optionTypeId}/values/{optionValueId}")
    public OptionValueResponse updateValue(
        @PathVariable @Positive Long optionTypeId, @PathVariable @Positive Long optionValueId,
        @Valid @RequestBody OptionRequest request
    ) {
        return service.updateValue(optionTypeId, optionValueId, request);
    }

    @DeleteMapping("/{optionTypeId}/values/{optionValueId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteValue(@PathVariable @Positive Long optionTypeId, @PathVariable @Positive Long optionValueId) {
        service.deleteValue(optionTypeId, optionValueId);
    }
}
