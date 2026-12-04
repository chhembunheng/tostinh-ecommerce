package kh.com.tostinh.ecommerce.product.service;

import java.util.HashSet;

import kh.com.tostinh.ecommerce.product.dtos.CategoryRequest;
import kh.com.tostinh.ecommerce.product.dtos.CategoryResponse;
import kh.com.tostinh.ecommerce.product.entity.Category;
import kh.com.tostinh.ecommerce.product.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    public Page<CategoryResponse> list(Long parentId, Pageable pageable) {
        Page<Category> page = parentId == null
            ? categories.findAll(pageable)
            : categories.findAllByParentId(parentId, pageable);
        return page.map(CategoryResponse::from);
    }

    public CategoryResponse get(Long categoryId) {
        return categories.findById(categoryId).map(CategoryResponse::from)
            .orElseThrow(() -> notFound(categoryId));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        requireValidParent(null, request.parentId());
        Category category = new Category();
        apply(category, request);
        return CategoryResponse.from(categories.saveAndFlush(category));
    }

    @Transactional
    public CategoryResponse update(Long categoryId, CategoryRequest request) {
        Category category = lockCategory(categoryId);
        requireValidParent(categoryId, request.parentId());
        apply(category, request);
        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(Long categoryId) {
        categories.delete(lockCategory(categoryId));
    }

    private void requireValidParent(Long categoryId, Long parentId) {
        var visited = new HashSet<Long>();
        if (categoryId != null) {
            visited.add(categoryId);
        }
        // Keep the ancestor links stable until the category write commits.
        while (parentId != null) {
            if (!visited.add(parentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "This parent would create a category cycle.");
            }
            Category parent = categories.findByIdForUpdate(parentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Parent category does not exist."));
            parentId = parent.getParentId();
        }
    }

    private Category lockCategory(Long categoryId) {
        return categories.findByIdForUpdate(categoryId).orElseThrow(() -> notFound(categoryId));
    }

    private ResponseStatusException notFound(Long categoryId) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Category " + categoryId + " does not exist.");
    }

    private void apply(Category category, CategoryRequest request) {
        category.setParentId(request.parentId());
        category.setSlug(request.slug());
        category.setNameEn(request.nameEn());
        category.setNameKh(request.nameKh());
        category.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
    }
}
