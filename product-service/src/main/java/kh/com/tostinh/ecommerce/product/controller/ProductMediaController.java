package kh.com.tostinh.ecommerce.product.controller;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kh.com.tostinh.ecommerce.product.dtos.ProductMediaRequest;
import kh.com.tostinh.ecommerce.product.dtos.ProductMediaResponse;
import kh.com.tostinh.ecommerce.product.service.ProductMediaService;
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
@RequestMapping("/products/{productId}/media")
public class ProductMediaController {

    private final ProductMediaService service;

    public ProductMediaController(ProductMediaService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductMediaResponse> list(@PathVariable @Positive Long productId) {
        return service.list(productId);
    }

    @PostMapping
    public ResponseEntity<ProductMediaResponse> create(
        @PathVariable @Positive Long productId, @Valid @RequestBody ProductMediaRequest request
    ) {
        ProductMediaResponse media = service.create(productId, request);
        return CatalogResponses.created(media.id(), media);
    }

    @GetMapping("/{mediaId}")
    public ProductMediaResponse get(@PathVariable @Positive Long productId, @PathVariable @Positive Long mediaId) {
        return service.get(productId, mediaId);
    }

    @PutMapping("/{mediaId}")
    public ProductMediaResponse update(
        @PathVariable @Positive Long productId, @PathVariable @Positive Long mediaId,
        @Valid @RequestBody ProductMediaRequest request
    ) {
        return service.update(productId, mediaId, request);
    }

    @DeleteMapping("/{mediaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long productId, @PathVariable @Positive Long mediaId) {
        service.delete(productId, mediaId);
    }
}
