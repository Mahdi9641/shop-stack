package com.example.shopstack.user.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant;

@Entity @Table(name="users")
@Getter @Setter
public class AppUser {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable=false, unique=true) private String email;
  @Column(nullable=false) private String password;
  @Column(nullable=false) private String fullName;
  @Column(nullable=false) private String roles; // e.g. USER or ADMIN
  private Instant createdAt = Instant.now();
  private Instant updatedAt;
}
