package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Stretch 1 of 5

import java.util.Random;

/**
 * =====================================================================================
 * Q098 | LeetCode 528 - Random Pick with Weight   [Medium]
 * Topics: Array, Math, Binary Search, Prefix Sum, Randomized
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 528 - Random Pick with Weight)
 *   https://leetcode.com/problems/random-pick-with-weight/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 0-indexed array of positive integers w where w[i] describes the weight of the i^th index.
 *
 *   You need to implement the function pickIndex(), which randomly picks an index in the range [0, w.length - 1]
 *   (inclusive) and returns it. The probability of picking an index i is w[i] / sum(w).
 *
 *   - For example, if w = [1, 3], the probability of picking index 0 is 1 / (1 + 3) = 0.25 (i.e., 25%), and the
 *     probability of picking index 1 is 3 / (1 + 3) = 0.75 (i.e., 75%).
 *
 *   Example 1:
 *
 *   Input
 *   ["Solution","pickIndex"]
 *   [[[1]],[]]
 *   Output
 *   [null,0]
 *
 *   Explanation
 *   Solution solution = new Solution([1]);
 *   solution.pickIndex(); // return 0. The only option is to return 0 since there is only one element in w.
 *
 *   Example 2:
 *
 *   Input
 *   ["Solution","pickIndex","pickIndex","pickIndex","pickIndex","pickIndex"]
 *   [[[1,3]],[],[],[],[],[]]
 *   Output
 *   [null,1,1,1,1,0]
 *
 *   Explanation
 *   Solution solution = new Solution([1, 3]);
 *   solution.pickIndex(); // return 1. It is returning the second element (index = 1) that has a probability of 3/4.
 *   solution.pickIndex(); // return 1
 *   solution.pickIndex(); // return 1
 *   solution.pickIndex(); // return 1
 *   solution.pickIndex(); // return 0. It is returning the first element (index = 0) that has a probability of 1/4.
 *
 *   Since this is a randomization problem, multiple answers are allowed.
 *   All of the following outputs can be considered correct:
 *   [null,1,1,1,1,0]
 *   [null,1,1,1,1,1]
 *   [null,1,1,1,0,0]
 *   [null,1,1,1,0,1]
 *   [null,1,0,1,0,0]
 *   ......
 *   and so on.
 *
 *   Constraints:
 *
 *   - 1 <= w.length <= 10^4
 *   - 1 <= w[i] <= 10^5
 *   - pickIndex will be called at most 10^4 times.
 *
 * PROBLEM
 *   Given weights w[0..n-1], implement pickIndex() returning index i with probability w[i] / sum(w).
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "weighted sampling = uniform number + prefix-sum lookup"
 *   Lay the weights end to end on a number line: index i owns the interval (prefix[i-1], prefix[i]].
 *   Draw ONE uniform integer r in [1, total]; the owner of r is the answer. Finding the owner is
 *   "first prefix[i] >= r" => BINARY SEARCH (lower bound) on the non-decreasing prefix array.
 *   Cost: O(n) preprocessing, O(log n) per pick. (Alias method gives O(1) per pick - mention only.)
 *
 * STEP 2: EDGE CASES
 *   - single weight -> always index 0 ; weights of 1 ; very large weights (sum fits in int by constraints,
 *     use long if not)
 *   - draw from [1, total] (inclusive) and use `>=`; off-by-one here silently skews probabilities
 *   - never mutate the input array
 */
public class S01_LC0528_RandomPickWithWeight {

    // APPROACH 1: Expand every index w[i] times into a big array, pick uniformly.
    // pick O(1)   Space O(sum(w))   - memory explosion for large weights.
    static class ExpandedSolution {
        private final int[] bag;
        private final Random rnd = new Random();
        ExpandedSolution(int[] w) {
            int total = 0;
            for (int x : w) total += x;
            bag = new int[total];
            int k = 0;
            for (int i = 0; i < w.length; i++) for (int c = 0; c < w[i]; c++) bag[k++] = i;
        }
        int pickIndex() { return bag[rnd.nextInt(bag.length)]; }
        int pickFor(int r) { return bag[r - 1]; }                // deterministic hook for tests, r in [1, total]
    }

    // APPROACH 2: Prefix sums + linear scan for the owner of r.
    // pick O(n)   Space O(n)
    static class LinearScanSolution {
        private final int[] prefix;
        private final Random rnd = new Random();
        LinearScanSolution(int[] w) {
            prefix = new int[w.length];
            int s = 0;
            for (int i = 0; i < w.length; i++) prefix[i] = s += w[i];
        }
        int pickIndex() { return pickFor(1 + rnd.nextInt(prefix[prefix.length - 1])); }
        int pickFor(int r) {
            for (int i = 0; i < prefix.length; i++) if (prefix[i] >= r) return i;
            return -1;
        }
    }

    // APPROACH 3 (OPTIMAL): Prefix sums + binary search (lower bound).
    // pick O(log n)   Space O(n)
    static class BinarySearchSolution {
        private final int[] prefix;
        private final Random rnd = new Random();
        BinarySearchSolution(int[] w) {
            prefix = new int[w.length];
            int s = 0;
            for (int i = 0; i < w.length; i++) prefix[i] = s += w[i];
        }
        int pickIndex() { return pickFor(1 + rnd.nextInt(prefix[prefix.length - 1])); }
        int pickFor(int r) {
            int lo = 0, hi = prefix.length - 1;
            while (lo < hi) {                                    // first index with prefix[idx] >= r
                int mid = lo + (hi - lo) / 2;
                if (prefix[mid] >= r) hi = mid; else lo = mid + 1;
            }
            return lo;
        }
    }

    /*
     * TIPS & TRICKS
     *  - Weighted random = ONE uniform draw over the total weight + "which bucket owns it" (prefix sums +
     *    binary search). Same trick for 497 Random Point in Non-overlapping Rectangles (weights = areas).
     *  - Be explicit about the draw range: [1, total] with `prefix >= r`, or [0, total) with `prefix > r`.
     *  - Uniform pick from a stream of unknown length => reservoir sampling (382, 398).
     *  - Unbiased random from a biased/limited source => rejection sampling (470 Rand10 using Rand7).
     *  - Related: 380 Insert Delete GetRandom O(1), 710 Random Pick with Blacklist, 478, 497, 519.
     */

    public static void main(String[] args) {
        int[][] ws = {{1}, {1, 3}, {3, 14, 1, 7}, {1, 1, 1, 1}, {5, 1, 5}, {10, 1}};
        for (int[] w : ws) {
            int total = 0;
            for (int x : w) total += x;
            ExpandedSolution a = new ExpandedSolution(w);
            LinearScanSolution b = new LinearScanSolution(w);
            BinarySearchSolution c = new BinarySearchSolution(w);
            int[] seen = new int[w.length];
            for (int r = 1; r <= total; r++) {                    // the mapping r -> index must be identical and exact
                int e = a.pickFor(r);
                if (b.pickFor(r) != e || c.pickFor(r) != e) throw new AssertionError("pickFor mismatch r=" + r);
                seen[e]++;
            }
            for (int i = 0; i < w.length; i++) if (seen[i] != w[i]) throw new AssertionError("index " + i + " owns " + seen[i] + " not " + w[i]);
            int[] freq = new int[w.length];                       // statistical sanity check of the randomised pickIndex
            int draws = 200000;
            for (int i = 0; i < draws; i++) freq[c.pickIndex()]++;
            for (int i = 0; i < w.length; i++) {
                double expected = (double) draws * w[i] / total;
                if (Math.abs(freq[i] - expected) > 5 * Math.sqrt(Math.max(expected, 1)) + 20) throw new AssertionError("distribution off for index " + i);
            }
        }
        System.out.println("LC 528: all approaches passed");
    }
}
