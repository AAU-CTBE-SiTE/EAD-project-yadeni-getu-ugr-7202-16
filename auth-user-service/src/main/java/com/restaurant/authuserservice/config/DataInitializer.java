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
    CommandLineRunner seedAdmin(
            UserRepository repository,
            PasswordEncoder encoder,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password) {

        return args -> {

            if (!repository.existsByEmail(email)) {

                User admin = new User();

                admin.setFullName("System Administrator");
                admin.setEmail(email);
                admin.setPasswordHash(encoder.encode(password));
                admin.setRole(Role.ADMIN);

                repository.save(admin);

                System.out.println("Default ADMIN account created.");

            } else {
                System.out.println("ADMIN account already exists.");
            }
        };
    }
}