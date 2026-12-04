package kh.com.tostinh.ecommerce.product.service;

import kh.com.tostinh.ecommerce.product.dtos.ProductCreateRequest;
import kh.com.tostinh.ecommerce.product.dtos.ProductResponse;
import kh.com.tostinh.ecommerce.product.dtos.ProductUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductResponse createProduct(ProductCreateRequest request);

    ProductResponse getProductById(Long productId);

    Page<ProductResponse> getAllProducts(Pageable pageable, String status, Long categoryId);

    ProductResponse updateProduct(Long productId, ProductUpdateRequest request);

    ProductResponse updateProductStatus(Long productId, String status);

    void deleteProduct(Long productId);
}
