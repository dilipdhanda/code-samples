package com.a;

import java.util.HashMap;
import java.util.Map;

public class LRUCache_generic_K_V<K, V> {
    private final Map<K, Node> cache;
    private Node head;
    private Node tail;
    private final int maxSize;

    private class Node {
        K key;
        V value;
        Node prev;
        Node next;

        public Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    public LRUCache_generic_K_V(int maxSize) {
        this.cache = new HashMap<>(maxSize);
        this.head = null;
        this.tail = null;
        this.maxSize = maxSize;
    }

    public void put(K key, V value) {
        if (maxSize <= 0) return;

        Node node = cache.get(key);
        if (node == null) {
            node = new Node(key, value);
            cache.put(key, node);
            addNode(node);
            if (cache.size() > maxSize) {
                removeTail();
            }
        } else {
            node.value = value;
            moveNodeToHead(node);
        }
    }

    public V get(K key) {
        Node node = cache.get(key);
        if (node == null) {
            return null;
        }
        moveNodeToHead(node);
        return node.value;
    }

    private void addNode(Node node) {
        node.prev = null; // Clear stale prev pointer
        node.next = head;
        if (head != null) {
            head.prev = node;
        }
        head = node;
        if (tail == null) {
            tail = node;
        }
    }

    private void removeNode(Node node) {
        if (node.prev != null) {
            node.prev.next = node.next;
        } else {
            head = node.next; // node was head
        }

        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            tail = node.prev; // node was tail
        }

        node.prev = null;
        node.next = null;
    }

    private void moveNodeToHead(Node node) {
        if (node == head) {
            return;
        }
        removeNode(node);
        addNode(node);
    }

    private void removeTail() {
        if (tail == null) return;
        cache.remove(tail.key);
        removeNode(tail);
    }

    public static void main(String[] args) {
        LRUCache_generic_K_V<Integer, String> ca = new LRUCache_generic_K_V<>(3);
        ca.put(3, "dilip");
        ca.put(4, "pradeep");
        ca.put(3, "sundeep");
        ca.put(5, "ravi");
        ca.put(6, "amit"); // Evicts 4 ("pradeep"), since 3 was refreshed

        System.out.println("get(4): " + ca.get(4)); // null
        System.out.println("get(3): " + ca.get(3)); // sundeep
        System.out.println("get(5): " + ca.get(5)); // ravi
        System.out.println("get(6): " + ca.get(6)); // amit
    }
}
