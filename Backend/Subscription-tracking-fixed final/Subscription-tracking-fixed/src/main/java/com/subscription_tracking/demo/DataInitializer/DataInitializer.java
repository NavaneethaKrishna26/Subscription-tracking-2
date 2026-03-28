package com.subscription_tracking.demo.DataInitializer;


import com.subscription_tracking.demo.entity.Role;
import com.subscription_tracking.demo.entity.User;
import com.subscription_tracking.demo.repository.UserRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Value("${admin.password}")
    private String adminPassword;

    @Bean
    CommandLineRunner seedAdmin(UserRepo repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode(adminPassword));
                admin.setRole(Role.ROLE_ADMIN);
                repo.save(admin);
                System.out.println("[SEED] Admin user created.");
            }
        };
    }
}
