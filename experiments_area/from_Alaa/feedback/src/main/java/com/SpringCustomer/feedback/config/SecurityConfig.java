package com.SpringCustomer.feedback.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@EnableWebSecurity
@SecurityScheme( //authentication method definition
        name = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic"
)
@OpenAPIDefinition(
        info = @Info(
                title = "Feedback Portal API",
                version = "1.0",
                description = "API for managing customers and feedback"
        ),
        security = @SecurityRequirement(name = "basicAuth")
)
public class SecurityConfig {

    // Configure security rules
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception { //how spring protects endpoints

        http
                // Disable CSRF for local Postman testing
                .csrf(csrf -> csrf.disable())

                // Disable the default login page
                .formLogin(form -> form.disable())

                // Do not use sessions to store authentication
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Configure endpoint permissions
                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers( //Allow public access to Swagger and OpenAPI documentation
                                "/docs",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml"
                        ).permitAll()

                        .requestMatchers(HttpMethod.GET, "/customers/profile")
                        .hasRole("CUSTOMER") // anyone with a customer role has access to the customer profile ony through GET

                        .requestMatchers("/customers", "/customers/**")
                        .hasRole("ADMIN") //an admin can do all CRUD operations on customers

                        .requestMatchers(HttpMethod.GET, "/feedbacks", "/feedbacks/**")
                        .hasAnyRole("ADMIN", "MAINTAINER") //admin and a maintainer can retrieve a feedback

                        .requestMatchers(HttpMethod.POST, "/feedbacks")
                        .hasAnyRole("ADMIN", "CUSTOMER") //admin and a customer can create a feedback

                        .requestMatchers(HttpMethod.DELETE, "/feedbacks", "/feedbacks/**")
                        .hasRole("ADMIN") //admins only can delete a feedback

                        .requestMatchers(HttpMethod.PATCH, "/feedbacks", "/feedbacks/**")
                        .hasRole("ADMIN") //an admin van modify/update a feedback

                        .anyRequest().authenticated()
                )

                // Enable HTTP Basic authentication
                .httpBasic(basic -> {});

        return http.build();
    }

    // Create the 4 users and assign their roles
    @Bean
    public InMemoryUserDetailsManager userDetailsService(PasswordEncoder passwordEncoder) {

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        UserDetails customerOne = User.withUsername("customer1")
                .password(passwordEncoder.encode("customer123"))
                .roles("CUSTOMER")
                .build();

        UserDetails customerTwo = User.withUsername("customer2")
                .password(passwordEncoder.encode("customer456"))
                .roles("CUSTOMER")
                .build();

        UserDetails maintainer = User.withUsername("maintainer")
                .password(passwordEncoder.encode("maintainer123"))
                .roles("MAINTAINER")
                .build();

        return new InMemoryUserDetailsManager(admin, customerOne, customerTwo, maintainer);
    }

    // Hash the passwords
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}