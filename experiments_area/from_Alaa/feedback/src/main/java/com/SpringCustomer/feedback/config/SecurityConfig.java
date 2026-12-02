package com.SpringCustomer.feedback.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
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

        UserDetails admin = new User(
                "admin",
                passwordEncoder.encode("admin123"),
                AuthorityUtils.createAuthorityList("ROLE_ADMIN") //converting the role into list of GrantedAuthority objects
        );
        UserDetails customerOne = new User(
                "customer1",
                passwordEncoder.encode("customer123"),
                AuthorityUtils.createAuthorityList("ROLE_CUSTOMER")
        );
        UserDetails customerTwo = new User(
                "customer2",
                passwordEncoder.encode("customer456"),
                AuthorityUtils.createAuthorityList("ROLE_CUSTOMER")
        );
        UserDetails maintainer = new User(
                "maintainer",
                passwordEncoder.encode("maintainer123"),
                AuthorityUtils.createAuthorityList("ROLE_MAINTAINER")
        );


        return new InMemoryUserDetailsManager(admin, customerOne, customerTwo, maintainer);
    }

    // Hash the passwords
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}