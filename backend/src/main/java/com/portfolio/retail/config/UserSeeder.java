package com.portfolio.retail.config;

import com.portfolio.retail.model.AppUser;
import com.portfolio.retail.model.Role;
import com.portfolio.retail.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Seeds default accounts (both profiles). Passwords are BCrypt-encoded at startup.
 *  Demo credentials:  admin / admin123  (ADMIN),  viewer / viewer123  (USER). */
@Configuration
public class UserSeeder {

    @Bean
    CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;
            users.save(new AppUser("admin", encoder.encode("admin123"), Role.ADMIN));
            users.save(new AppUser("viewer", encoder.encode("viewer123"), Role.USER));
        };
    }
}
