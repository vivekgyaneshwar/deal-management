package com.example.dealmanagement.config;

import com.example.dealmanagement.domain.AppUser;
import com.example.dealmanagement.domain.Customer;
import com.example.dealmanagement.domain.Deal;
import com.example.dealmanagement.domain.UserRole;
import com.example.dealmanagement.persistence.AppUserRepository;
import com.example.dealmanagement.persistence.CustomerRepository;
import com.example.dealmanagement.persistence.DealRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
    private final AppUserRepository users;
    private final CustomerRepository customers;
    private final DealRepository deals;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository users, CustomerRepository customers,
                           DealRepository deals, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.customers = customers;
        this.deals = deals;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        addUserIfMissing("admin", "admin123", UserRole.ADMIN);
        addUserIfMissing("rm", "rm123", UserRole.RELATIONSHIP_MANAGER);
        addUserIfMissing("credit", "credit123", UserRole.CREDIT_OFFICER);
        if (customers.count() == 0) {
            Customer customer = customers.save(new Customer("Alex Morgan", "Northwind Traders",
                    "alex@northwind.example", "+1-555-0100"));
            deals.save(new Deal("Working capital facility", new BigDecimal("250000.00"), customer, "rm"));
        }
    }

    private void addUserIfMissing(String username, String password, UserRole role) {
        if (!users.existsByUsername(username)) {
            users.save(new AppUser(username, passwordEncoder.encode(password), role));
        }
    }
}
