package HTTP.AuthRBAC.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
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
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/feedbacks/**")
                        .hasAnyRole("ADMIN", "MAINTAINER")
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/feedbacks/**")
                        .hasAnyRole("ADMIN", "CUSTOMER")
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/feedbacks/**")
                        .hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {

        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        UserDetails customer1 = User.withUsername("customer1")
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

        return new InMemoryUserDetailsManager(
                admin, maintainer, customer1, customer2
        );
    }
}
