package kh.com.tostinh.ecommerce.fulfillment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.fulfillment.entity.ShipmentLine;

public interface ShipmentLineRepository extends JpaRepository<ShipmentLine, Long> {
}
