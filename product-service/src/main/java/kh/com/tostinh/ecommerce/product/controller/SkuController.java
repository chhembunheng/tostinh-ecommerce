package kh.com.tostinh.ecommerce.product.controller;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kh.com.tostinh.ecommerce.product.dtos.SkuCreateRequest;
import kh.com.tostinh.ecommerce.product.dtos.SkuResponse;
import kh.com.tostinh.ecommerce.product.dtos.SkuUpdateRequest;
import kh.com.tostinh.ecommerce.product.service.SkuService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products/{productId}/skus")
public class SkuController {

    private final SkuService service;

    public SkuController(SkuService service) {
        this.service = service;
    }

    @GetMapping
    public List<SkuResponse> list(@PathVariable @Positive Long productId) {
        return service.list(productId);
    }

    @PostMapping
    public ResponseEntity<SkuResponse> create(@PathVariable @Positive Long productId, @Valid @RequestBody SkuCreateRequest request) {
        SkuResponse sku = service.create(productId, request);
        return CatalogResponses.created(sku.id(), sku);
    }

    @GetMapping("/{skuId}")
    public SkuResponse get(@PathVariable @Positive Long productId, @PathVariable @Positive Long skuId) {
        return service.get(productId, skuId);
    }

    @PutMapping("/{skuId}")
    public SkuResponse update(
        @PathVariable @Positive Long productId, @PathVariable @Positive Long skuId,
        @Valid @RequestBody SkuUpdateRequest request
    ) {
        return service.update(productId, skuId, request);
    }

    @DeleteMapping("/{skuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable @Positive Long productId, @PathVariable @Positive Long skuId) {
        service.deactivate(productId, skuId);
    }
}
