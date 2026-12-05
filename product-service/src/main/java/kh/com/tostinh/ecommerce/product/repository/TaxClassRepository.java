package kh.com.tostinh.ecommerce.product.repository;

import kh.com.tostinh.ecommerce.product.entity.TaxClassReference;
import org.springframework.data.jpa.repository.JpaRepository;

/** Pricing events/imports update the local reference projection. No cross-service SQL. */
public interface TaxClassRepository extends JpaRepository<TaxClassReference, Long> {
}
