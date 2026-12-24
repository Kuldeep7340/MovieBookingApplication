package com.example.moviebookingapplication2.Security;

import com.example.moviebookingapplication2.Entity.user;
import com.example.moviebookingapplication2.repository.userrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class AdminSeeder implements CommandLineRunner {

    @Autowired
    private userrepository userrepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${ADMIN_USERNAME:}")
    private String username;

    @Value("${ADMIN_PASSWORD:}")
    private String password;

    @Override
    public void run(String... args) {
        if (username.isBlank() || password.isBlank()
                || userrepository.findByUsername(username).isPresent()) {
            return;
        }
        user admin = new user();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRoles(Set.of("ROLE_ADMIN", "ROLE_USER"));
        userrepository.save(admin);
    }
}