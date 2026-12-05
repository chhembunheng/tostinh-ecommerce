package kh.com.tostinh.ecommerce.payment.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.payment.entity.ProviderEvent;

public interface ProviderEventRepository extends JpaRepository<ProviderEvent, ProviderEvent.Key> {
    Page<ProviderEvent> findByProcessedAtIsNull(Pageable pageable);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from ProviderEvent record where record.id = :id")
    Optional<ProviderEvent> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") ProviderEvent.Key id);
}
