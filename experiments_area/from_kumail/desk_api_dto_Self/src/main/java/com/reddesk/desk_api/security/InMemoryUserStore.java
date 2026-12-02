package com.reddesk.desk_api.security;

import com.reddesk.desk_api.model.AppUser;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class InMemoryUserStore implements UserDetailsService {

    private final Map<String, AppUser> users = new LinkedHashMap<>();

    public InMemoryUserStore(PasswordEncoder passwordEncoder) {
        addUser("admin", passwordEncoder.encode("admin123"), "ADMIN", null);
        addUser("maintainer", passwordEncoder.encode("maintainer123"), "MAINTAINER", null);
        addUser("customer1", passwordEncoder.encode("customer123"), "CUSTOMER", "C001");
        addUser("customer2", passwordEncoder.encode("customer456"), "CUSTOMER", "C002");
    }

    private void addUser(String username, String encodedPassword, String role, String customerId) {
        users.put(username, new AppUser(username, encodedPassword, role, customerId));
    }

    public Optional<String> findCustomerIdByUsername(String username) {
        AppUser user = users.get(username);
        if (user == null || user.getCustomerId() == null) {
            return Optional.empty();
        }
        return Optional.of(user.getCustomerId());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser appUser = users.get(username);
        if (appUser == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return User.withUsername(appUser.getUsername())
                .password(appUser.getEncodedPassword())
                .roles(appUser.getRole())
                .build();
    }
}
