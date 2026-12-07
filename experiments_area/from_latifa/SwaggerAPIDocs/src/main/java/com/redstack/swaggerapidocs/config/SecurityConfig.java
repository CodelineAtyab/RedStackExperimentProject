package com.redstack.swaggerapidocs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InMemoryUserDetailsManager userDetailsService(
            PasswordEncoder encoder) {

        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        UserDetails maintainer = User.withUsername("maintainer")
                .password(encoder.encode("maintainer123"))
                .roles("MAINTAINER")
                .build();

        UserDetails customer1 = User.withUsername("customer1")
                .password(encoder.encode("customer123"))
                .roles("CUSTOMER")
                .build();

        UserDetails customer2 = User.withUsername("customer2")
                .password(encoder.encode("customer456"))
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

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        // Make Swagger and OpenAPI public
                        .requestMatchers(
                                "/docs", //Opens Swagger UI
                                "/swagger-ui/**", //Swagger UI files and resources
                                "/v3/api-docs", //OpenAPI JSON document
                                "/v3/api-docs/**" //Swagger configuration and related docs
                        ).permitAll()

                        // Only CUSTOMER can access the profile
                        .requestMatchers(
                                HttpMethod.GET,
                                "/customers/profile"
                        ).hasRole("CUSTOMER")

                        // Only ADMIN can manage customers
                        .requestMatchers(
                                "/customers",
                                "/customers/**"
                        ).hasRole("ADMIN")

                        // ADMIN and MAINTAINER can read feedback
                        .requestMatchers(
                                HttpMethod.GET,
                                "/feedbacks",
                                "/feedbacks/**"
                        ).hasAnyRole("ADMIN", "MAINTAINER")

                        // ADMIN and CUSTOMER can add feedback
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

                        // Only ADMIN can update feedback
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/feedbacks/**"
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated()
                )

                .httpBasic(Customizer.withDefaults())

                .formLogin(form -> form.disable());

        return http.build();
    }
}