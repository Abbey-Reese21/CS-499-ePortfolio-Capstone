package com.example.cs360abbeyreese;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class InventoryBenchmarkTest {

    private List<InventoryItem> makeItems(int n) {
        List<InventoryItem> items = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            items.add(new InventoryItem(i, "Item " + i, i % 100));
        }
        return items;
    }

    @Test
    public void compareLookupAndLowStock() {
        for (int n : new int[]{100, 1000, 10000}) {
            List<InventoryItem> items = makeItems(n);
            InventoryManager manager = new InventoryManager();
            manager.loadAll(items);

            // Time list lookup (worst-case: item at the end of the list)
            long start = System.nanoTime();
            InventoryItem foundList = null;
            for (InventoryItem item : items) {
                if (item.getId() == n - 1) {
                    foundList = item;
                    break;
                }
            }
            long listLookup = System.nanoTime() - start;
            assertNotNull(foundList);

            // Time HashMap lookup
            start = System.nanoTime();
            InventoryItem foundMap = manager.getById(n - 1);
            long mapLookup = System.nanoTime() - start;
            assertNotNull(foundMap);

            // Time linear list low-stock scan
            start = System.nanoTime();
            List<InventoryItem> listLowStock = new ArrayList<>();
            for (InventoryItem item : items) {
                if (item.getQuantity() <= InventoryManager.LOW_STOCK_THRESHOLD) {
                    listLowStock.add(item);
                }
            }
            long listScan = System.nanoTime() - start;
            assertTrue(!listLowStock.isEmpty());

            // Time min-heap low-stock query
            start = System.nanoTime();
            List<InventoryItem> heapLowStock = manager.getLowStockItems();
            long heapScan = System.nanoTime() - start;
            assertTrue(!heapLowStock.isEmpty());
            assertEquals(listLowStock.size(), heapLowStock.size());

            System.out.println("n=" + n
                    + " | list lookup: " + listLookup + " ns"
                    + " | map lookup: " + mapLookup + " ns"
                    + " | list low-stock scan: " + listScan + " ns"
                    + " | heap low-stock scan: " + heapScan + " ns");
        }
    }
}
