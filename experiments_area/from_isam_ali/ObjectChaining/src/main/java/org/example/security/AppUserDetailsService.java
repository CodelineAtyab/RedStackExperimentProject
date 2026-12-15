package org.example.security;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

// My own in-memory user store. Spring's InMemoryUserDetailsManager only keeps username, password and
// roles, so it would lose the customer id. This store keeps it.
public class AppUserDetailsService implements UserDetailsService {

    // One stored user. The password is stored encoded (BCrypt), never as plain text.
    private record StoredUser(String username, String encodedPassword, String role, String customerId) {
    }

    private final Map<String, StoredUser> users = new HashMap<>();

    public AppUserDetailsService(PasswordEncoder encoder) {
        add("admin", encoder.encode("admin123"), "ADMIN", null);
        add("maintainer", encoder.encode("maintainer123"), "MAINTAINER", null);
        add("customer1", encoder.encode("customer123"), "CUSTOMER", "C001");
        add("customer2", encoder.encode("customer456"), "CUSTOMER", "C002");
    }

    private void add(String username, String encodedPassword, String role, String customerId) {
        users.put(username, new StoredUser(username, encodedPassword, role, customerId));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        StoredUser stored = users.get(username);
        if (stored == null) {
            throw new UsernameNotFoundException("User " + username + " not found");
        }
        // A NEW object every time: Spring erases the password of the user object after a login,
        // so handing out the stored one would break the next login.
        return new AppUser(stored.username(), stored.encodedPassword(), stored.role(), stored.customerId());
    }
}