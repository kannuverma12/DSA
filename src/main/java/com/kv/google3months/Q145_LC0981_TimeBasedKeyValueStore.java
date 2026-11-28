package com.kv.google3months;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q145 | LeetCode 981 - Time Based Key-Value Store   [Medium]
 * Topics: Hash Table, String, Binary Search, Design
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 981 - Time Based Key-Value Store)
 *   https://leetcode.com/problems/time-based-key-value-store/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Design a time-based key-value data structure that can store multiple values for the same key at different time stamps
 *   and retrieve the key's value at a certain timestamp.
 *
 *   Implement the TimeMap class:
 *
 *   - TimeMap() Initializes the object of the data structure.
 *   - void set(String key, String value, int timestamp) Stores the key key with the value value at the given time
 *     timestamp.
 *
 *   - String get(String key, int timestamp) Returns a value such that set was called previously, with timestamp_prev <=
 *     timestamp. If there are multiple such values, it returns the value associated with the largest timestamp_prev. If
 *     there are no values, it returns "".
 *
 *   Example 1:
 *
 *   Input
 *   ["TimeMap", "set", "get", "get", "set", "get", "get"]
 *   [[], ["foo", "bar", 1], ["foo", 1], ["foo", 3], ["foo", "bar2", 4], ["foo", 4], ["foo", 5]]
 *   Output
 *   [null, null, "bar", "bar", null, "bar2", "bar2"]
 *
 *   Explanation
 *   TimeMap timeMap = new TimeMap();
 *   timeMap.set("foo", "bar", 1);  // store the key "foo" and value "bar" along with timestamp = 1.
 *   timeMap.get("foo", 1);         // return "bar"
 *   timeMap.get("foo", 3);         // return "bar", since there is no value corresponding to foo at timestamp 3 and
 *   timestamp 2, then the only value is at timestamp 1 is "bar".
 *   timeMap.set("foo", "bar2", 4); // store the key "foo" and value "bar2" along with timestamp = 4.
 *   timeMap.get("foo", 4);         // return "bar2"
 *   timeMap.get("foo", 5);         // return "bar2"
 *
 *   Constraints:
 *
 *   - 1 <= key.length, value.length <= 100
 *   - key and value consist of lowercase English letters and digits.
 *   - 1 <= timestamp <= 10^7
 *   - All the timestamps timestamp of set are strictly increasing.
 *   - At most 2 * 10^5 calls will be made to set and get.
 *
 * PROBLEM
 *   Design a store where a key can have multiple values at different times:
 *     set(key, value, timestamp)   store the value at that time (timestamps for the SAME key strictly increase)
 *     get(key, timestamp)          the value stored with the LARGEST timestamp_prev <= timestamp, or "" if none
 *
 * STEP 1: RECOGNISE THE PATTERN  -- hash map of key -> time-sorted history + BINARY SEARCH (floor)
 *   Because set() timestamps arrive in increasing order per key, each key's history is naturally SORTED.
 *   get() = "largest timestamp <= t" = floor / upper-bound minus one -> binary search O(log m).
 *   Two idiomatic Java forms: a parallel list per key with a hand-written binary search, or a TreeMap per
 *   key with floorEntry (the library does the search; inserts cost O(log m) instead of O(1)).
 *
 * STEP 2: EDGE CASES
 *   - get before the first timestamp -> "" ; unknown key -> ""
 *   - exact timestamp match returns that value ; timestamp far in the future returns the latest value
 *   - the search is "last index with time <= t" (upper bound - 1), not an exact-match search
 *   - set with a non-increasing timestamp is out of contract (do not rely on it)
 */
public class Q145_LC0981_TimeBasedKeyValueStore {

    interface Store { void set(String key, String value, int timestamp); String get(String key, int timestamp); }

    // APPROACH 1: Brute force - linear scan of the key's history for the best timestamp.
    // set O(1)   get O(m)
    static class LinearScanStore implements Store {
        private final Map<String, List<int[]>> times = new HashMap<>();      // key -> list of {timestamp, index into values}
        private final List<String> values = new ArrayList<>();
        public void set(String k, String v, int t) { times.computeIfAbsent(k, x -> new ArrayList<>()).add(new int[] {t, values.size()}); values.add(v); }
        public String get(String k, int t) {
            List<int[]> h = times.get(k);
            if (h == null) return "";
            String best = "";
            int bestTime = -1;
            for (int[] e : h) if (e[0] <= t && e[0] > bestTime) { bestTime = e[0]; best = values.get(e[1]); }
            return best;
        }
    }

    // APPROACH 2 (OPTIMAL): Per-key sorted lists + binary search for the last timestamp <= t.
    // set O(1)   get O(log m)   Space O(total entries)
    static class BinarySearchStore implements Store {
        private final Map<String, List<Integer>> times = new HashMap<>();
        private final Map<String, List<String>> vals = new HashMap<>();
        public void set(String k, String v, int t) {
            times.computeIfAbsent(k, x -> new ArrayList<>()).add(t);
            vals.computeIfAbsent(k, x -> new ArrayList<>()).add(v);
        }
        public String get(String k, int t) {
            List<Integer> ts = times.get(k);
            if (ts == null) return "";
            int lo = 0, hi = ts.size();                                       // first index with time > t
            while (lo < hi) { int mid = lo + (hi - lo) / 2; if (ts.get(mid) <= t) lo = mid + 1; else hi = mid; }
            return lo == 0 ? "" : vals.get(k).get(lo - 1);
        }
    }

    // APPROACH 3: TreeMap per key (floorEntry). Handles out-of-order timestamps too.
    // set O(log m)   get O(log m)
    static class TreeMapStore implements Store {
        private final Map<String, TreeMap<Integer, String>> map = new HashMap<>();
        public void set(String k, String v, int t) { map.computeIfAbsent(k, x -> new TreeMap<>()).put(t, v); }
        public String get(String k, int t) {
            TreeMap<Integer, String> tm = map.get(k);
            if (tm == null) return "";
            Map.Entry<Integer, String> e = tm.floorEntry(t);
            return e == null ? "" : e.getValue();
        }
    }

    /*
     * TIPS & TRICKS
     *  - "Value as of time t" with append-only increasing timestamps => keep history sorted and binary search for
     *    the LAST entry <= t (upper bound minus one). No need for a TreeMap unless inserts can be out of order.
     *  - get exact-or-previous = floor; exact-or-next = ceiling. Memorise the mapping to TreeMap methods.
     *  - Related: 729 My Calendar I, 1146 Snapshot Array (same structure with snapshot ids), 362 Design Hit
     *    Counter, 2276, 2034 Stock Price Fluctuation, 146, 460.
     */

    public static void main(String[] args) {
        for (Store s : new Store[] {new LinearScanStore(), new BinarySearchStore(), new TreeMapStore()}) {   // the LeetCode script
            s.set("foo", "bar", 1);
            ck("bar", s.get("foo", 1));
            ck("bar", s.get("foo", 3));
            s.set("foo", "bar2", 4);
            ck("bar2", s.get("foo", 4));
            ck("bar2", s.get("foo", 5));
            ck("", s.get("foo", 0));
            ck("", s.get("missing", 10));
        }
        Random rnd = new Random(3);
        for (int round = 0; round < 100; round++) {                       // differential test: increasing set times, random gets
            Store a = new LinearScanStore(), b = new BinarySearchStore(), c = new TreeMapStore();
            int[] clock = new int[4];
            for (int step = 0; step < 300; step++) {
                String key = "k" + rnd.nextInt(4);
                int idx = key.charAt(1) - '0';
                if (rnd.nextBoolean()) {
                    clock[idx] += 1 + rnd.nextInt(5);
                    String v = "v" + rnd.nextInt(1000);
                    a.set(key, v, clock[idx]); b.set(key, v, clock[idx]); c.set(key, v, clock[idx]);
                } else {
                    int t = rnd.nextInt(clock[idx] + 6);
                    String e = a.get(key, t);
                    ck(e, b.get(key, t));
                    ck(e, c.get(key, t));
                }
            }
        }
        System.out.println("LC 981: all approaches passed");
    }

    private static void ck(String e, String g) { if (!e.equals(g)) throw new AssertionError("expected \"" + e + "\" got \"" + g + "\""); }
}
