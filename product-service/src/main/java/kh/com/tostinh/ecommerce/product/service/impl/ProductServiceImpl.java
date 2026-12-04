package kh.com.tostinh.ecommerce.product.service.impl;

import kh.com.tostinh.ecommerce.product.dtos.ProductCreateRequest;
import kh.com.tostinh.ecommerce.product.dtos.ProductResponse;
import kh.com.tostinh.ecommerce.product.dtos.ProductUpdateRequest;
import kh.com.tostinh.ecommerce.product.entity.Product;
import kh.com.tostinh.ecommerce.product.mapper.ProductMapper;
import kh.com.tostinh.ecommerce.product.repository.ProductRepository;
import kh.com.tostinh.ecommerce.product.repository.SkuRepository;
import kh.com.tostinh.ecommerce.product.repository.TaxClassRepository;
import kh.com.tostinh.ecommerce.product.service.CatalogProductAccess;
import kh.com.tostinh.ecommerce.product.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private static final String ACTIVE = "active";
    private static final String ARCHIVED = "archived";

    private final ProductRepository productRepository;
    private final TaxClassRepository taxClassRepository;
    private final SkuRepository skuRepository;
    private final ProductMapper productMapper;
    private final CatalogProductAccess access;

    public ProductServiceImpl(
        ProductRepository productRepository,
        TaxClassRepository taxClassRepository,
        SkuRepository skuRepository,
        ProductMapper productMapper,
        CatalogProductAccess access
    ) {
        this.productRepository = productRepository;
        this.taxClassRepository = taxClassRepository;
        this.skuRepository = skuRepository;
        this.productMapper = productMapper;
        this.access = access;
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductCreateRequest request) {
        requireTaxClass(request.taxClassId());
        requirePublishable(null, request.status());
        Product product = productMapper.toEntity(request);
        return productMapper.toResponse(productRepository.saveAndFlush(product));
    }

    @Override
    public ProductResponse getProductById(Long productId) {
        return productMapper.toResponse(access.require(productId));
    }

    @Override
    public Page<ProductResponse> getAllProducts(Pageable pageable, String status, Long categoryId) {
        if (categoryId != null) {
            return productRepository.findInCategory(categoryId, status, pageable).map(productMapper::toResponse);
        }
        Page<Product> products = status == null
            ? productRepository.findAll(pageable)
            : productRepository.findAllByStatus(status, pageable);
        return products.map(productMapper::toResponse);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductUpdateRequest request) {
        Product product = access.lock(productId);
        requireTaxClass(request.taxClassId());
        requirePublishable(productId, request.status());
        productMapper.updateEntityFromDto(request, product);
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProductStatus(Long productId, String status) {
        Product product = access.lock(productId);
        requirePublishable(productId, status);
        product.setStatus(status);
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId) {
        access.lock(productId).setStatus(ARCHIVED);
    }

    private void requireTaxClass(Long taxClassId) {
        if (!taxClassRepository.existsById(taxClassId)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Tax class " + taxClassId + " does not exist.");
        }
    }

    private void requirePublishable(Long productId, String status) {
        if (ACTIVE.equals(status)
            && (productId == null || !skuRepository.existsByProductIdAndIsDefaultTrueAndActiveTrue(productId))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Add an active default SKU before publishing this product.");
        }
    }
}
