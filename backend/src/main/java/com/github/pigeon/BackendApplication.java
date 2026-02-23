package com.github.pigeon;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.github.pigeon", "info.adamdziedzic.pillstack"})
@EntityScan({"com.github.pigeon", "info.adamdziedzic.pillstack"})
@EnableJpaRepositories({"com.github.pigeon", "info.adamdziedzic.pillstack"})
@EnableScheduling
class BackendApplication {
    static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
