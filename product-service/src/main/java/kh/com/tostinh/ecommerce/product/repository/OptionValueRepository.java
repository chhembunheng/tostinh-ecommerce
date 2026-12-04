package kh.com.tostinh.ecommerce.product.repository;

import java.util.Optional;

import kh.com.tostinh.ecommerce.product.entity.OptionValue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OptionValueRepository extends JpaRepository<OptionValue, Long> {

    Page<OptionValue> findAllByOptionTypeId(Long optionTypeId, Pageable pageable);

    Optional<OptionValue> findByIdAndOptionTypeId(Long id, Long optionTypeId);
}
