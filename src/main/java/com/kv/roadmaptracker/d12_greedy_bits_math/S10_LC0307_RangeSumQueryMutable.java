package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 10 of 12

import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 307 - Range Sum Query - Mutable   [Medium]
 * Topics: Array, Design, Binary Indexed Tree, Segment Tree
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/range-sum-query-mutable/)
 *   Given an integer array, support many calls of:
 *     update(index, val)   - set nums[index] = val
 *     sumRange(left, right) - sum of nums[left..right] inclusive
 *   n up to 3*10^4, up to 3*10^4 calls.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "range queries AND point updates" = FENWICK / SEGMENT TREE
 *   Plain prefix sums give O(1) queries but O(n) updates; a plain array gives O(1) updates but
 *   O(n) queries. A Fenwick tree (Binary Indexed Tree) makes BOTH O(log n).
 *   bit[i] stores the sum of a block ending at i whose length is the lowest set bit of i (i & -i).
 *     prefix(i): add bit[i], then i -= i & -i      (walk down)
 *     add(i, d): add d to bit[i], then i += i & -i (walk up)
 *
 * EDGE CASES
 *   - Fenwick is 1-indexed: store index i at position i + 1
 *   - update SETS a value: apply delta = val - nums[index] and remember the new value
 *
 * TIPS
 *   - Segment tree does the same and more (range min/max, lazy range updates) but is longer to write.
 *   - Fenwick also counts inversions / "smaller numbers after self" (LC 315) with coordinate compression.
 */
public class S10_LC0307_RangeSumQueryMutable {

    /** Approach 1 - plain array. update O(1), sumRange O(n). */
    static class Naive {
        int[] a;
        Naive(int[] nums) { a = nums.clone(); }
        void update(int i, int v) { a[i] = v; }
        int sumRange(int l, int r) { int s = 0; for (int i = l; i <= r; i++) s += a[i]; return s; }
    }

    /** Approach 2 - Fenwick tree (optimal and short). Both operations O(log n); build O(n). */
    static class NumArray {
        private final int[] bit, nums;
        private final int n;

        NumArray(int[] input) {
            n = input.length;
            nums = input.clone();
            bit = new int[n + 1];
            for (int i = 1; i <= n; i++) {                 // O(n) build: push each node to its parent
                bit[i] += nums[i - 1];
                int p = i + (i & -i);
                if (p <= n) bit[p] += bit[i];
            }
        }

        void update(int index, int val) {
            int d = val - nums[index];
            nums[index] = val;
            for (int i = index + 1; i <= n; i += i & -i) bit[i] += d;
        }

        private int prefix(int i) {                        // sum of the first i elements
            int s = 0;
            for (; i > 0; i -= i & -i) s += bit[i];
            return s;
        }

        int sumRange(int left, int right) { return prefix(right + 1) - prefix(left); }
    }

    public static void main(String[] args) {
        NumArray ex = new NumArray(new int[]{1, 3, 5});
        if (ex.sumRange(0, 2) != 9) throw new AssertionError("9");
        ex.update(1, 2);
        if (ex.sumRange(0, 2) != 8) throw new AssertionError("8");

        Random rnd = new Random(10);
        for (int round = 0; round < 200; round++) {
            int[] a = new int[1 + rnd.nextInt(30)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(201) - 100;
            NumArray f = new NumArray(a); Naive g = new Naive(a);
            for (int op = 0; op < 100; op++) {
                if (rnd.nextBoolean()) {
                    int i = rnd.nextInt(a.length), v = rnd.nextInt(201) - 100;
                    f.update(i, v); g.update(i, v);
                } else {
                    int l = rnd.nextInt(a.length), r = l + rnd.nextInt(a.length - l);
                    if (f.sumRange(l, r) != g.sumRange(l, r)) throw new AssertionError("mismatch");
                }
            }
        }
        System.out.println("LC 307: all approaches passed");
    }
}
