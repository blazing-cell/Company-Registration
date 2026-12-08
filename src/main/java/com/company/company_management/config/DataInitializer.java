package com.company.company_management.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.company.company_management.entity.Role;
import com.company.company_management.entity.User;
import com.company.company_management.repository.RoleRepository;
import com.company.company_management.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeData(RoleRepository roleRepository, 
                                            UserRepository userRepository, 
                                            PasswordEncoder passwordEncoder) {
        return args -> {
            // 1. Seed Roles if they don't exist
            Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ADMIN")));
                
            Role userRole = roleRepository.findByName("USER")
                .orElseGet(() -> roleRepository.save(new Role("USER")));

           
            if (userRepository.findByEmail("admin@company.com").isEmpty()) {
                User admin = new User();
                admin.setName("System Admin");
                admin.setEmail("admin@company.com");
                admin.setPassword(passwordEncoder.encode("AdminPassword123")); // Always encode passwords!
                admin.setEnabled(true);
                admin.getRoles().add(adminRole);
                
                userRepository.save(admin);
                System.out.println("Default Admin user created successfully!");
            }
        };
    }
}
