package kh.com.tostinh.ecommerce.fulfillment;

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
        assertThat(repositories).hasSize(4);
        for (JpaRepository<?, ?> repository : repositories) {
            assertThat(repository.findAll(PageRequest.of(0, 5)).getContent()).isEmpty();
        }
    }

    @Test
    void jpaAssociationsStayWithinThisService() {
        for (var entity : entityManager.getMetamodel().getEntities()) {
            for (var attribute : entity.getAttributes()) {
                if (attribute.isAssociation()) {
                    assertThat(attribute.getJavaType().getPackageName()).startsWith("kh.com.tostinh.ecommerce.fulfillment.entity");
                }
            }
        }
    }

    @Autowired kh.com.tostinh.ecommerce.fulfillment.repository.ShipmentRepository shipments;

    @Test
    void shipmentUsesRemoteOrderAndWarehouseIdsWithoutCrossDatabaseJoins() {
        jdbc.update("insert into shipments(order_id,warehouse_id,status,version) values (100,200,'packed',0)");
        assertThat(shipments.findByOrderId(100L,PageRequest.of(0,10))).hasSize(1);
    }

    @Test
    void deliveryCannotPrecedeDispatch() {
        assertThatThrownBy(() -> jdbc.update("insert into shipments(order_id,warehouse_id,status,delivered_at,version) values (100,200,'delivered',CURRENT_TIMESTAMP,0)"))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
