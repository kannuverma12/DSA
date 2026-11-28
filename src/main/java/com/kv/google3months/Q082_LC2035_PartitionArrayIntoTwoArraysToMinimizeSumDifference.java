package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q082 | LeetCode 2035 - Partition Array Into Two Arrays to Minimize Sum Difference   [Hard]
 * Topics: Array, Two Pointers, Binary Search, DP, Bit Manipulation, Meet in the Middle
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2035 - Partition Array Into Two Arrays to Minimize Sum Difference)
 *   https://leetcode.com/problems/partition-array-into-two-arrays-to-minimize-sum-difference/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums of 2 * n integers. You need to partition nums into two arrays of length n to
 *   minimize the absolute difference of the sums of the arrays. To partition nums, put each element of nums into one of
 *   the two arrays.
 *
 *   Return the minimum possible absolute difference.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: nums = [3,9,7,3]
 *   Output: 2
 *   Explanation: One optimal partition is: [3,9] and [7,3].
 *   The absolute difference between the sums of the arrays is abs((3 + 9) - (7 + 3)) = 2.
 *
 *   Example 2:
 *
 *   Input: nums = [-36,36]
 *   Output: 72
 *   Explanation: One optimal partition is: [-36] and [36].
 *   The absolute difference between the sums of the arrays is abs((-36) - (36)) = 72.
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: nums = [2,-1,0,4,-2,-9]
 *   Output: 0
 *   Explanation: One optimal partition is: [2,4,-9] and [-1,0,-2].
 *   The absolute difference between the sums of the arrays is abs((2 + 4 + -9) - (-1 + 0 + -2)) = 0.
 *
 *   Constraints:
 *
 *   - 1 <= n <= 15
 *   - nums.length == 2 * n
 *   - -10^7 <= nums[i] <= 10^7
 *
 * PROBLEM
 *   nums has 2n integers (n <= 15, values may be NEGATIVE). Split it into two arrays of length n each to
 *   MINIMISE |sum(A) - sum(B)|.   [3,9,7,3] -> 2     [-36,36] -> 72     [2,-1,0,4,-2,-9] -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- MEET IN THE MIDDLE
 *   2n = 30 elements: 2^30 subsets is too many, C(30,15) = 155M still too slow with overhead, and the
 *   usual knapsack DP fails because of negatives / huge value range. Split the array into two HALVES of
 *   n elements: each has only 2^15 = 32768 subsets. A valid partition takes `k` elements from the left
 *   half and `n - k` from the right half. With S = total sum we want a chosen subset sum T (of exactly
 *   n elements) as close as possible to S/2:
 *        diff = |S - 2T|,   T = sumLeftSubset(k elements) + sumRightSubset(n - k elements)
 *   For every k: sort the right sums with n-k elements, and for each left sum BINARY-SEARCH the right sum
 *   that brings T closest to S/2 (two pointers also works).
 *
 * STEP 2: EDGE CASES
 *   - negative numbers (so you cannot prune by "sum too large")
 *   - n = 1 ; k = 0 and k = n (empty left / empty right subsets)
 *   - use long (sums up to 15 * 10^7 * 2 are fine in int, but 2*T needs care)
 *   - the subset taking exactly n elements: lists are indexed by popcount
 */
public class Q082_LC2035_PartitionArrayIntoTwoArraysToMinimizeSumDifference {

    // APPROACH 1: Brute force - enumerate every subset of size n (bitmask over 2n bits).
    // Time O(2^(2n) * 2n)   Space O(1)      (only n <= 8 in the tests)
    static int bruteForce(int[] a) {
        int m = a.length, n = m / 2, total = 0;
        for (int x : a) total += x;
        int best = Integer.MAX_VALUE;
        for (int mask = 0; mask < (1 << m); mask++) {
            if (Integer.bitCount(mask) != n) continue;
            int t = 0;
            for (int i = 0; i < m; i++) if ((mask >> i & 1) == 1) t += a[i];
            best = Math.min(best, Math.abs(total - 2 * t));
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Meet in the middle + sort + binary search.
    // Time O(2^n * n)   Space O(2^n)
    static int meetInTheMiddle(int[] a) {
        int n = a.length / 2;
        long total = 0;
        for (int x : a) total += x;
        List<List<Long>> left = subsetSumsByCount(a, 0, n), right = subsetSumsByCount(a, n, n);
        for (List<Long> l : right) java.util.Collections.sort(l);
        long best = Long.MAX_VALUE;
        for (int k = 0; k <= n; k++) {
            List<Long> rs = right.get(n - k);                       // right subsets with n-k elements
            for (long ls : left.get(k)) {
                // want T = ls + rs closest to total/2  <=>  minimise |total - 2*(ls + rs)|
                int lo = 0, hi = rs.size() - 1;
                while (lo < hi) {                                   // first index with 2*(ls + rs) >= total
                    int mid = lo + (hi - lo) / 2;
                    if (2 * (ls + rs.get(mid)) >= total) hi = mid; else lo = mid + 1;
                }
                best = Math.min(best, Math.abs(total - 2 * (ls + rs.get(lo))));
                if (lo > 0) best = Math.min(best, Math.abs(total - 2 * (ls + rs.get(lo - 1))));
            }
        }
        return (int) best;
    }

    private static List<List<Long>> subsetSumsByCount(int[] a, int from, int n) {
        List<List<Long>> byCount = new ArrayList<>();
        for (int i = 0; i <= n; i++) byCount.add(new ArrayList<>());
        for (int mask = 0; mask < (1 << n); mask++) {
            long s = 0;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s += a[from + i];
            byCount.get(Integer.bitCount(mask)).add(s);
        }
        return byCount;
    }

    /*
     * TIPS & TRICKS
     *  - Constraint n <= 15 (so 2n = 30) is the signature of MEET IN THE MIDDLE: split in half, enumerate
     *    2^(N/2) each side, combine with sorting + binary search / two pointers.
     *  - Index half-subsets by SIZE (popcount) when the problem fixes the cardinality.
     *  - Negatives kill the knapsack DP and pruning; MITM does not care.
     *  - Related: 805 Split Array With Same Average, 1755 Closest Subsequence Sum, 416 (DP version for
     *    non-negative small values), 494, 956 Tallest Billboard, 474.
     */

    public static void main(String[] args) {
        int[][] t = {{3, 9, 7, 3}, {-36, 36}, {2, -1, 0, 4, -2, -9}, {1, 2}, {5, 5, 5, 5}, {-5, -3, 4, 8}, {1, 100, 1, 100, 1, 100}, {7, -3, 2, 9, -8, 1, 4, 6}};
        int[] e = {2, 72, 0, 1, 0, 2, 99, -1};
        for (int i = 0; i < t.length; i++) {
            int bf = bruteForce(t[i]);
            ck("bruteForce vs known", e[i] == -1 ? bf : e[i], bf);
            ck("meetInTheMiddle", bf, meetInTheMiddle(t[i]));
        }
        java.util.Random rnd = new java.util.Random(5);                 // random differential test, n up to 6
        for (int it = 0; it < 300; it++) {
            int[] a = new int[2 * (1 + rnd.nextInt(6))];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(41) - 20;
            ck("random", bruteForce(a), meetInTheMiddle(a));
        }
        System.out.println("LC 2035: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
