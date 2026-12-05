package kh.com.tostinh.ecommerce.pricing.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.pricing.entity.ShippingZoneArea;

public interface ShippingZoneAreaRepository extends JpaRepository<ShippingZoneArea, Long> {
    Optional<ShippingZoneArea> findByAreaCode(String areaCode);
}
