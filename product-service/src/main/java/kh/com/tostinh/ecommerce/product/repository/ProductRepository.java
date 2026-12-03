package kh.com.tostinh.ecommerce.product.repository;
import kh.com.tostinh.ecommerce.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {}
