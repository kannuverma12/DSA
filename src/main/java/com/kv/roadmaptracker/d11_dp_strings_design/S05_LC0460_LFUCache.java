package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Stretch 5 of 5

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Random;

/**
 * =====================================================================================
 * Q125 | LeetCode 460 - LFU Cache   [Hard]
 * Topics: Hash Table, Linked List, Design, Doubly Linked List
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 460 - LFU Cache)
 *   https://leetcode.com/problems/lfu-cache/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Design and implement a data structure for a Least Frequently Used (LFU) cache.
 *
 *   Implement the LFUCache class:
 *
 *   - LFUCache(int capacity) Initializes the object with the capacity of the data structure.
 *   - int get(int key) Gets the value of the key if the key exists in the cache. Otherwise, returns -1.
 *   - void put(int key, int value) Update the value of the key if present, or inserts the key if not already present. When
 *     the cache reaches its capacity, it should invalidate and remove the least frequently used key before inserting a new
 *     item. For this problem, when there is a tie (i.e., two or more keys with the same frequency), the least recently
 *     used key would be invalidated.
 *
 *   To determine the least frequently used key, a use counter is maintained for each key in the cache. The key with the
 *   smallest use counter is the least frequently used key.
 *
 *   When a key is first inserted into the cache, its use counter is set to 1 (due to the put operation). The use counter
 *   for a key in the cache is incremented either a get or put operation is called on it.
 *
 *   The functions get and put must each run in O(1) average time complexity.
 *
 *   Example 1:
 *
 *   Input
 *   ["LFUCache", "put", "put", "get", "put", "get", "get", "put", "get", "get", "get"]
 *   [[2], [1, 1], [2, 2], [1], [3, 3], [2], [3], [4, 4], [1], [3], [4]]
 *   Output
 *   [null, null, null, 1, null, -1, 3, null, -1, 3, 4]
 *
 *   Explanation
 *   // cnt(x) = the use counter for key x
 *   // cache=[] will show the last used order for tiebreakers (leftmost element is  most recent)
 *   LFUCache lfu = new LFUCache(2);
 *   lfu.put(1, 1);   // cache=[1,_], cnt(1)=1
 *   lfu.put(2, 2);   // cache=[2,1], cnt(2)=1, cnt(1)=1
 *   lfu.get(1);      // return 1
 *                    // cache=[1,2], cnt(2)=1, cnt(1)=2
 *   lfu.put(3, 3);   // 2 is the LFU key because cnt(2)=1 is the smallest, invalidate 2.
 *                    // cache=[3,1], cnt(3)=1, cnt(1)=2
 *   lfu.get(2);      // return -1 (not found)
 *   lfu.get(3);      // return 3
 *                    // cache=[3,1], cnt(3)=2, cnt(1)=2
 *   lfu.put(4, 4);   // Both 1 and 3 have the same cnt, but 1 is LRU, invalidate 1.
 *                    // cache=[4,3], cnt(4)=1, cnt(3)=2
 *   lfu.get(1);      // return -1 (not found)
 *   lfu.get(3);      // return 3
 *                    // cache=[3,4], cnt(4)=1, cnt(3)=3
 *   lfu.get(4);      // return 4
 *                    // cache=[4,3], cnt(4)=2, cnt(3)=3
 *
 *   Constraints:
 *
 *   - 1 <= capacity <= 10^4
 *   - 0 <= key <= 10^5
 *   - 0 <= value <= 10^9
 *   - At most 2 * 10^5 calls will be made to get and put.
 *
 * PROBLEM
 *   Least Frequently Used cache of capacity C:
 *     get(key)       -> value or -1 ; the key's USE COUNT increases
 *     put(key, val)  -> insert/update (also counts as a use). If full, evict the key with the LOWEST use
 *                       count; ties broken by LEAST RECENTLY used among them.
 *   Both operations in O(1) average. Capacity 0 is possible (nothing is ever stored).
 *
 * STEP 1: RECOGNISE THE PATTERN  -- LRU (Q076) + FREQUENCY BUCKETS
 *   Keep, for every frequency f, an insertion-ordered set of keys with that frequency (oldest first):
 *   a Map<freq, LinkedHashSet<key>>. Maintain `minFreq`.
 *     touch(key): remove it from bucket[f], add it to bucket[f+1]; if bucket[f] became empty and
 *                 f == minFreq then minFreq++.
 *     evict     : take the FIRST key of bucket[minFreq] (least recently used among the least frequent).
 *     insert new: minFreq = 1.
 *   LinkedHashSet gives O(1) add/remove and ordered iteration; the manual alternative is a doubly linked
 *   list per frequency (what the 'official' solutions draw).
 *
 * STEP 2: EDGE CASES
 *   - capacity == 0 -> put is a no-op ; get always -1
 *   - put on an EXISTING key updates the value AND increments the frequency (no eviction)
 *   - minFreq reset to 1 on a new insertion (only AFTER evicting, since evicting uses the OLD minFreq)
 *   - tie-breaking by recency within the lowest frequency
 */
public class S05_LC0460_LFUCache {

    interface Cache { int get(int key); void put(int key, int value); }

    // APPROACH 1: Brute force - store (value, freq, lastUsedTick); scan for the eviction victim.
    // get O(1)   put O(n) on eviction   Space O(C)
    static class BruteForceLFU implements Cache {
        private final int cap;
        private long tick = 0;
        private final Map<Integer, long[]> map = new HashMap<>();          // key -> {value, freq, lastUsed}
        BruteForceLFU(int cap) { this.cap = cap; }
        public int get(int k) {
            long[] e = map.get(k);
            if (e == null) return -1;
            e[1]++;
            e[2] = ++tick;
            return (int) e[0];
        }
        public void put(int k, int v) {
            if (cap == 0) return;
            long[] e = map.get(k);
            if (e != null) { e[0] = v; e[1]++; e[2] = ++tick; return; }
            if (map.size() == cap) {
                int victim = -1;
                for (Map.Entry<Integer, long[]> en : map.entrySet()) {
                    long[] x = en.getValue();
                    if (victim == -1 || x[1] < map.get(victim)[1] || (x[1] == map.get(victim)[1] && x[2] < map.get(victim)[2])) victim = en.getKey();
                }
                map.remove(victim);
            }
            map.put(k, new long[] {v, 1, ++tick});
        }
    }

    // APPROACH 2 (OPTIMAL): key->(value,freq) map + freq->LinkedHashSet buckets + minFreq. All O(1).
    // Time O(1) per operation   Space O(C)
    static class LFUCache implements Cache {
        private final int cap;
        private int minFreq = 0;
        private final Map<Integer, Integer> values = new HashMap<>();
        private final Map<Integer, Integer> freq = new HashMap<>();
        private final Map<Integer, LinkedHashSet<Integer>> buckets = new HashMap<>();

        LFUCache(int cap) { this.cap = cap; }

        public int get(int key) {
            if (!values.containsKey(key)) return -1;
            touch(key);
            return values.get(key);
        }

        public void put(int key, int value) {
            if (cap == 0) return;
            if (values.containsKey(key)) { values.put(key, value); touch(key); return; }
            if (values.size() == cap) evict();
            values.put(key, value);
            freq.put(key, 1);
            buckets.computeIfAbsent(1, f -> new LinkedHashSet<>()).add(key);
            minFreq = 1;                                                   // a brand-new key always has the lowest frequency
        }

        private void touch(int key) {
            int f = freq.get(key);
            LinkedHashSet<Integer> bucket = buckets.get(f);
            bucket.remove(key);
            if (bucket.isEmpty()) { buckets.remove(f); if (minFreq == f) minFreq++; }
            freq.put(key, f + 1);
            buckets.computeIfAbsent(f + 1, x -> new LinkedHashSet<>()).add(key);
        }

        private void evict() {
            LinkedHashSet<Integer> bucket = buckets.get(minFreq);
            Iterator<Integer> it = bucket.iterator();
            int victim = it.next();                                        // oldest key among the least frequent
            it.remove();
            if (bucket.isEmpty()) buckets.remove(minFreq);
            values.remove(victim);
            freq.remove(victim);
        }
    }

    /*
     * TIPS & TRICKS
     *  - LFU = LRU applied INSIDE each frequency bucket. Three maps/structures: key->value, key->freq,
     *    freq->ordered-set-of-keys, plus a minFreq integer.
     *  - minFreq maintenance: bump it only when the bucket you just emptied was the minimum; reset to 1 on
     *    every new insert (after evicting).
     *  - Update on `put` of an existing key counts as a use, like `get`.
     *  - Java shortcut: LinkedHashSet (O(1) remove + iteration order); the interview-grade alternative is a
     *    doubly linked list per frequency.
     *  - Related: 146 LRU Cache, 432 All O(1) Data Structure, 895 Maximum Frequency Stack, 588, 1244.
     */

    public static void main(String[] args) {
        LFUCache c = new LFUCache(2);                                      // the classic LeetCode script
        c.put(1, 1);
        c.put(2, 2);
        ck(1, c.get(1));
        c.put(3, 3);                                                       // evicts key 2 (freq 1, older than 3)
        ck(-1, c.get(2));
        ck(3, c.get(3));
        c.put(4, 4);                                                       // evicts key 1 (freq 2 vs 3's freq 2, 1 is older)
        ck(-1, c.get(1));
        ck(3, c.get(3));
        ck(4, c.get(4));

        LFUCache zero = new LFUCache(0);
        zero.put(0, 0);
        ck(-1, zero.get(0));

        Random rnd = new Random(5);
        for (int cap = 0; cap <= 6; cap++) {                               // differential test against the brute force
            Cache a = new BruteForceLFU(cap), b = new LFUCache(cap);
            for (int i = 0; i < 20000; i++) {
                int k = rnd.nextInt(10), v = rnd.nextInt(1000);
                if (rnd.nextInt(5) < 2) { a.put(k, v); b.put(k, v); }
                else ck(a.get(k), b.get(k));
            }
        }
        System.out.println("LC 460: all approaches passed");
    }

    private static void ck(int e, int g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }
}
