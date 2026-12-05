package kh.com.tostinh.ecommerce.order.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.order.entity.OrderLine;

public interface OrderLineRepository extends JpaRepository<OrderLine, Long> {
    Page<OrderLine> findByOrderId(Long orderId, Pageable pageable);
}
