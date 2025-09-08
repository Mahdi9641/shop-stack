package com.example.shopstack.inventory.dto;


public class InventoryDto {
    private Long productId;
    private int quantity;
    private int reserved;

    public InventoryDto(Long productId, int quantity, int reserved) {
        this.productId = productId;
        this.quantity = quantity;
        this.reserved = reserved;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getReserved() {
        return reserved;
    }
}

