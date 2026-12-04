package kh.com.tostinh.ecommerce.product.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import kh.com.tostinh.ecommerce.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findAllByStatus(String status, Pageable pageable);

    @Query("""
        select product from Product product
        where (:status is null or product.status = :status)
        and exists (
            select 1 from ProductCategories assignment
            where assignment.id.productId = product.id and assignment.id.categoryId = :categoryId
        )
        """)
    Page<Product> findInCategory(@Param("categoryId") Long categoryId, @Param("status") String status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select product from Product product where product.id = :productId")
    Optional<Product> findByIdForUpdate(@Param("productId") Long productId);
}
