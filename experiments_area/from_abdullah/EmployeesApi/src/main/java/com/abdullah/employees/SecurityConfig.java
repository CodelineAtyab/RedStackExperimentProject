package com.abdullah.employees;

import com.abdullah.employees.service.CustomerService;
import jakarta.servlet.DispatcherType;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // The localhost-only practice API uses Basic credentials on each request.
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/docs", "/swagger-ui/**",
                                "/v3/api-docs", "/v3/api-docs/swagger-config").permitAll()
                        .requestMatchers(HttpMethod.GET, "/customers/profile").hasRole("CUSTOMER")
                        .requestMatchers("/customers", "/customers/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/feedback", "/feedback/**")
                                .hasAnyRole("ADMIN", "MAINTAINER")
                        .requestMatchers(HttpMethod.HEAD, "/feedback", "/feedback/**")
                                .hasAnyRole("ADMIN", "MAINTAINER")
                        .requestMatchers(HttpMethod.POST, "/feedback").hasAnyRole("ADMIN", "CUSTOMER")
                        .requestMatchers("/feedback", "/feedback/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    ApplicationRunner seedPracticeCustomers(CustomerService customers) {
        return args -> {
            addPracticeCustomer(customers, PracticeUsers.FIRST_CUSTOMER_ID, "Practice Customer One");
            addPracticeCustomer(customers, PracticeUsers.SECOND_CUSTOMER_ID, "Practice Customer Two");
        };
    }

    private void addPracticeCustomer(CustomerService customers, String id, String name) {
        Customer customer = new Customer();
        customer.id = id;
        customer.name = name;
        customers.addCustomer(customer);
    }
}
