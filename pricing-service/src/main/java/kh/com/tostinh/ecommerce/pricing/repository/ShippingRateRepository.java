package kh.com.tostinh.ecommerce.pricing.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.pricing.entity.ShippingRate;

public interface ShippingRateRepository extends JpaRepository<ShippingRate, ShippingRate.Key> {
    Page<ShippingRate> findById_ZoneId(Long zoneId, Pageable pageable);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from ShippingRate record where record.id = :id")
    Optional<ShippingRate> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") ShippingRate.Key id);
}
