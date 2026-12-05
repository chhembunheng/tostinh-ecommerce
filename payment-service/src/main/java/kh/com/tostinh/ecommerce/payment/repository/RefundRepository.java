package kh.com.tostinh.ecommerce.payment.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.payment.entity.Refund;

public interface RefundRepository extends JpaRepository<Refund, Long> {
    Optional<Refund> findByRequestKey(java.util.UUID requestKey);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from Refund record where record.id = :id")
    Optional<Refund> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
