package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Core 7 of 7

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q072 | LeetCode 380 - Insert Delete GetRandom O(1)   [Medium]
 * Topics: Array, Hash Table, Math, Design, Randomized
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 380 - Insert Delete GetRandom O(1))
 *   https://leetcode.com/problems/insert-delete-getrandom-o1/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Implement the RandomizedSet class:
 *
 *   - RandomizedSet() Initializes the RandomizedSet object.
 *   - bool insert(int val) Inserts an item val into the set if not present. Returns true if the item was not present,
 *     false otherwise.
 *
 *   - bool remove(int val) Removes an item val from the set if present. Returns true if the item was present, false
 *     otherwise.
 *
 *   - int getRandom() Returns a random element from the current set of elements (it's guaranteed that at least one element
 *     exists when this method is called). Each element must have the same probability of being returned.
 *
 *   You must implement the functions of the class such that each function works in average O(1) time complexity.
 *
 *   Example 1:
 *
 *   Input
 *   ["RandomizedSet", "insert", "remove", "insert", "getRandom", "remove", "insert", "getRandom"]
 *   [[], [1], [2], [2], [], [1], [2], []]
 *   Output
 *   [null, true, false, true, 2, true, false, 2]
 *
 *   Explanation
 *   RandomizedSet randomizedSet = new RandomizedSet();
 *   randomizedSet.insert(1); // Inserts 1 to the set. Returns true as 1 was inserted successfully.
 *   randomizedSet.remove(2); // Returns false as 2 does not exist in the set.
 *   randomizedSet.insert(2); // Inserts 2 to the set, returns true. Set now contains [1,2].
 *   randomizedSet.getRandom(); // getRandom() should return either 1 or 2 randomly.
 *   randomizedSet.remove(1); // Removes 1 from the set, returns true. Set now contains [2].
 *   randomizedSet.insert(2); // 2 was already in the set, so return false.
 *   randomizedSet.getRandom(); // Since 2 is the only number in the set, getRandom() will always return 2.
 *
 *   Constraints:
 *
 *   - -2^31 <= val <= 2^31 - 1
 *   - At most 2 * 10^5 calls will be made to insert, remove, and getRandom.
 *   - There will be at least one element in the data structure when getRandom is called.
 *
 * PROBLEM
 *   Design RandomizedSet with insert(val), remove(val), getRandom() - each in AVERAGE O(1);
 *   getRandom returns a uniformly random existing element.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- COMBINE TWO DATA STRUCTURES
 *   HashSet: O(1) insert/remove/contains but no random access.
 *   ArrayList: O(1) random access but O(n) remove.
 *   Fuse them: keep the values in an ARRAY LIST (for random index) plus a HASH MAP value -> index.
 *   REMOVAL TRICK: swap the element with the LAST one, update the moved element's index in the map,
 *   then drop the last slot - O(1), order is irrelevant.
 *
 * STEP 2: EDGE CASES
 *   - inserting a duplicate returns false ; removing a missing value returns false
 *   - removing the LAST element (swap with itself) - update the map in the right order, then delete
 *   - getRandom after removals must stay uniform (list is dense, no holes)
 *   - the problem guarantees getRandom is called on a non-empty set
 */
public class C07_LC0380_InsertDeleteGetRandomO1 {

    // APPROACH 1: Naive - HashSet + convert to a list on every getRandom.
    // insert/remove O(1), getRandom O(n)
    static class NaiveRandomizedSet {
        private final Set<Integer> set = new HashSet<>();
        private final Random rnd = new Random();
        boolean insert(int v) { return set.add(v); }
        boolean remove(int v) { return set.remove(v); }
        int getRandom() { return new ArrayList<>(set).get(rnd.nextInt(set.size())); }
    }

    // APPROACH 2 (OPTIMAL): ArrayList + HashMap<value, index>, swap-with-last on removal.
    // Time O(1) average per operation   Space O(n)
    static class RandomizedSet {
        private final List<Integer> vals = new ArrayList<>();
        private final Map<Integer, Integer> index = new HashMap<>();
        private final Random rnd = new Random();

        boolean insert(int v) {
            if (index.containsKey(v)) return false;
            index.put(v, vals.size());
            vals.add(v);
            return true;
        }

        boolean remove(int v) {
            Integer i = index.get(v);
            if (i == null) return false;
            int last = vals.get(vals.size() - 1);
            vals.set(i, last);                       // move the last value into the hole
            index.put(last, i);                      // (when v == last this is overwritten by remove below)
            vals.remove(vals.size() - 1);
            index.remove(v);
            return true;
        }

        int getRandom() { return vals.get(rnd.nextInt(vals.size())); }

        int size() { return vals.size(); }
    }

    /*
     * TIPS & TRICKS
     *  - "O(1) random access AND O(1) delete" => array + index map + SWAP WITH LAST.
     *  - Order of operations in remove: write the moved value, update its index, THEN remove the old key
     *    (so that v == last still ends with v absent).
     *  - Duplicates allowed (381): map value -> LinkedHashSet/Set of indices.
     *  - Weighted randomness (528): prefix sums + binary search. Reservoir sampling (382, 398) for streams.
     *  - Related: 381, 528 Random Pick with Weight, 710, 398, 382, 146 LRU, 460 LFU, 981.
     */

    public static void main(String[] args) {
        RandomizedSet s = new RandomizedSet();
        ck(true, s.insert(1));
        ck(false, s.remove(2));
        ck(true, s.insert(2));
        int r = s.getRandom();
        if (r != 1 && r != 2) throw new AssertionError("random out of set");
        ck(true, s.remove(1));
        ck(false, s.insert(2));
        ck(2, s.getRandom());
        ck(false, s.remove(1));
        ck(true, s.remove(2));
        ck(0, s.size());

        // stress: compare against a plain HashSet, and check getRandom always returns a member
        Random rnd = new Random(7);
        RandomizedSet fast = new RandomizedSet();
        NaiveRandomizedSet slow = new NaiveRandomizedSet();
        Set<Integer> truth = new HashSet<>();
        for (int i = 0; i < 20000; i++) {
            int v = rnd.nextInt(50), op = rnd.nextInt(3);
            if (op == 0) { ck(truth.add(v), fast.insert(v)); slow.insert(v); }
            else if (op == 1) { ck(truth.remove(v), fast.remove(v)); slow.remove(v); }
            else if (!truth.isEmpty()) {
                if (!truth.contains(fast.getRandom()) || !truth.contains(slow.getRandom())) throw new AssertionError("getRandom not a member");
            }
            if (fast.size() != truth.size()) throw new AssertionError("size mismatch");
        }
        // uniformity sanity check on 4 elements
        RandomizedSet u = new RandomizedSet();
        for (int i = 0; i < 4; i++) u.insert(i);
        int[] hits = new int[4];
        for (int i = 0; i < 40000; i++) hits[u.getRandom()]++;
        for (int h : hits) if (h < 8000 || h > 12000) throw new AssertionError("not uniform: " + java.util.Arrays.toString(hits));
        System.out.println("LC 380: all approaches passed");
    }

    private static void ck(boolean e, boolean g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }

    private static void ck(int e, int g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }
}
