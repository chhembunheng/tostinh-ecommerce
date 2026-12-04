package kh.com.tostinh.ecommerce.product.controller;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kh.com.tostinh.ecommerce.product.dtos.ProductCategoryRequest;
import kh.com.tostinh.ecommerce.product.service.ProductCategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products/{productId}/categories")
public class ProductCategoryController {

    private final ProductCategoryService service;

    public ProductCategoryController(ProductCategoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<Long> list(@PathVariable @Positive Long productId) {
        return service.list(productId);
    }

    @PutMapping
    public List<Long> replace(@PathVariable @Positive Long productId, @Valid @RequestBody ProductCategoryRequest request) {
        return service.replace(productId, request.categoryIds());
    }
}
