package kh.com.tostinh.ecommerce.inventory.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.inventory.entity.StockLevel;

public interface StockLevelRepository extends JpaRepository<StockLevel, StockLevel.Key> {
    Page<StockLevel> findById_SkuId(Long skuId, Pageable pageable);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from StockLevel record where record.id = :id")
    Optional<StockLevel> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") StockLevel.Key id);
}
