package com.a;

import java.util.HashMap;
import java.util.Map;
/*
Interview Standard: HashMap + Doubly Linked List (\(O(1)\))
Using dummy head and tail sentinel nodes eliminates null checks when adding or removing items
 from the ends of the list.
 */
public class LRUCache {

    private static class Node {
        int key;
        int value;
        Node prev;
        Node next;
        Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<Integer, Node> cache;
    private final Node head;
    private final Node tail;

    public LRUCache(int capacity) {
        this.capacity = capacity;
        this.cache = new HashMap<>(capacity);
        this.head = new Node(-1, -1);
        this.tail = new Node(-1, -1);
        head.next = tail;
        tail.prev = head;
    }

    public int get(int key) {
        Node node = cache.get(key);
        if (node == null) {
            return -1;
        }
        moveToFront(node);
        return node.value;
    }

    public void put(int key, int value) {
        Node existing = cache.get(key);
        if (existing != null) {
            existing.value = value;
            moveToFront(existing);
            return;
        }

        if (cache.size() == capacity) {
            Node lru = tail.prev;
            removeNode(lru);
            cache.remove(lru.key);
        }

        Node newNode = new Node(key, value);
        cache.put(key, newNode);
        addToFront(newNode);
    }

    private void addToFront(Node node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void removeNode(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void moveToFront(Node node) {
        removeNode(node);
        addToFront(node);
    }

    public static void main(String[] args) {
        // Example 1: Basic eviction and recency refresh via get()
        System.out.println("=== Example 1: Capacity 2, get() refreshes recency ===");
        LRUCache cache1 = new LRUCache(2);
        cache1.put(1, 100);
        cache1.put(2, 200);
        System.out.println("get(1): " + cache1.get(1)); // returns 100 (Key 1 becomes MRU, Key 2 becomes LRU)
        cache1.put(3, 300);                             // evicts Key 2
        System.out.println("get(2): " + cache1.get(2)); // returns -1 (evicted)
        System.out.println("get(3): " + cache1.get(3)); // returns 300

        // Example 2: Updating an existing key refreshes recency
        System.out.println("\n=== Example 2: Updating existing key refreshes recency ===");
        LRUCache cache2 = new LRUCache(2);
        cache2.put(10, 1000);
        cache2.put(20, 2000);
        cache2.put(10, 1500);                           // updates Key 10 and moves it to MRU; Key 20 is now LRU
        cache2.put(30, 3000);                           // evicts Key 20
        System.out.println("get(10): " + cache2.get(10)); // returns 1500
        System.out.println("get(20): " + cache2.get(20)); // returns -1 (evicted)
        System.out.println("get(30): " + cache2.get(30)); // returns 3000
    }
}
