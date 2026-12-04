package kh.com.tostinh.ecommerce.product.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import kh.com.tostinh.ecommerce.product.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Page<Category> findAllByParentId(Long parentId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select category from Category category where category.id = :categoryId")
    Optional<Category> findByIdForUpdate(@Param("categoryId") Long categoryId);
}
