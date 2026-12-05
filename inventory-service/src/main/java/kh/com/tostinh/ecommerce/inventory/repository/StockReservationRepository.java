package kh.com.tostinh.ecommerce.inventory.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.inventory.entity.StockReservation;

public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {
    Page<StockReservation> findByOrderLineId(Long orderLineId, Pageable pageable);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from StockReservation record where record.id = :id")
    Optional<StockReservation> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
