package kh.com.tostinh.ecommerce.fulfillment.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.fulfillment.entity.Shipment;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    Page<Shipment> findByOrderId(Long orderId, Pageable pageable);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from Shipment record where record.id = :id")
    Optional<Shipment> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
