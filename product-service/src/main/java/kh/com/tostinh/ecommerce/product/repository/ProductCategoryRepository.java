package kh.com.tostinh.ecommerce.product.repository;

import java.util.List;

import kh.com.tostinh.ecommerce.product.entity.ProductCategories;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductCategoryRepository extends JpaRepository<ProductCategories, ProductCategories.Key> {

    List<ProductCategories> findAllById_ProductIdOrderById_CategoryId(Long productId);
}
