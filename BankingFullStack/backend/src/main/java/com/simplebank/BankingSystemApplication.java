package com.simplebank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * BankingSystemApplication - Entry point for the Spring Boot application.
 *
 * @SpringBootApplication combines:
 *   - @Configuration        : marks this as a Spring config class
 *   - @EnableAutoConfiguration : tells Spring Boot to auto-configure beans
 *   - @ComponentScan        : scans this package and sub-packages for beans
 */
@SpringBootApplication
public class BankingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingSystemApplication.class, args);
        System.out.println("✅ Simple Banking System is running at http://localhost:8080");
    }
}
