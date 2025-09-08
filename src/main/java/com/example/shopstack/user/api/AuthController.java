package com.example.shopstack.user.api;

import com.example.shopstack.security.JwtService;
import com.example.shopstack.user.domain.AppUser;
import com.example.shopstack.user.domain.UserRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

record LoginRequest(@NotBlank String username, @NotBlank String password) {}
record TokenResponse(String token) {}
record RegisterRequest(@Email String email, @NotBlank String fullName, @NotBlank String password) {}
record MeResponse(Long id, String email, String fullName, String role) {}

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthenticationManager authManager;
  private final JwtService jwt;
  private final UserRepository users;
  private final PasswordEncoder encoder;

  public AuthController(AuthenticationManager authManager, JwtService jwt, UserRepository users, PasswordEncoder encoder) {
    this.authManager = authManager; this.jwt = jwt; this.users = users; this.encoder = encoder;
  }

  @PostMapping("/register")
  public ResponseEntity<TokenResponse> register(@RequestBody RegisterRequest req){
    users.findByEmail(req.email()).ifPresent(u -> { throw new IllegalArgumentException("Email already exists"); });
    AppUser u = new AppUser();
    u.setEmail(req.email()); u.setFullName(req.fullName());
    u.setPassword(encoder.encode(req.password()));
    u.setRoles("USER"); // default role
    users.save(u);
    String token = jwt.generate(u.getEmail(), "USER");
    return ResponseEntity.ok(new TokenResponse(token));
  }

  @PostMapping("/login")
  public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest req){
    Authentication authentication = authManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
    var user = (UserDetails) authentication.getPrincipal();
    var role = user.getAuthorities().stream().findFirst().get().getAuthority().replace("ROLE_","");
    String token = jwt.generate(user.getUsername(), role);
    return ResponseEntity.ok(new TokenResponse(token));
  }

  @GetMapping("/me")
  public MeResponse me(Authentication auth){
    var u = users.findByEmail(auth.getName()).orElseThrow();
    return new MeResponse(u.getId(), u.getEmail(), u.getFullName(), u.getRoles());
  }
}
