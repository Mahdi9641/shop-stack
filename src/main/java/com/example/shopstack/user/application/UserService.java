package com.example.shopstack.user.application;

import com.example.shopstack.common.exception.NotFoundException;
import com.example.shopstack.user.domain.AppUser;
import com.example.shopstack.user.domain.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
  private final UserRepository repo;
  private final PasswordEncoder encoder;

  public UserService(UserRepository repo, PasswordEncoder encoder){
    this.repo = repo; this.encoder = encoder;
  }

  public List<AppUser> list(){ return repo.findAll(); }

  public AppUser get(Long id){ return repo.findById(id).orElseThrow(() -> new NotFoundException("User not found")); }

  @Transactional
  public AppUser create(String email, String fullName, String password, String role){
    repo.findByEmail(email).ifPresent(u -> { throw new IllegalArgumentException("Email already exists"); });
    AppUser u = new AppUser();
    u.setEmail(email); u.setFullName(fullName);
    u.setPassword(encoder.encode(password));
    u.setRoles(role);
    return repo.save(u);
  }

  @Transactional
  public AppUser updateRole(Long id, String role){
    var u = get(id);
    u.setRoles(role);
    return repo.save(u);
  }
}
