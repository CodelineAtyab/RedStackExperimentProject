package com.abdullah.employees;

import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PracticeUsers implements UserDetailsService {

    static final String FIRST_CUSTOMER_KEY = "C001";
    static final String SECOND_CUSTOMER_KEY = "C002";

    private final Map<String, Account> accounts;

    public PracticeUsers(PasswordEncoder encoder) {
        accounts = Map.of(
                "admin", account("admin", encoder.encode("admin123"), "ADMIN", null),
                "maintainer", account("maintainer", encoder.encode("maintainer123"), "MAINTAINER", null),
                "customer1", account("customer1", encoder.encode("customer123"), "CUSTOMER", FIRST_CUSTOMER_KEY),
                "customer2", account("customer2", encoder.encode("customer456"), "CUSTOMER", SECOND_CUSTOMER_KEY));
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Account account = accounts.get(username);
        if (account == null) {
            throw new UsernameNotFoundException("Unknown practice account");
        }
        // Spring Security erases credentials from the authenticated user, so return a copy.
        return User.withUserDetails(account.user()).build();
    }

    public Optional<String> customerKeyFor(String username) {
        return Optional.ofNullable(accounts.get(username)).map(Account::customerKey);
    }

    private Account account(String username, String encodedPassword, String role, String customerKey) {
        UserDetails user = User.withUsername(username).password(encodedPassword).roles(role).build();
        return new Account(user, customerKey);
    }

    private record Account(UserDetails user, String customerKey) {}
}
