package kh.com.tostinh.ecommerce.engagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.engagement.entity.WishlistItem;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, WishlistItem.Key> {
    Page<WishlistItem> findById_CustomerId(Long customerId, Pageable pageable);
}
