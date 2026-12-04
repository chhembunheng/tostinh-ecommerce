package kh.com.tostinh.ecommerce.product.repository;

import java.util.List;
import java.util.Optional;

import kh.com.tostinh.ecommerce.product.entity.ProductMedia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductMediaRepository extends JpaRepository<ProductMedia, Long> {

    List<ProductMedia> findAllByProductIdOrderByPositionAscIdAsc(Long productId);

    Optional<ProductMedia> findByIdAndProductId(Long id, Long productId);
}
