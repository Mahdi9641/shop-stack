package com.example.shopstack.inventory.api;

import com.example.shopstack.catalog.domain.Product;
import com.example.shopstack.catalog.domain.ProductRepository;
import com.example.shopstack.inventory.application.InventoryService;
import com.example.shopstack.inventory.domain.InventoryRepository;
import com.example.shopstack.inventory.dto.InventoryDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@PreAuthorize("hasRole('ADMIN')")
public class InventoryController {

    private final InventoryService inventoryService;
    private final ProductRepository productRepository;
    private final InventoryRepository repo;

    public InventoryController(InventoryService inventoryService,
                               ProductRepository productRepository,
                               InventoryRepository repo) {
        this.inventoryService = inventoryService;
        this.productRepository = productRepository;
        this.repo = repo;
    }

    // لیست وضعیت انبار همه محصولات
    @GetMapping
    public List<InventoryDto> all() {
        return repo.findAll().stream()
                .map(i -> new InventoryDto(i.getProduct().getId(), i.getQuantity(), i.getReserved()))
                .toList();
    }

    // افزودن موجودی برای یک محصول
    @PostMapping("/{productId}/add")
    public void addStock(@PathVariable Long productId, @RequestParam int qty) {
        Product p = productRepository.findById(productId).orElseThrow();
        inventoryService.addStock(p, qty);
    }
}
