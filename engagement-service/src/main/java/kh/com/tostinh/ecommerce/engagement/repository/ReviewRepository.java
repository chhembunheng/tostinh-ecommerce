package kh.com.tostinh.ecommerce.engagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.engagement.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findByStateAndOrderLineId(String state, Long orderLineId, Pageable pageable);
}
