package com.nathaniel.portfolio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class TestDatabaseGuardTest {
    private final MockEnvironment env = new MockEnvironment()
            .withProperty("spring.datasource.url", "jdbc:postgresql://localhost:5432/portfolio_test")
            .withProperty("spring.datasource.username", "portfolio_test_user");

    @Test
    void acceptsOnlyTheTestProfile() {
        env.setActiveProfiles("test");
        TestDatabase.Guard.verifyTarget(env);
        env.setActiveProfiles("test", "dev");
        assertThatIllegalStateException().isThrownBy(() -> TestDatabase.Guard.verifyTarget(env));
    }

    @ParameterizedTest
    @CsvSource({
            "spring.datasource.url, jdbc:postgresql://localhost:5432/portfolio_dev",
            "spring.datasource.url, jdbc:postgresql://production.example:5432/portfolio_test",
            "spring.datasource.username, portfolio_app",
            "spring.flyway.url, jdbc:postgresql://localhost:5432/portfolio_dev",
            "spring.datasource.hikari.jdbc-url, jdbc:postgresql://localhost:5432/portfolio_dev"
    })
    void refusesConnectionOverrides(String key, String value) {
        env.setActiveProfiles("test");
        env.setProperty(key, value);
        assertThatIllegalStateException().isThrownBy(() -> TestDatabase.Guard.verifyTarget(env));
    }
}
