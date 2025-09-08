package com.example.shopstack.inventory.application;

import com.example.shopstack.catalog.domain.Product;
import com.example.shopstack.common.exception.BusinessRuleException;
import com.example.shopstack.inventory.domain.InventoryItem;
import com.example.shopstack.inventory.domain.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
    private final InventoryRepository repo;

    public InventoryService(InventoryRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void addStock(Product p, int qty) {
        var inv = repo.findByProduct(p).orElseGet(() -> {
            var it = new InventoryItem();
            it.setProduct(p);
            it.setQuantity(0);
            it.setReserved(0);
            return it;
        });
        inv.setQuantity(inv.getQuantity() + qty);
        repo.save(inv);
    }

    @Transactional
    public void reserve(Product p, int qty) {
        var inv = repo.findByProduct(p).orElseThrow(() -> new BusinessRuleException("No inventory"));
        if (inv.getQuantity() - inv.getReserved() < qty) throw new BusinessRuleException("Insufficient stock");
        inv.setReserved(inv.getReserved() + qty);
        repo.save(inv);
    }
}
