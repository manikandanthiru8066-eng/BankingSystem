package com.simplebank.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SecurityConfig - configures Spring Security for the app.
 *
 * @Configuration : marks this as a Spring config class that declares beans
 * @EnableWebSecurity : activates Spring Security's web security support
 *
 * We configure TWO things here:
 *   1. BCrypt password encoder - for hashing passwords before saving to DB
 *   2. HTTP security rules - allow all API requests (auth handled manually via login endpoint)
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * BCryptPasswordEncoder bean.
     *
     * @Bean tells Spring: "manage this object as a singleton bean"
     * It can then be @Autowired anywhere in the app.
     *
     * BCrypt is the industry standard for password hashing:
     *   - Each hash is unique even for the same password (salt is built in)
     *   - Deliberately slow (adjustable cost factor) to resist brute force
     *   - One-way: you can verify a password but never reverse the hash
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * SecurityFilterChain bean - defines which HTTP requests require auth.
     *
     * For this project we disable the default form login and allow all API
     * requests through. Authentication is handled by our own /api/bank/login
     * endpoint which verifies the password manually.
     *
     * In a production system you'd add JWT tokens here.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF protection (not needed for stateless REST APIs)
            .csrf(csrf -> csrf.disable())

            // Allow all requests to /api/bank/** without authentication
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/bank/**").permitAll()
                .anyRequest().permitAll()
            )

            // Disable default form-based login page
            .formLogin(form -> form.disable())

            // Disable HTTP Basic Auth popup
            .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
