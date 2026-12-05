package kh.com.tostinh.ecommerce.auth;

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
                    assertThat(attribute.getJavaType().getPackageName()).startsWith("kh.com.tostinh.ecommerce.auth.entity");
                }
            }
        }
    }

    @Autowired kh.com.tostinh.ecommerce.auth.repository.UserAccountRepository accounts;

    @Test
    void credentialsStayInAuthAndEmailsAreNormalized() {
        var account = new kh.com.tostinh.ecommerce.auth.entity.UserAccount();
        account.setPhone("+85512345678");
        account.setEmail(" Shopper@Example.com ");
        account.setPasswordHash("test-only-encoded-placeholder");
        accounts.saveAndFlush(account);
        assertThat(accounts.findByEmailIgnoreCase("SHOPPER@example.com")).get()
            .extracting(kh.com.tostinh.ecommerce.auth.entity.UserAccount::getEmail).isEqualTo("shopper@example.com");
    }

    @Test
    void duplicateLoginPhoneIsRejected() {
        jdbc.update("insert into user_accounts(phone,password_hash,role,status,version) values ('+85512345678','test','CUSTOMER','ACTIVE',0)");
        assertThatThrownBy(() -> jdbc.update("insert into user_accounts(phone,password_hash,role,status,version) values ('+85512345678','test','CUSTOMER','ACTIVE',0)"))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
