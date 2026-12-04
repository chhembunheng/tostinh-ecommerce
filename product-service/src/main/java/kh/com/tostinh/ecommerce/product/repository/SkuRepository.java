package kh.com.tostinh.ecommerce.product.repository;

import java.util.List;
import java.util.Optional;

import kh.com.tostinh.ecommerce.product.entity.Sku;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SkuRepository extends JpaRepository<Sku, Long> {

    List<Sku> findAllByProductIdOrderById(Long productId);

    Optional<Sku> findByIdAndProductId(Long id, Long productId);

    boolean existsByIdAndProductId(Long id, Long productId);

    Optional<Sku> findByProductIdAndIsDefaultTrue(Long productId);

    boolean existsByProductIdAndIsDefaultTrueAndActiveTrue(Long productId);
}
