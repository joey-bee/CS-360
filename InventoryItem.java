package com.example.inventoryapplication;

/**
 * Plain data holder for a single row of the inventory_items table.
 * Keeps the id alongside the name/quantity so the grid can update and
 * delete the correct database row.
 */
public class InventoryItem {
    private final long id;
    private final String name;
    private final int quantity;

    public InventoryItem(long id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }
}
