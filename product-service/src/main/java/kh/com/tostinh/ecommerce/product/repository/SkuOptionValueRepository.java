package kh.com.tostinh.ecommerce.product.repository;

import java.util.Collection;
import java.util.List;

import kh.com.tostinh.ecommerce.product.entity.SkuOptionValue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkuOptionValueRepository extends JpaRepository<SkuOptionValue, SkuOptionValue.Key> {

    List<SkuOptionValue> findAllById_SkuIdOrderById_OptionTypeId(Long skuId);

    List<SkuOptionValue> findAllById_SkuIdInOrderById_OptionTypeId(Collection<Long> skuIds);
}
