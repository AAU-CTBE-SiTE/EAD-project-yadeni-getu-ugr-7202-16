package com.restaurant.authuserservice.config;

import com.restaurant.authuserservice.model.Role;
import com.restaurant.authuserservice.model.User;
import com.restaurant.authuserservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(UserRepository repository,
                                PasswordEncoder encoder,
                                @Value("${app.admin.email}") String adminEmail,
                                @Value("${app.admin.password}") String adminPassword,
                                @Value("${app.demo-users.enabled:false}") boolean demoEnabled,
                                @Value("${app.demo-users.password:}") String demoPassword) {
        return args -> {
            createIfMissing(repository, encoder, "System Administrator", adminEmail, adminPassword, Role.ADMIN);
            if (demoEnabled && !demoPassword.isBlank()) {
                createIfMissing(repository, encoder, "Demo Waiter", "waiter@restaurant.local", demoPassword, Role.WAITER);
                createIfMissing(repository, encoder, "Demo Kitchen", "kitchen@restaurant.local", demoPassword, Role.KITCHEN);
                createIfMissing(repository, encoder, "Demo Cashier", "cashier@restaurant.local", demoPassword, Role.CASHIER);
                createIfMissing(repository, encoder, "Demo Inventory Manager", "inventory@restaurant.local", demoPassword, Role.INVENTORY_MANAGER);
                createIfMissing(repository, encoder, "Demo Customer", "customer@restaurant.local", demoPassword, Role.CUSTOMER);
            }
        };
    }

    private void createIfMissing(UserRepository repository, PasswordEncoder encoder,
                                 String fullName, String email, String password, Role role) {
        if (repository.existsByEmail(email)) {
            return;
        }
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(password));
        user.setRole(role);
        repository.save(user);
    }
}
