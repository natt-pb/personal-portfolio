package com.nathaniel.portfolio;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;

/** Check the effective connection settings before the pool or Flyway starts. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@ActiveProfiles("test")
@ContextConfiguration(initializers = TestDatabase.Guard.class)
public @interface TestDatabase {
    class Guard implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext context) {
            Environment env = context.getEnvironment();
            verifyTarget(env);
            String password = System.getenv("PORTFOLIO_TEST_DB_PASSWORD");
            if (password == null || password.isBlank()
                    || !password.equals(env.getProperty("spring.datasource.password"))) {
                throw new IllegalStateException(
                        "Tests require PORTFOLIO_TEST_DB_PASSWORD without a datasource password override.");
            }
        }

        static void verifyTarget(Environment env) {
            if (!List.of(env.getActiveProfiles()).equals(List.of("test"))
                    || !"jdbc:postgresql://localhost:5432/portfolio_test".equals(env.getProperty("spring.datasource.url"))
                    || !"portfolio_test_user".equals(env.getProperty("spring.datasource.username"))) {
                throw new IllegalStateException("Tests require the test profile and local portfolio_test database.");
            }

            // A separate Flyway connection or pool override could bypass the primary URL.
            for (String key : List.of("spring.flyway.url", "spring.flyway.user", "spring.flyway.password",
                    "spring.datasource.jndi-name", "spring.datasource.hikari.jdbc-url",
                    "spring.datasource.hikari.username", "spring.datasource.hikari.password",
                    "spring.datasource.hikari.data-source-class-name", "spring.datasource.hikari.data-source-jndi",
                    "spring.jpa.properties.hibernate.connection.url",
                    "spring.jpa.properties.jakarta.persistence.jdbc.url")) {
                if (env.containsProperty(key)) {
                    throw new IllegalStateException("Database override forbidden in tests: " + key);
                }
            }
        }
    }
}
