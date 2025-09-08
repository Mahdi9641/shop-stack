package com.example.shopstack.order.domain;
import com.example.shopstack.user.domain.AppUser; import jakarta.persistence.*; import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal; import java.time.Instant; import java.util.*;
@Entity @Table(name="orders") @Getter @Setter
public class Order {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) private AppUser user;
  @Enumerated(EnumType.STRING) private OrderStatus status = OrderStatus.CREATED;
  private BigDecimal total; private Instant createdAt = Instant.now();
  @OneToMany(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true) private List<OrderItem> items = new ArrayList<>();
}
