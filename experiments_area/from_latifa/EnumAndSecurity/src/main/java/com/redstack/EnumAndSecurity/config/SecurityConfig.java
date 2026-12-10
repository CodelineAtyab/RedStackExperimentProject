package com.redstack.enumandsecurity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Create the two users in memory
    @Bean
    public InMemoryUserDetailsManager userDetailsService() {

        UserDetails admin = User.withUsername("admin")
                .password("{noop}admin123")
                .roles("ADMIN")
                .build();

        UserDetails customer = User.withUsername("customer")
                .password("{noop}customer123")
                .roles("CUSTOMER")
                .build();

        return new InMemoryUserDetailsManager(admin, customer);
    }

    // Set the access rules
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth

                        // Both roles can GET feedback
                        .requestMatchers(
                                HttpMethod.GET,
                                "/feedbacks",
                                "/feedbacks/**"
                        ).hasAnyRole("ADMIN", "CUSTOMER")

                        // Both roles can POST feedback
                        .requestMatchers(
                                HttpMethod.POST,
                                "/feedbacks"
                        ).hasAnyRole("ADMIN", "CUSTOMER")

                        // Only ADMIN can delete feedback
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/feedbacks",
                                "/feedbacks/**"
                        ).hasRole("ADMIN")

                        // Other requests require login
                        .anyRequest().authenticated()
                )

                // Use HTTP Basic authentication
                .httpBasic(Customizer.withDefaults())

                // Use HTTP Basic, not the browser login form
                .formLogin(form -> form.disable());

        return http.build();
    }
}