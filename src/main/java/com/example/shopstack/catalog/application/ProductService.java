package com.example.shopstack.catalog.application;

import com.example.shopstack.catalog.domain.Product;
import com.example.shopstack.catalog.domain.ProductRepository;
import com.example.shopstack.common.exception.BusinessRuleException;
import com.example.shopstack.common.exception.NotFoundException;
import com.example.shopstack.inventory.domain.InventoryItem;
import com.example.shopstack.inventory.domain.InventoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepo;
    private final InventoryRepository inventoryRepo;

    public ProductService(ProductRepository productRepo, InventoryRepository inventoryRepo) {
        this.productRepo = productRepo;
        this.inventoryRepo = inventoryRepo;
    }

    @Transactional
    public Product create(Product p) {
        productRepo.findBySku(p.getSku()).ifPresent(v -> {
            throw new BusinessRuleException("Duplicate SKU");
        });
        var saved = productRepo.save(p);
        InventoryItem inv = new InventoryItem();
        inv.setProduct(saved);
        inv.setQuantity(0);
        inv.setReserved(0);
        inventoryRepo.save(inv);
        return saved;
    }

    public Page<Product> list(String q, Pageable pageable) {
        return (q == null || q.isBlank()) ? productRepo.findAll(pageable) : productRepo.search(q, pageable);
    }

    public Product get(Long id) {
        return productRepo.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
    }
}


