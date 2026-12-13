package com.example.cs360abbeyreese;

/**
 * InventoryItem is a simple data model representing one row
 * in the inventory table. Used by DatabaseHelper and InventoryAdapter.
 */
public class InventoryItem {

    private int id;
    private String name;
    private int quantity;

    public InventoryItem(int id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}