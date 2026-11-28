package com.github.pigeon;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = BackendApplication.class,
        properties = {
                "DATABASE_URL=jdbc:h2:mem:spa;DB_CLOSE_DELAY=-1",
                "DATABASE_USERNAME=sa",
                "PILLSTACK_BASE_URL=http://localhost:8080",
                "SENDGRID_API_KEY=SG.dummy",
                "SENDGRID_FROM_EMAIL=test@example.com",
                "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
        }
)
@ActiveProfiles("prod")
@AutoConfigureMockMvc
class SpaRoutingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void servesLoginDeepLink() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void servesSlotAndAuditDeepLinks() throws Exception {
        mockMvc.perform(get("/slot/morning")).andExpect(forwardedUrl("/index.html"));
        mockMvc.perform(get("/audit-log")).andExpect(forwardedUrl("/index.html"));
        mockMvc.perform(get("/auth/verify?token=abc")).andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void doesNotExposeApiToUnauthenticatedUsers() throws Exception {
        mockMvc.perform(get("/api/medications")).andExpect(status().isForbidden());
    }
}
