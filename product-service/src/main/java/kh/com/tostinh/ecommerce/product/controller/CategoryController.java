package kh.com.tostinh.ecommerce.product.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import kh.com.tostinh.ecommerce.product.dtos.CatalogPageResponse;
import kh.com.tostinh.ecommerce.product.dtos.CategoryRequest;
import kh.com.tostinh.ecommerce.product.dtos.CategoryResponse;
import kh.com.tostinh.ecommerce.product.service.CategoryService;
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
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    public CatalogPageResponse<CategoryResponse> list(
        @RequestParam(required = false) @Positive Long parentId,
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return CatalogPageResponse.from(service.list(parentId, PageRequest.of(page, size, Sort.by("sortOrder", "id"))));
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse category = service.create(request);
        return CatalogResponses.created(category.id(), category);
    }

    @GetMapping("/{categoryId}")
    public CategoryResponse get(@PathVariable @Positive Long categoryId) {
        return service.get(categoryId);
    }

    @PutMapping("/{categoryId}")
    public CategoryResponse update(@PathVariable @Positive Long categoryId, @Valid @RequestBody CategoryRequest request) {
        return service.update(categoryId, request);
    }

    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long categoryId) {
        service.delete(categoryId);
    }
}
