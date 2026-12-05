package kh.com.tostinh.ecommerce.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.inventory.entity.StockTransfer;

public interface StockTransferRepository extends JpaRepository<StockTransfer, Long> {
}
