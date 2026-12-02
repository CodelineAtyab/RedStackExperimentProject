package org.example.config;

import org.example.security.AppUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // turns on @PreAuthorize on the controllers
public class SecurityConfig {

    // BCrypt turns a password into an encoded text that cannot be turned back into the password
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // The four users (admin, maintainer, customer1, customer2) live in AppUserDetailsService
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        return new AppUserDetailsService(encoder);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // HTTP Basic: the client sends "Authorization: Basic ..." on every request
                .httpBasic(Customizer.withDefaults())
                // No session and no cookie: every request must carry its own credentials
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // CSRF protection would refuse every POST/PUT/DELETE without a token (403).
                // Postman sends no token, so it is switched off for this practice API.
                .csrf(csrf -> csrf.disable())
                // Here: everyone must be logged in (no credentials = 401).
                // WHICH role may call WHICH method is decided by @PreAuthorize in the controllers (wrong role = 403).
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
        return http.build();
    }
}