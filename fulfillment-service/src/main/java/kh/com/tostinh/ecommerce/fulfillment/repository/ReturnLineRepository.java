package kh.com.tostinh.ecommerce.fulfillment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.fulfillment.entity.ReturnLine;

public interface ReturnLineRepository extends JpaRepository<ReturnLine, Long> {
}
