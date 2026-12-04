package com.a;

import java.util.LinkedHashMap;
import java.util.Map;
/* Walmart interview 12-01 - Vikas hinted to LinkedHashMap at end
Java's LinkedHashMap already maintains a HashMap + Doubly Linked List internally. Setting accessOrder = true
automatically moves accessed keys to the end, and overriding removeEldestEntry handles eviction.
 */
public class LRUCache_w_LinkedHashMap extends LinkedHashMap<Integer, Integer> {

    private final int capacity;

    public LRUCache_w_LinkedHashMap(int capacity) {
        super(capacity, 0.75f, true);
        this.capacity = capacity;
    }

    public int get(int key) {
        return super.getOrDefault(key, -1);
    }

    public void put(int key, int value) {
        super.put(key, value);
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) {
        return size() > capacity;
    }

    public static void main(String[] args) {
        // Example 1: Basic eviction and recency refresh via get()
        System.out.println("=== Example 1: Capacity 2, get() refreshes recency ===");
        LRUCache_w_LinkedHashMap cache1 = new LRUCache_w_LinkedHashMap(2);
        cache1.put(1, 100);
        cache1.put(2, 200);
        System.out.println("get(1): " + cache1.get(1)); // returns 100 (Key 1 becomes MRU, Key 2 becomes LRU)
        cache1.put(3, 300);                             // evicts Key 2
        System.out.println("get(2): " + cache1.get(2)); // returns -1 (evicted)
        System.out.println("get(3): " + cache1.get(3)); // returns 300

        // Example 2: Updating an existing key refreshes recency
        System.out.println("\n=== Example 2: Updating existing key refreshes recency ===");
        LRUCache_w_LinkedHashMap cache2 = new LRUCache_w_LinkedHashMap(2);
        cache2.put(10, 1000);
        cache2.put(20, 2000);
        cache2.put(10, 1500);                           // updates Key 10 and moves it to MRU; Key 20 is now LRU
        cache2.put(30, 3000);                           // evicts Key 20
        System.out.println("get(10): " + cache2.get(10)); // returns 1500
        System.out.println("get(20): " + cache2.get(20)); // returns -1 (evicted)
        System.out.println("get(30): " + cache2.get(30)); // returns 3000
    }
}