package kh.com.tostinh.ecommerce.pricing.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.pricing.entity.ShippingZone;

public interface ShippingZoneRepository extends JpaRepository<ShippingZone, Long> {
    Optional<ShippingZone> findByCodeAndActiveTrue(String code);
}
