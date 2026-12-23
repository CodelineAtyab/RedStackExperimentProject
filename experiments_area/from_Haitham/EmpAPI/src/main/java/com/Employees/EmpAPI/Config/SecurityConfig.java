package com.Employees.EmpAPI.Config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Map;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public UserDetailsService userDetailsService() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();

        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        UserDetails customer = User.withUsername("customer1")
                .password(encoder.encode("customer123"))
                .roles("CUSTOMER")
                .build();
        UserDetails customer2 = User.withUsername("customer2")
                .password(encoder.encode("customer456"))
                .roles("CUSTOMER")
                .build();
        UserDetails maintainer = User.withUsername("maintainer")
                .password(encoder.encode("maintainer123"))
                .roles("MAINTAINER")
                .build();

        return new InMemoryUserDetailsManager(admin, customer,customer2, maintainer);
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable()).authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/feedback/**","/feedback")
                .hasAnyRole("ADMIN", "MAINTAINER")
                .requestMatchers(HttpMethod.POST, "/feedback/**","/feedback")
                .hasAnyRole("ADMIN", "CUSTOMER")
                .requestMatchers("/docs", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                .requestMatchers(HttpMethod.DELETE, "/feedback/**")
                .hasRole("ADMIN")
                .requestMatchers("/me", "/gmail/**")
                .hasAuthority("OIDC_USER")
                .anyRequest().authenticated()

        ).sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));


        http.httpBasic(Customizer.withDefaults());
        var loginFailure = new SimpleUrlAuthenticationFailureHandler("/login?error");
        http.oauth2Login(login -> login.failureHandler((request, response, failure) -> {
            // Callback parameters and exception messages can contain credentials.
            String code = "other";
            if (failure instanceof OAuth2AuthenticationException oauth) {
                String error = oauth.getError().getErrorCode();
                code = switch (error) {
                    case "invalid_client", "invalid_grant", "invalid_token_response", "invalid_request",
                         "invalid_scope", "access_denied", "invalid_state_parameter", "invalid_redirect_uri",
                         "authorization_request_not_found", "invalid_id_token", "invalid_nonce",
                         "invalid_user_info_response", "server_error", "temporarily_unavailable" -> error;
                    default -> "other";
                };
            }
            Throwable cause = failure;
            while (cause.getCause() != null && cause.getCause() != cause) {
                cause = cause.getCause();
            }
            log.warn("Google login failed (code={}, cause={})", code, cause.getClass().getSimpleName());
            loginFailure.onAuthenticationFailure(request, response, failure);
        }));

        return http.build();
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public Map<String, String> profileKeysByUsername() {
        return Map.of(
                "customer1", "C001",
                "customer2", "C002"
        );
    }
}
