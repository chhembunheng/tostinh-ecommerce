package kh.com.tostinh.ecommerce.product.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import kh.com.tostinh.ecommerce.product.dtos.ProductCreateRequest;
import kh.com.tostinh.ecommerce.product.dtos.ProductPageResponse;
import kh.com.tostinh.ecommerce.product.dtos.ProductResponse;
import kh.com.tostinh.ecommerce.product.dtos.ProductStatusRequest;
import kh.com.tostinh.ecommerce.product.dtos.ProductUpdateRequest;
import kh.com.tostinh.ecommerce.product.service.ProductService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductCreateRequest request) {
        ProductResponse product = productService.createProduct(request);
        return CatalogResponses.created(product.id(), product);
    }

    @GetMapping
    public ProductPageResponse list(
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
        @RequestParam(required = false) @Pattern(regexp = "draft|active|archived") String status,
        @RequestParam(required = false) @Positive Long categoryId
    ) {
        return ProductPageResponse.from(productService.getAllProducts(
            PageRequest.of(page, size, Sort.by("id")), status, categoryId
        ));
    }

    @GetMapping("/{productId}")
    public ProductResponse get(@PathVariable @Positive Long productId) {
        return productService.getProductById(productId);
    }

    @PutMapping("/{productId}")
    public ProductResponse update(
        @PathVariable @Positive Long productId, @Valid @RequestBody ProductUpdateRequest request
    ) {
        return productService.updateProduct(productId, request);
    }

    @PatchMapping("/{productId}/status")
    public ProductResponse updateStatus(
        @PathVariable @Positive Long productId, @Valid @RequestBody ProductStatusRequest request
    ) {
        return productService.updateProductStatus(productId, request.status());
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable @Positive Long productId) {
        productService.deleteProduct(productId);
    }
}
