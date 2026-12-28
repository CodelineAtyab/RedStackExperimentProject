package com.example.authentication_demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        UserDetails maintainer = User.withUsername("maintainer")
                .password(passwordEncoder.encode("maintainer123"))
                .roles("MAINTAINER")
                .build();

        UserDetails customer1 = User.withUsername("customer1")
                .password(passwordEncoder.encode("customer123"))
                .roles("CUSTOMER")
                .build();

        UserDetails customer2 = User.withUsername("customer2")
                .password(passwordEncoder.encode("customer456"))
                .roles("CUSTOMER")
                .build();

        return new InMemoryUserDetailsManager(
                admin, maintainer, customer1, customer2
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // Public Swagger paths
                        .requestMatchers(
                                "/docs",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Existing RBAC rules
                        .requestMatchers(HttpMethod.GET, "/customers/profile").hasRole("CUSTOMER")
                        .requestMatchers("/customers/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/feedbacks/**").hasAnyRole("ADMIN", "MAINTAINER")
                        .requestMatchers(HttpMethod.POST, "/feedbacks").hasAnyRole("ADMIN", "CUSTOMER")
                        .requestMatchers(HttpMethod.DELETE, "/feedbacks/**").hasRole("ADMIN")

                        // Everything else requires login
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults())
                .oauth2Login(Customizer.withDefaults());

        return http.build();
    }
}