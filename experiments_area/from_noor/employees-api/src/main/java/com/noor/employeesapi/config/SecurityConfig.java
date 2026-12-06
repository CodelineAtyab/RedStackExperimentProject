package com.noor.employeesapi.config;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.Customizer;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.config.http.SessionCreationPolicy;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InMemoryUserDetailsManager userDetailsService(PasswordEncoder encoder) {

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

        return new InMemoryUserDetailsManager(admin, maintainer, customer1, customer2);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable());

        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/docs", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/customers/profile").hasRole("CUSTOMER")
                .requestMatchers("/customers", "/customers/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/feedback", "/feedback/**").hasAnyRole("ADMIN", "MAINTAINER")
                .requestMatchers(HttpMethod.POST, "/feedback").hasAnyRole("ADMIN", "CUSTOMER")
                .requestMatchers(HttpMethod.DELETE, "/feedback", "/feedback/**").hasRole("ADMIN")
                .anyRequest().authenticated()
        );

        http.httpBasic(Customizer.withDefaults());

        return http.build();
    }
}