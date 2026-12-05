package kh.com.tostinh.ecommerce.cart;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PersistenceModelTest {
    @Autowired jakarta.persistence.EntityManager entityManager;
    @Autowired JdbcTemplate jdbc;
    @Autowired List<JpaRepository<?, ?>> repositories;

    @Test
    void flywayMigratesAndHibernateValidatesServiceOwnedSchema() {
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where success", Long.class)).isPositive();
        assertThat(repositories).hasSize(2);
        for (JpaRepository<?, ?> repository : repositories) {
            assertThat(repository.findAll(PageRequest.of(0, 5)).getContent()).isEmpty();
        }
    }

    @Test
    void jpaAssociationsStayWithinThisService() {
        for (var entity : entityManager.getMetamodel().getEntities()) {
            for (var attribute : entity.getAttributes()) {
                if (attribute.isAssociation()) {
                    assertThat(attribute.getJavaType().getPackageName()).startsWith("kh.com.tostinh.ecommerce.cart.entity");
                }
            }
        }
    }

    @Test
    void cartMustHaveExactlyOneOwner() {
        assertThatThrownBy(() -> jdbc.update("insert into carts(currency,status,expires_at,version) values ('USD','open',CURRENT_TIMESTAMP + interval '1 hour',0)"))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void customerCanHaveOnlyOneOpenCartPerCurrency() {
        jdbc.update("insert into carts(customer_id,currency,status,expires_at,version) values (1,'USD','open',CURRENT_TIMESTAMP + interval '1 hour',0)");
        assertThatThrownBy(() -> jdbc.update("insert into carts(customer_id,currency,status,expires_at,version) values (1,'USD','open',CURRENT_TIMESTAMP + interval '1 hour',0)"))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
