package com.example.cs360abbeyreese;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * A min-heap of inventory items ordered by quantity,
 * with an index map supporting O(log n) updates.
 */
public class LowStockHeap {
    private final ArrayList<InventoryItem> heap;
    private final HashMap<Integer, Integer> positionById;

    public LowStockHeap() {
        heap = new ArrayList<>();
        positionById = new HashMap<>();
    }

    public int size() {
        return heap.size();
    }

    public InventoryItem peek() {
        if (heap.isEmpty()) {
            return null;
        }
        return heap.get(0);
    }

    // Inserts an item in O(log n).
    public void insert(InventoryItem item) {
        heap.add(item);
        positionById.put(item.getId(), heap.size() - 1);
        siftUp(heap.size() - 1);
    }

    // Re-positions an item after its quantity changes in O(log n), using the index map to find it in O(1).
    public void update(InventoryItem item) {
        Integer index = positionById.get(item.getId());
        if (index == null) {
            return;
        }
        siftUp(index);
        siftDown(index);
    }

    // Removes an item in O(log n).
    public void remove(int id) {
        Integer index = positionById.get(id);
        if (index == null) {
            return;
        }

        int last = heap.size() - 1;
        if (index != last) {
            swap(index, last);
        }

        heap.remove(last);
        positionById.remove(id);

        if (index < heap.size()) {
            siftUp(index);
            siftDown(index);
        }
    }

    // Returns all items with quantity <= threshold in O(k), where k is the number of matching items.
    public List<InventoryItem> getItemsAtOrBelow(int threshold) {
        List<InventoryItem> result = new ArrayList<>();
        collectAtOrBelow(0, threshold, result);
        return result;
    }

    // Recursively collects items <= threshold, pruning branches above threshold.
    private void collectAtOrBelow(int index, int threshold, List<InventoryItem> result) {
        if (index >= heap.size() || heap.get(index).getQuantity() > threshold) {
            return;
        }

        result.add(heap.get(index));
        collectAtOrBelow(2 * index + 1, threshold, result);
        collectAtOrBelow(2 * index + 2, threshold, result);
    }

    // Swaps two items and keeps the index map in sync.
    private void swap(int i, int j) {
        InventoryItem itemI = heap.get(i);
        InventoryItem itemJ = heap.get(j);

        heap.set(i, itemJ);
        heap.set(j, itemI);

        positionById.put(itemI.getId(), j);
        positionById.put(itemJ.getId(), i);
    }

    // Moves an item up until its parent is no larger, in O(log n).
    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (heap.get(index).getQuantity() < heap.get(parent).getQuantity()) {
                swap(index, parent);
                index = parent;
            } else {
                break;
            }
        }
    }

    // Moves an item down until its children are no smaller, in O(log n).
    private void siftDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < heap.size() && heap.get(left).getQuantity() < heap.get(smallest).getQuantity()) {
                smallest = left;
            }
            if (right < heap.size() && heap.get(right).getQuantity() < heap.get(smallest).getQuantity()) {
                smallest = right;
            }

            if (smallest == index) {
                break;
            }

            swap(index, smallest);
            index = smallest;
        }
    }
}
