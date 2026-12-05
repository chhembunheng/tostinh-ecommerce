package kh.com.tostinh.ecommerce.cart.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.cart.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, CartItem.Key> {
    Page<CartItem> findById_CartId(Long cartId, Pageable pageable);
}
