package kh.com.tostinh.ecommerce.payment.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.payment.entity.PaymentAttempt;

public interface PaymentAttemptRepository extends JpaRepository<PaymentAttempt, Long> {
    Optional<PaymentAttempt> findByRequestKey(java.util.UUID requestKey);
    Page<PaymentAttempt> findByOrderId(Long orderId, Pageable pageable);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from PaymentAttempt record where record.id = :id")
    Optional<PaymentAttempt> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
