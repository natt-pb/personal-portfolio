package com.nathaniel.portfolio;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.Location;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestDatabase
class PostgreSqlConnectivityTest {
    @Test
    void connectsToLocalTestDatabase(@Autowired JdbcTemplate jdbc) {
        assertThat(jdbc.queryForObject("select current_database()", String.class)).isEqualTo("portfolio_test");
        assertThat(jdbc.queryForObject("select current_user", String.class)).isEqualTo("portfolio_test_user");
        assertThat(jdbc.queryForObject("select 1", Integer.class)).isEqualTo(1);
    }

    @Test
    void flywayUsesTheTestDatabaseWithSafeguards(@Autowired Flyway flyway) {
        var configuration = flyway.getConfiguration();
        assertThat(configuration.isCleanDisabled()).isTrue();
        assertThat(configuration.isBaselineOnMigrate()).isFalse();
        assertThat(configuration.getLocations()).extracting(Location::getDescriptor)
                .containsExactly("classpath:db/migration");
        var jdbc = new JdbcTemplate(configuration.getDataSource());
        assertThat(jdbc.queryForObject("select current_database()", String.class)).isEqualTo("portfolio_test");
        assertThat(jdbc.queryForObject("select current_user", String.class)).isEqualTo("portfolio_test_user");
    }
}
