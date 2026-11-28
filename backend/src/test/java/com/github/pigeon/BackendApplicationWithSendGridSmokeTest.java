package com.github.pigeon;

import info.adamdziedzic.pillstack.domain.port.out.SendEmailPort;
import info.adamdziedzic.pillstack.infrastructure.adapter.email.SendGridEmailAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = BackendApplication.class,
        properties = {
                "pillstack.sendgrid.api-key=SG.dummy",
                "pillstack.sendgrid.from-email=test@example.com"
        }
)
class BackendApplicationWithSendGridSmokeTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void startsWithExactlyOneEmailAdapter() {
        assertThat(context.getBeansOfType(SendEmailPort.class)).hasSize(1);
        assertThat(context.getBean(SendEmailPort.class)).isInstanceOf(SendGridEmailAdapter.class);
    }
}
