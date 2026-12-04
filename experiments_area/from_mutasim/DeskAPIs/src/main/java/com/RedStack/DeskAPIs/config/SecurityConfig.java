package com.RedStack.DeskAPIs.config;

import com.RedStack.DeskAPIs.security.ApiUserStore;
import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ApiUserStore apiUsers(PasswordEncoder encoder) {
        return new ApiUserStore(encoder);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable());

        http.formLogin(form -> form.disable());

        http.sessionManagement(session ->
                session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS));

        http.authorizeHttpRequests(requests -> requests

                .dispatcherTypeMatchers(DispatcherType.ERROR)
                .permitAll()

                // Customers can only access their own profile.
                .requestMatchers(
                        HttpMethod.GET, "/customers/profile")
                .hasRole("CUSTOMER")

                // Customer management is restricted to the admin.
                .requestMatchers("/customers", "/customers/**")
                .hasRole("ADMIN")

                // Admin and maintainer can read feedback.
                .requestMatchers(
                        HttpMethod.GET, "/feedbacks", "/feedbacks/**")
                .hasAnyRole("ADMIN", "MAINTAINER")

                // Admin and customers can submit feedback.
                .requestMatchers(HttpMethod.POST, "/feedbacks")
                .hasAnyRole("ADMIN", "CUSTOMER")

                // Remaining feedback management belongs to the admin.
                .requestMatchers("/feedbacks", "/feedbacks/**")
                .hasRole("ADMIN")

                .anyRequest().denyAll());

        http.httpBasic(Customizer.withDefaults());

        return http.build();
    }
}