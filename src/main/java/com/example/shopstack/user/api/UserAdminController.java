package com.example.shopstack.user.api;

import com.example.shopstack.user.application.UserService;
import com.example.shopstack.user.domain.AppUser;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

record CreateUserRequest(@Email String email, @NotBlank String fullName, @NotBlank String password, @NotBlank String role){}
record UpdateRoleRequest(@NotBlank String role){}

@RestController @RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserAdminController {
  private final UserService users;
  public UserAdminController(UserService users){ this.users = users; }

  @GetMapping public List<AppUser> list(){ return users.list(); }
  @GetMapping("/{id}") public AppUser get(@PathVariable Long id){ return users.get(id); }
  @PostMapping public AppUser create(@RequestBody CreateUserRequest req){ return users.create(req.email(), req.fullName(), req.password(), req.role()); }
  @PatchMapping("/{id}/role") public AppUser updateRole(@PathVariable Long id, @RequestBody UpdateRoleRequest req){ return users.updateRole(id, req.role()); }
}
