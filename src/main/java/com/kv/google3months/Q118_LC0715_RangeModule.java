package com.kv.google3months;

import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q118 | LeetCode 715 - Range Module   [Hard]
 * Topics: Design, Segment Tree, Ordered Set (TreeMap), Intervals
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 715 - Range Module)
 *   https://leetcode.com/problems/range-module/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A Range Module is a module that tracks ranges of numbers. Design a data structure to track the ranges represented as
 *   half-open intervals and query about them.
 *
 *   A half-open interval [left, right) denotes all the real numbers x where left <= x < right.
 *
 *   Implement the RangeModule class:
 *
 *   - RangeModule() Initializes the object of the data structure.
 *   - void addRange(int left, int right) Adds the half-open interval [left, right), tracking every real number in that
 *     interval. Adding an interval that partially overlaps with currently tracked numbers should add any numbers in the
 *     interval [left, right) that are not already tracked.
 *
 *   - boolean queryRange(int left, int right) Returns true if every real number in the interval [left, right) is currently
 *     being tracked, and false otherwise.
 *
 *   - void removeRange(int left, int right) Stops tracking every real number currently being tracked in the half-open
 *     interval [left, right).
 *
 *   Example 1:
 *
 *   Input
 *   ["RangeModule", "addRange", "removeRange", "queryRange", "queryRange", "queryRange"]
 *   [[], [10, 20], [14, 16], [10, 14], [13, 15], [16, 17]]
 *   Output
 *   [null, null, null, true, false, true]
 *
 *   Explanation
 *   RangeModule rangeModule = new RangeModule();
 *   rangeModule.addRange(10, 20);
 *   rangeModule.removeRange(14, 16);
 *   rangeModule.queryRange(10, 14); // return True,(Every number in [10, 14) is being tracked)
 *   rangeModule.queryRange(13, 15); // return False,(Numbers like 14, 14.03, 14.17 in [13, 15) are not being tracked)
 *   rangeModule.queryRange(16, 17); // return True, (The number 16 in [16, 17) is still being tracked, despite the remove
 *   operation)
 *
 *   Constraints:
 *
 *   - 1 <= left < right <= 10^9
 *   - At most 10^4 calls will be made to addRange, queryRange, and removeRange.
 *
 * PROBLEM
 *   Track ranges of numbers as HALF-OPEN intervals [left, right):
 *     addRange(l, r)     start tracking every number in [l, r)  (merging with tracked ranges)
 *     queryRange(l, r)   true iff EVERY number in [l, r) is tracked
 *     removeRange(l, r)  stop tracking every number in [l, r)
 *   Coordinates go up to 10^9, so you cannot use an array.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- keep a SORTED set of DISJOINT intervals (TreeMap: start -> end)
 *   Invariant: stored intervals never overlap or touch (touching ones are merged).
 *     add    : find every interval overlapping or touching [l, r), delete them, insert the union
 *     remove : find intervals overlapping [l, r), cut off the covered parts (leaving up to two remnants)
 *     query  : the interval with the greatest start <= l (floorEntry) must cover up to r
 *   Each call touches O(log n) + (#intervals it removes, amortised O(1) since each is created once).
 *   Alternative: a DYNAMIC SEGMENT TREE with lazy assign (works, heavier). Brute force: a boolean array
 *   (only valid for a tiny coordinate range) - used here as the correctness oracle.
 *
 * STEP 2: EDGE CASES
 *   - half-open semantics: adding [1,3) and [3,5) must MERGE into [1,5) (touching)
 *   - removing the middle of an interval splits it in two ; removing an exact interval deletes it
 *   - query on an empty module ; query that spans two separate intervals (false)
 *   - add that swallows many existing intervals at once
 */
public class Q118_LC0715_RangeModule {

    // APPROACH 1: Boolean array over a small coordinate range (oracle / baseline).
    // add/remove/query O(r - l)   Space O(range)
    static class ArrayRangeModule {
        private final boolean[] on;
        ArrayRangeModule(int size) { on = new boolean[size]; }
        void addRange(int l, int r) { for (int i = l; i < r; i++) on[i] = true; }
        boolean queryRange(int l, int r) { for (int i = l; i < r; i++) if (!on[i]) return false; return true; }
        void removeRange(int l, int r) { for (int i = l; i < r; i++) on[i] = false; }
    }

    // APPROACH 2 (OPTIMAL, expected): TreeMap of disjoint intervals.
    // add/remove O(log n + k)   query O(log n)   Space O(n)
    static class RangeModule {
        private final TreeMap<Integer, Integer> map = new TreeMap<>();     // start -> end (exclusive)

        void addRange(int l, int r) {
            Map.Entry<Integer, Integer> e = map.floorEntry(l);              // interval starting at or before l that reaches l
            if (e != null && e.getValue() >= l) { l = e.getKey(); r = Math.max(r, e.getValue()); map.remove(e.getKey()); }
            e = map.ceilingEntry(l);
            while (e != null && e.getKey() <= r) {                          // swallow every interval that starts inside [l, r]
                r = Math.max(r, e.getValue());
                map.remove(e.getKey());
                e = map.ceilingEntry(l);
            }
            map.put(l, r);
        }

        boolean queryRange(int l, int r) {
            Map.Entry<Integer, Integer> e = map.floorEntry(l);
            return e != null && e.getValue() >= r;
        }

        void removeRange(int l, int r) {
            Map.Entry<Integer, Integer> e = map.lowerEntry(l);               // an interval starting BEFORE l may stick into [l, r)
            if (e != null && e.getValue() > l) {
                int end = e.getValue();
                map.put(e.getKey(), l);                                      // keep the left remnant
                if (end > r) map.put(r, end);                                // and the right remnant if it extends past r
            }
            e = map.ceilingEntry(l);
            while (e != null && e.getKey() < r) {
                map.remove(e.getKey());
                if (e.getValue() > r) map.put(r, e.getValue());              // keep the part beyond r
                e = map.ceilingEntry(l);
            }
        }
    }

    /*
     * TIPS & TRICKS
     *  - "Set of intervals with add/remove/query" => TreeMap<start, end> of DISJOINT intervals; use floorEntry /
     *    lowerEntry / ceilingEntry to find neighbours, and maintain the "merged, non-touching" invariant.
     *  - Draw the cases for remove: the interval that starts before l may leave a LEFT remnant and a RIGHT remnant.
     *  - Half-open intervals make "touching" merge cleanly (end == next start).
     *  - A segment tree with lazy assignment solves it too; TreeMap is far less code.
     *  - Related: 56 Merge Intervals, 57 Insert Interval, 352 Data Stream as Disjoint Intervals,
     *    729/731/732 My Calendar I-III, 699 Falling Squares, 218 The Skyline Problem, 1943.
     */

    public static void main(String[] args) {
        RangeModule m = new RangeModule();                                   // the classic LeetCode script
        m.addRange(10, 20);
        m.removeRange(14, 16);
        ck(true, m.queryRange(10, 14));
        ck(false, m.queryRange(13, 15));
        ck(true, m.queryRange(16, 17));

        m = new RangeModule();                                               // touching ranges merge
        m.addRange(1, 3);
        m.addRange(3, 5);
        ck(true, m.queryRange(1, 5));

        Random rnd = new Random(2024);                                       // differential test against the boolean array
        for (int round = 0; round < 300; round++) {
            RangeModule fast = new RangeModule();
            ArrayRangeModule slow = new ArrayRangeModule(60);
            for (int step = 0; step < 200; step++) {
                int l = rnd.nextInt(58), r = l + 1 + rnd.nextInt(60 - l - 1 > 0 ? 60 - l - 1 : 1);
                if (r > 60) r = 60;
                switch (rnd.nextInt(3)) {
                    case 0: fast.addRange(l, r); slow.addRange(l, r); break;
                    case 1: fast.removeRange(l, r); slow.removeRange(l, r); break;
                    default: ck(slow.queryRange(l, r), fast.queryRange(l, r));
                }
            }
        }
        System.out.println("LC 715: all approaches passed");
    }

    private static void ck(boolean e, boolean g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }
}
