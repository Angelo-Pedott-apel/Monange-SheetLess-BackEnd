package monange.budget.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Main Spring Boot application class.
 * Entry point for the Personal Finance Backend.
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.finance.api",
        "com.finance.application",
        "com.finance.infrastructure",
        "com.finance.domain"
})
@EnableJpaRepositories(basePackages = "com.finance.infrastructure.persistence.jpa")
@EntityScan(basePackages = "com.finance.infrastructure.persistence.entity")
public class FinanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceApplication.class, args);
    }
}