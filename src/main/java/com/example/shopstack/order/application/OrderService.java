package com.example.shopstack.order.application;

import com.example.shopstack.catalog.domain.ProductRepository;
import com.example.shopstack.inventory.application.InventoryService;
import com.example.shopstack.order.domain.Order;
import com.example.shopstack.order.domain.OrderItem;
import com.example.shopstack.order.domain.OrderRepository;
import com.example.shopstack.user.domain.AppUser;
import com.example.shopstack.user.domain.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {
  private final OrderRepository repo;
  private final ProductRepository products;
  private final InventoryService inventory;
  private final UserRepository users;

  public OrderService(OrderRepository repo, ProductRepository products, InventoryService inventory, UserRepository users) {
    this.repo = repo; this.products = products; this.inventory = inventory; this.users = users;
  }

  @Transactional
  public Order createForEmail(String email, List<Item> items){
    AppUser user = users.findByEmail(email).orElseThrow();
    Order order = new Order(); order.setUser(user);
    java.math.BigDecimal total = java.math.BigDecimal.ZERO;
    for(var i : items){
      var product = products.findById(i.productId()).orElseThrow();
      inventory.reserve(product, i.quantity());
      OrderItem oi = new OrderItem();
      oi.setOrder(order); oi.setProduct(product); oi.setQuantity(i.quantity()); oi.setPrice(product.getPrice());
      order.getItems().add(oi);
      total = total.add(product.getPrice().multiply(java.math.BigDecimal.valueOf(i.quantity())));
    }
    order.setTotal(total);
    return repo.save(order);
  }

  public record Item(Long productId, int quantity) {}
}
