package kh.com.tostinh.ecommerce.product.service;

import kh.com.tostinh.ecommerce.product.entity.Product;
import kh.com.tostinh.ecommerce.product.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CatalogProductAccess {

    private final ProductRepository products;

    public CatalogProductAccess(ProductRepository products) {
        this.products = products;
    }

    public Product require(Long productId) {
        return products.findById(productId).orElseThrow(() -> notFound(productId));
    }

    public Product lock(Long productId) {
        return products.findByIdForUpdate(productId).orElseThrow(() -> notFound(productId));
    }

    private ResponseStatusException notFound(Long productId) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + productId + " does not exist.");
    }
}
