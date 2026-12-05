package kh.com.tostinh.ecommerce.payment;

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
                    assertThat(attribute.getJavaType().getPackageName()).startsWith("kh.com.tostinh.ecommerce.payment.entity");
                }
            }
        }
    }

    private Long createAttempt() {
        return jdbc.queryForObject("insert into payment_attempts(order_id,request_key,provider,amount_minor,status,method,version) values (1,?::uuid,'cash',100,'pending','cod',0) returning id",Long.class,java.util.UUID.randomUUID().toString());
    }

    @Test
    void onlyCodAndKhqrMethodsAreAccepted() {
        Long id = createAttempt();
        assertThatThrownBy(() -> jdbc.update("update payment_attempts set method='unknown' where id=?",id))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void repeatedProviderEventCannotBeInsertedTwice() {
        jdbc.update("insert into provider_events(provider,event_key,payload) values ('test','event-1','{}'::jsonb)");
        assertThatThrownBy(() -> jdbc.update("insert into provider_events(provider,event_key,payload) values ('test','event-1','{}'::jsonb)"))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
