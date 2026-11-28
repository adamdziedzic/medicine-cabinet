package com.github.pigeon;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = BackendApplication.class)
class BackendApplicationSmokeTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void applicationStartsWithSchemaValidation() {
        assertThat(context).isNotNull();
    }
}
