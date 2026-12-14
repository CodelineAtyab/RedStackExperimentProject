package com.reddesk.desk_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())                        // stateless REST API + curl
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html").permitAll() // static UI page
                        .requestMatchers("/docs", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder(); // bcrypt, stored as {bcrypt}...
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("nimda"))
                .roles("ADMIN")                                  // stored as authority "ROLE_ADMIN"
                .build();

        UserDetails cusOne = User.withUsername("mra")
                .password(encoder.encode("arm"))
                .roles("CUSTOMER")                                  // stored as authority "ROLE_ADMIN"
                .build();

        UserDetails cusTwo = User.withUsername("mrb")
                .password(encoder.encode("brm"))
                .roles("CUSTOMER")                                  // stored as authority "ROLE_ADMIN"
                .build();
        return new InMemoryUserDetailsManager(admin, cusOne, cusTwo);
    }
}
