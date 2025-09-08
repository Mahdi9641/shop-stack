package com.example.shopstack.user.config;

import com.example.shopstack.user.domain.AppUser;
import com.example.shopstack.user.domain.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {
  @Bean
  CommandLineRunner initAdmin(UserRepository repo, PasswordEncoder enc){
    return args -> {
      repo.findByEmail("admin@shop.local").orElseGet(() -> {
        AppUser a = new AppUser();
        a.setEmail("admin@shop.local");
        a.setFullName("Admin");
        a.setPassword(enc.encode("admin123"));
        a.setRoles("ADMIN");
        return repo.save(a);
      });
      repo.findByEmail("user@shop.local").orElseGet(() -> {
        AppUser u = new AppUser();
        u.setEmail("user@shop.local");
        u.setFullName("User");
        u.setPassword(enc.encode("user123"));
        u.setRoles("USER");
        return repo.save(u);
      });
    };
  }
}
