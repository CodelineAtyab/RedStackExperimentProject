package com.example.employee_api.config;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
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

        return new InMemoryUserDetailsManager(admin, maintainer, customer1, customer2);
    }

    @Bean
    public Map<String, String> customerIdsByUsername() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable);
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.authorizeHttpRequests(authorize -> authorize.requestMatchers(
                        "/docs",
                        "/docs/**",
                        "/swagger-ui/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**")
                .permitAll()
                .requestMatchers(HttpMethod.GET, "/feedback", "/feedbacks", "/feedback/**", "/feedbacks/**")
                .hasAnyRole("ADMIN", "MAINTAINER")
                .requestMatchers(HttpMethod.POST, "/feedback", "/feedbacks")
                .hasAnyRole("ADMIN", "CUSTOMER")
                .requestMatchers(HttpMethod.DELETE, "/feedback/*", "/feedbacks/*")
                .hasRole("ADMIN")
                .anyRequest().authenticated());
        http.httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
