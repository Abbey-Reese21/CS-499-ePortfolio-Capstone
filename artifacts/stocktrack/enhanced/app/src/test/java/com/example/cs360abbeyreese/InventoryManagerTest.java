package com.example.cs360abbeyreese;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class InventoryManagerTest {

    @Test
    public void heapReturnsLowestQuantity() {
        LowStockHeap heap = new LowStockHeap();
        InventoryItem item1 = new InventoryItem(1, "A", 20);
        InventoryItem item2 = new InventoryItem(2, "B", 5);
        InventoryItem item3 = new InventoryItem(3, "C", 10);

        heap.insert(item1);
        heap.insert(item2);
        heap.insert(item3);

        assertEquals(2, heap.peek().getId());
    }

    @Test
    public void updateMovesItemToTop() {
        LowStockHeap heap = new LowStockHeap();
        InventoryItem item1 = new InventoryItem(1, "A", 20);
        InventoryItem item2 = new InventoryItem(2, "B", 5);
        InventoryItem item3 = new InventoryItem(3, "C", 10);

        heap.insert(item1);
        heap.insert(item2);
        heap.insert(item3);

        item1.setQuantity(1);
        heap.update(item1);

        assertEquals(1, heap.peek().getId());
    }

    @Test
    public void alertsOnlyOnceUntilRestocked() {
        InventoryManager manager = new InventoryManager();
        InventoryItem item = new InventoryItem(1, "A", 10);
        manager.add(item);

        assertTrue(manager.updateQuantity(1, 5));
        assertFalse(manager.updateQuantity(1, 4));
        assertFalse(manager.updateQuantity(1, 8));
        assertTrue(manager.updateQuantity(1, 5));
    }
}
