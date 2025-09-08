package com.example.shopstack.catalog.domain;
import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.*;
import java.util.Optional;
public interface ProductRepository extends JpaRepository<Product, Long> {
  Optional<Product> findBySku(String sku);
  @Query("select p from Product p where lower(p.title) like lower(concat('%', :q, '%'))")
  Page<Product> search(String q, Pageable pageable);
}
