package com.redstack.feedbackcrudcustomerlink.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String CUSTOMER = "CUSTOMER";
    private static final String MAINTAINER = "MAINTAINER";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF is disabled for this exercise so Postman can send POST and DELETE with Basic Auth.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/docs",
                                "/docs/**",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml").permitAll()
                        .requestMatchers(HttpMethod.GET, "/feedback").hasAnyRole(ADMIN, MAINTAINER)
                        .requestMatchers(HttpMethod.POST, "/feedback").hasAnyRole(ADMIN, CUSTOMER)
                        .requestMatchers(HttpMethod.DELETE, "/feedback/**").hasRole(ADMIN)
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Training-only credentials. Do not use hardcoded passwords outside this exercise.
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles(ADMIN)
                .build();
        UserDetails maintainer = User.withUsername("maintainer")
                .password(passwordEncoder.encode("maintainer123"))
                .roles(MAINTAINER)
                .build();
        UserDetails customer1 = User.withUsername("customer1")
                .password(passwordEncoder.encode("customer123"))
                .roles(CUSTOMER)
                .build();
        UserDetails customer2 = User.withUsername("customer2")
                .password(passwordEncoder.encode("customer456"))
                .roles(CUSTOMER)
                .build();
        return new InMemoryUserDetailsManager(admin, maintainer, customer1, customer2);
    }
}
