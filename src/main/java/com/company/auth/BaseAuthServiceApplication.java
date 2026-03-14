package com.company.auth;

import com.company.auth.user.RoleEntity;
import com.company.auth.user.RoleRepository;
import com.company.auth.user.UserAccountEntity;
import com.company.auth.user.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@SpringBootApplication
public class BaseAuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BaseAuthServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedAdmin(UserAccountRepository userRepository,
                                RoleRepository roleRepository,
                                PasswordEncoder passwordEncoder) {
        return args -> {
            var adminRole = roleRepository.findByName("ADMIN")
                    .orElseGet(() -> roleRepository.save(new RoleEntity(null, "ADMIN", "System administrator")));

            if (userRepository.findByEmail("admin@local.test").isEmpty()) {
                var admin = new UserAccountEntity();
                admin.setEmail("admin@local.test");
                admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
                admin.setEnabled(true);
                admin.setRoles(Set.of(adminRole));
                userRepository.save(admin);
            }
        };
    }
}
