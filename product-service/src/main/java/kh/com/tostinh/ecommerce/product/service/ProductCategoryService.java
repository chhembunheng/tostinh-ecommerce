package kh.com.tostinh.ecommerce.product.service;

import java.util.HashSet;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

import kh.com.tostinh.ecommerce.product.entity.ProductCategories;
import kh.com.tostinh.ecommerce.product.repository.CategoryRepository;
import kh.com.tostinh.ecommerce.product.repository.ProductCategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ProductCategoryService {

    private final CatalogProductAccess products;
    private final CategoryRepository categories;
    private final ProductCategoryRepository assignments;

    public ProductCategoryService(
        CatalogProductAccess products, CategoryRepository categories, ProductCategoryRepository assignments
    ) {
        this.products = products;
        this.categories = categories;
        this.assignments = assignments;
    }

    public List<Long> list(Long productId) {
        products.require(productId);
        return assignments.findAllById_ProductIdOrderById_CategoryId(productId).stream()
            .map(assignment -> assignment.getId().categoryId()).toList();
    }

    @Transactional
    public List<Long> replace(Long productId, List<Long> categoryIds) {
        products.lock(productId);
        var target = new TreeSet<>(categoryIds);
        var found = categories.findAllById(target);
        if (found.size() != target.size()) {
            var missing = new TreeSet<>(target);
            found.forEach(category -> missing.remove(category.getId()));
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Unknown category IDs " + missing + ".");
        }

        var existing = assignments.findAllById_ProductIdOrderById_CategoryId(productId);
        var existingIds = existing.stream().map(assignment -> assignment.getId().categoryId())
            .collect(Collectors.toCollection(HashSet::new));
        assignments.deleteAll(existing.stream().filter(assignment -> !target.contains(assignment.getId().categoryId())).toList());
        assignments.saveAll(target.stream().filter(categoryId -> !existingIds.contains(categoryId)).map(categoryId -> {
            var assignment = new ProductCategories();
            assignment.setId(new ProductCategories.Key(productId, categoryId));
            return assignment;
        }).toList());
        return List.copyOf(target);
    }
}
