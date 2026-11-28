package com.github.pigeon;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProductionDatabaseUrlTest {

    @SpringBootConfiguration
    static class MinimalApplication {
    }

    @Test
    void prefixesRailwayUrlWithJdbc() {
        try (ConfigurableApplicationContext context = run(
                "DATABASE_URL=postgresql://user:pass@host:5432/pillstack")) {
            assertThat(context.getEnvironment().getProperty("spring.datasource.url"))
                    .isEqualTo("jdbc:postgresql://user:pass@host:5432/pillstack");
        }
    }

    @Test
    void keepsExplicitJdbcUrl() {
        try (ConfigurableApplicationContext context = run(
                "DATABASE_URL=postgresql://user:pass@host:5432/pillstack",
                "DATABASE_JDBC_URL=jdbc:postgresql://other:5432/explicit")) {
            assertThat(context.getEnvironment().getProperty("spring.datasource.url"))
                    .isEqualTo("jdbc:postgresql://other:5432/explicit");
        }
    }

    private ConfigurableApplicationContext run(String... properties) {
        List<String> all = new ArrayList<>(List.of(
                "spring.profiles.active=prod",
                "PILLSTACK_BASE_URL=http://localhost",
                "SENDGRID_API_KEY=SG.dummy",
                "SENDGRID_FROM_EMAIL=test@example.com"
        ));
        all.addAll(List.of(properties));
        return new SpringApplicationBuilder(MinimalApplication.class)
                .web(WebApplicationType.NONE)
                .properties(all.toArray(String[]::new))
                .run();
    }
}
