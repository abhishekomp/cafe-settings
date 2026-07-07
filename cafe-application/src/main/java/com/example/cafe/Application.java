package com.example.cafe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.example.framework", "com.example.cafe"})
@EnableJpaRepositories(basePackages = "com.example.framework") // find SettingsRepository
@EntityScan(basePackages = "com.example.framework")            // find SettingsEntity
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}