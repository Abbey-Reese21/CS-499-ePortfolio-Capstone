package com.example.cs360abbeyreese;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/**
 * Keeps a HashMap index, a low-stock min-heap, and a set of alerted items in sync,
 * so lookups take O(1) and low-stock checks don't scan the whole list.
 */
public class InventoryManager {

    // Quantity at or below which an item counts as low stock.
    public static final int LOW_STOCK_THRESHOLD = 5;

    private final HashMap<Integer, InventoryItem> itemsById;
    private final LowStockHeap lowStockHeap;
    private final HashSet<Integer> alertedIds;

    public InventoryManager() {
        itemsById = new HashMap<>();
        lowStockHeap = new LowStockHeap();
        alertedIds = new HashSet<>();
    }

    // Adds an item to both index and heap.
    public void add(InventoryItem item) {
        itemsById.put(item.getId(), item);
        lowStockHeap.insert(item);
    }

    // Bulk-loads items into the manager.
    public void loadAll(List<InventoryItem> items) {
        for (InventoryItem item : items) {
            add(item);
        }
    }

    // O(1) average lookup by ID.
    public InventoryItem getById(int id) {
        return itemsById.get(id);
    }

    // Updates quantity, re-positions in heap, alerts once per low-stock event, and resets on restock.
    public boolean updateQuantity(int id, int newQuantity) {
        InventoryItem item = itemsById.get(id);
        if (item == null) {
            return false;
        }

        item.setQuantity(newQuantity);
        lowStockHeap.update(item);

        if (newQuantity <= LOW_STOCK_THRESHOLD && !alertedIds.contains(id)) {
            alertedIds.add(id);
            return true;
        } else if (newQuantity > LOW_STOCK_THRESHOLD) {
            alertedIds.remove(id);
        }

        return false;
    }

    // Removes an item from all three structures.
    public void remove(int id) {
        itemsById.remove(id);
        lowStockHeap.remove(id);
        alertedIds.remove(id);
    }

    // Returns all low-stock items from the min-heap.
    public List<InventoryItem> getLowStockItems() {
        return lowStockHeap.getItemsAtOrBelow(LOW_STOCK_THRESHOLD);
    }
}
