package kh.com.tostinh.ecommerce.payment.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.payment.entity.PaymentOperation;

public interface PaymentOperationRepository extends JpaRepository<PaymentOperation, Long> {
    Optional<PaymentOperation> findByOperationKey(String operationKey);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from PaymentOperation record where record.id = :id")
    Optional<PaymentOperation> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
