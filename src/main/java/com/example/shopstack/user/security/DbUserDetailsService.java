package com.example.shopstack.user.security;

import com.example.shopstack.user.domain.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DbUserDetailsService implements UserDetailsService {
  private final UserRepository repo;
  public DbUserDetailsService(UserRepository repo){ this.repo = repo; }
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    var u = repo.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
    return User.withUsername(u.getEmail()).password(u.getPassword()).authorities(List.of(new SimpleGrantedAuthority("ROLE_"+u.getRoles()))).build();
  }
}
