package com.example.shopstack.inventory.domain;
import com.example.shopstack.catalog.domain.Product; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface InventoryRepository extends JpaRepository<InventoryItem, Long> { Optional<InventoryItem> findByProduct(Product product); }
