package kh.com.tostinh.ecommerce.product.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class TaxClassRepository {

    private final JdbcClient jdbcClient;

    public TaxClassRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public boolean existsById(Long taxClassId) {
        return jdbcClient.sql("select exists (select 1 from tax_classes where id = :taxClassId)")
            .param("taxClassId", taxClassId)
            .query(Boolean.class)
            .single();
    }
}
