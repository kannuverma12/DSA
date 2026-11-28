package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Core 5 of 7

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * =====================================================================================
 * Q076 | LeetCode 146 - LRU Cache   [Medium]
 * Topics: Hash Table, Linked List, Design, Doubly Linked List
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 146 - LRU Cache)
 *   https://leetcode.com/problems/lru-cache/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Design a data structure that follows the constraints of a Least Recently Used (LRU) cache.
 *
 *   Implement the LRUCache class:
 *
 *   - LRUCache(int capacity) Initialize the LRU cache with positive size capacity.
 *   - int get(int key) Return the value of the key if the key exists, otherwise return -1.
 *   - void put(int key, int value) Update the value of the key if the key exists. Otherwise, add the key-value pair to the
 *     cache. If the number of keys exceeds the capacity from this operation, evict the least recently used key.
 *
 *   The functions get and put must each run in O(1) average time complexity.
 *
 *   Example 1:
 *
 *   Input
 *   ["LRUCache", "put", "put", "get", "put", "get", "put", "get", "get", "get"]
 *   [[2], [1, 1], [2, 2], [1], [3, 3], [2], [4, 4], [1], [3], [4]]
 *   Output
 *   [null, null, null, 1, null, -1, null, -1, 3, 4]
 *
 *   Explanation
 *   LRUCache lRUCache = new LRUCache(2);
 *   lRUCache.put(1, 1); // cache is {1=1}
 *   lRUCache.put(2, 2); // cache is {1=1, 2=2}
 *   lRUCache.get(1);    // return 1
 *   lRUCache.put(3, 3); // LRU key was 2, evicts key 2, cache is {1=1, 3=3}
 *   lRUCache.get(2);    // returns -1 (not found)
 *   lRUCache.put(4, 4); // LRU key was 1, evicts key 1, cache is {4=4, 3=3}
 *   lRUCache.get(1);    // return -1 (not found)
 *   lRUCache.get(3);    // return 3
 *   lRUCache.get(4);    // return 4
 *
 *   Constraints:
 *
 *   - 1 <= capacity <= 3000
 *   - 0 <= key <= 10^4
 *   - 0 <= value <= 10^5
 *   - At most 2 * 10^5 calls will be made to get and put.
 *
 * PROBLEM
 *   Design a Least-Recently-Used cache with capacity C:
 *     get(key)       -> value or -1 ; marks the key as most recently used
 *     put(key, val)  -> insert/update ; marks as most recently used ; if size > C evict the LEAST
 *                       recently used key.
 *   Both operations must run in O(1).
 *
 * STEP 1: RECOGNISE THE PATTERN  -- HASH MAP + DOUBLY LINKED LIST
 *   Need two things in O(1): lookup by key (HashMap) and "move this entry to the front / remove the
 *   tail" (a doubly linked list gives O(1) splice if you hold the node). So: Map<key, Node>.
 *   Use DUMMY head and tail sentinels to eliminate null checks. Order: head <-> most recent ... least
 *   recent <-> tail. Eviction removes tail.prev.
 *   (Java shortcut: LinkedHashMap with accessOrder=true + removeEldestEntry. Know it, but be ready to
 *   write the manual version - interviewers ask for it.)
 *
 * STEP 2: EDGE CASES
 *   - put on an existing key updates the value AND refreshes recency (no eviction)
 *   - get on a missing key does not change order
 *   - capacity 1 ; evicting exactly when size exceeds capacity
 *   - store the key inside the node (needed to delete the map entry when evicting the tail)
 */
public class C05_LC0146_LRUCache {

    interface Cache { int get(int key); void put(int key, int value); }

    // APPROACH 1: ArrayList of keys + HashMap of values; recency list scanned linearly.
    // get/put O(n)   Space O(C)
    static class BruteForceLRU implements Cache {
        private final int cap;
        private final Map<Integer, Integer> map = new HashMap<>();
        private final List<Integer> order = new ArrayList<>();     // index 0 = least recently used
        BruteForceLRU(int cap) { this.cap = cap; }
        public int get(int k) {
            if (!map.containsKey(k)) return -1;
            order.remove(Integer.valueOf(k));
            order.add(k);
            return map.get(k);
        }
        public void put(int k, int v) {
            if (map.containsKey(k)) order.remove(Integer.valueOf(k));
            else if (map.size() == cap) map.remove(order.remove(0));
            map.put(k, v);
            order.add(k);
        }
    }

    // APPROACH 2: LinkedHashMap in access order (library does the linked-list work).
    // get/put O(1)   Space O(C)
    static class LinkedHashMapLRU extends LinkedHashMap<Integer, Integer> implements Cache {
        private final int cap;
        LinkedHashMapLRU(int cap) { super(cap, 0.75f, true); this.cap = cap; }
        public int get(int k) { return getOrDefault(k, -1); }
        public void put(int k, int v) { super.put(k, v); }
        @Override protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) { return size() > cap; }
    }

    // APPROACH 3 (OPTIMAL, the expected answer): HashMap + hand-written doubly linked list.
    // get/put O(1)   Space O(C)
    static class DoublyLinkedLRU implements Cache {
        private static class Node { int key, val; Node prev, next; Node(int k, int v) { key = k; val = v; } }
        private final int cap;
        private final Map<Integer, Node> map = new HashMap<>();
        private final Node head = new Node(0, 0), tail = new Node(0, 0);   // sentinels

        DoublyLinkedLRU(int cap) { this.cap = cap; head.next = tail; tail.prev = head; }

        public int get(int k) {
            Node n = map.get(k);
            if (n == null) return -1;
            unlink(n);
            addFront(n);
            return n.val;
        }

        public void put(int k, int v) {
            Node n = map.get(k);
            if (n != null) { n.val = v; unlink(n); addFront(n); return; }
            if (map.size() == cap) {                         // evict the least recently used (just before tail)
                Node lru = tail.prev;
                unlink(lru);
                map.remove(lru.key);
            }
            n = new Node(k, v);
            map.put(k, n);
            addFront(n);
        }

        private void unlink(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }

        private void addFront(Node n) { n.next = head.next; n.prev = head; head.next.prev = n; head.next = n; }
    }

    /*
     * TIPS & TRICKS
     *  - "O(1) get AND O(1) reorder/evict" => hash map to nodes + doubly linked list. SINGLY linked cannot
     *    remove a known node in O(1) (needs the predecessor).
     *  - Sentinel head/tail: no special cases for empty list / one element.
     *  - Node must remember its key (to delete from the map on eviction).
     *  - Helper methods `unlink(node)` and `addFront(node)` make get/put 4 lines each.
     *  - Related: 460 LFU Cache (frequency buckets), 432 All O(1), 588, 705/706 Design HashSet/Map,
     *    355 Twitter, 981 Time Based KV Store, 380.
     */

    public static void main(String[] args) {
        // the classic LeetCode script, run on all three implementations
        for (Cache c : new Cache[] {new BruteForceLRU(2), new LinkedHashMapLRU(2), new DoublyLinkedLRU(2)}) {
            c.put(1, 1);
            c.put(2, 2);
            ck(1, c.get(1));
            c.put(3, 3);                 // evicts 2
            ck(-1, c.get(2));
            c.put(4, 4);                 // evicts 1
            ck(-1, c.get(1));
            ck(3, c.get(3));
            ck(4, c.get(4));
        }
        // randomised differential test against the brute force
        Random rnd = new Random(11);
        for (int cap = 1; cap <= 5; cap++) {
            Cache a = new BruteForceLRU(cap), b = new LinkedHashMapLRU(cap), c = new DoublyLinkedLRU(cap);
            for (int i = 0; i < 5000; i++) {
                int k = rnd.nextInt(8), v = rnd.nextInt(100);
                if (rnd.nextBoolean()) { a.put(k, v); b.put(k, v); c.put(k, v); }
                else { int x = a.get(k); ck(x, b.get(k)); ck(x, c.get(k)); }
            }
        }
        // updating an existing key refreshes it
        DoublyLinkedLRU u = new DoublyLinkedLRU(2);
        u.put(1, 1); u.put(2, 2); u.put(1, 10); u.put(3, 3);       // 2 evicted, not 1
        ck(10, u.get(1)); ck(-1, u.get(2));
        System.out.println("LC 146: all approaches passed");
    }

    private static void ck(int e, int g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }
}
