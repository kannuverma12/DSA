package com.kv.google3months;

import java.util.Collections;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q017 | LeetCode 2333 - Minimum Sum of Squared Difference   [Medium]
 * Topics: Array, Binary Search, Greedy, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2333 - Minimum Sum of Squared Difference)
 *   https://leetcode.com/problems/minimum-sum-of-squared-difference/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given two positive 0-indexed integer arrays nums1 and nums2, both of length n.
 *
 *   The sum of squared difference of arrays nums1 and nums2 is defined as the sum of (nums1[i] - nums2[i])^2 for each 0 <=
 *   i < n.
 *
 *   You are also given two non-negative integers k1 and k2. You can modify any of the elements of nums1 by +1 or -1 at
 *   most k1 times. Similarly, you can modify any of the elements of nums2 by +1 or -1 at most k2 times.
 *
 *   Return the minimum sum of squared difference after modifying array nums1 at most k1 times and modifying array nums2 at
 *   most k2 times.
 *
 *   Note: You are allowed to modify the array elements to become negative integers.
 *
 *   Example 1:
 *
 *   Input: nums1 = [1,2,3,4], nums2 = [2,10,20,19], k1 = 0, k2 = 0
 *   Output: 579
 *   Explanation: The elements in nums1 and nums2 cannot be modified because k1 = 0 and k2 = 0.
 *   The sum of square difference will be: (1 - 2)2 + (2 - 10)2 + (3 - 20)2 + (4 - 19)2 = 579.
 *
 *   Example 2:
 *
 *   Input: nums1 = [1,4,10,12], nums2 = [5,8,6,9], k1 = 1, k2 = 1
 *   Output: 43
 *   Explanation: One way to obtain the minimum sum of square difference is:
 *   - Increase nums1[0] once.
 *   - Increase nums2[2] once.
 *   The minimum of the sum of square difference will be:
 *   (2 - 5)2 + (4 - 8)2 + (10 - 7)2 + (12 - 9)2 = 43.
 *   Note that, there are other ways to obtain the minimum of the sum of square difference, but there is no way to obtain a
 *   sum smaller than 43.
 *
 *   Constraints:
 *
 *   - n == nums1.length == nums2.length
 *   - 1 <= n <= 10^5
 *   - 0 <= nums1[i], nums2[i] <= 10^5
 *   - 0 <= k1, k2 <= 10^9
 *
 * PROBLEM
 *   nums1, nums2 (same length), budgets k1, k2. One operation: +/-1 on any element of nums1
 *   (k1 times total) or nums2 (k2 times total). Minimise sum((nums1[i]-nums2[i])^2).
 *   Changing either array by 1 changes |diff| by 1, so the budgets merge: k = k1 + k2.
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Reduce to d[i] = |a[i]-b[i]|; we own k "decrements" (never below 0). Minimise sum d^2 =>
 *   GREEDY: always shave the LARGEST d (square is convex; lowering d saves 2d-1, biggest for big d).
 *   k can be 1e9, so simulate in bulk by LEVELS (counting) rather than one step at a time.
 *
 * STEP 2: EDGE CASES
 *   - k >= sum(d) -> 0 ; k == 0 -> plain sum of squares
 *   - result needs long (d up to 1e5, n up to 1e5)
 *   - a diff of 0 stays 0 (cannot go negative)
 */
public class Q017_LC2333_MinimumSumOfSquaredDifference {

    // APPROACH 1: Max-heap, decrement the current maximum one step at a time.
    // Time O(k log n) - too slow for k = 1e9, fine as a reference.   Space O(n)
    static long maxHeapSimulation(int[] a, int[] b, int k1, int k2) {
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int i = 0; i < a.length; i++) pq.add(Math.abs(a[i] - b[i]));
        long k = (long) k1 + k2;
        while (k > 0 && pq.peek() > 0) { pq.add(pq.poll() - 1); k--; }
        long sum = 0;
        for (int d : pq) sum += (long) d * d;
        return sum;
    }

    // APPROACH 2 (OPTIMAL): Counting by value, flatten from the top level down.
    // cnt[v] = number of diffs equal to v. Lowering all diffs at level v costs cnt[v] operations
    // and moves them to level v-1; if budget < cnt[v] only part of them move.
    // Time O(n + maxDiff)   Space O(maxDiff)
    static long countingLevels(int[] a, int[] b, int k1, int k2) {
        int max = 0;
        int[] d = new int[a.length];
        for (int i = 0; i < a.length; i++) { d[i] = Math.abs(a[i] - b[i]); max = Math.max(max, d[i]); }
        long[] cnt = new long[max + 1];
        for (int x : d) cnt[x]++;
        long k = (long) k1 + k2;
        for (int v = max; v >= 1 && k > 0; v--) {
            if (cnt[v] == 0) continue;
            long take = Math.min(cnt[v], k);
            cnt[v] -= take;
            cnt[v - 1] += take;
            k -= take;
        }
        long sum = 0;
        for (int v = 1; v <= max; v++) sum += cnt[v] * v * v;
        return sum;
    }

    /*
     * TIPS & TRICKS
     *  - "Minimise sum of squares with limited decrements" => attack the largest (convexity).
     *    Same flavour: 1962 Remove Stones to Minimize the Total, 2208 Halve Array Sum.
     *  - Huge k => replace the heap with COUNTING/BUCKETS and move whole levels at once.
     *  - Merging independent budgets (k1 + k2) is a modelling trick: look for symmetry first.
     */

    public static void main(String[] args) {
        int[][][] arr = {{{1, 2, 3, 4}, {2, 10, 20, 19}}, {{1, 4, 10, 12}, {5, 8, 6, 9}},
            {{7, 11, 4, 19, 11, 5, 6, 11, 8}, {6, 7, 8, 5, 4, 17, 11, 17, 11}}, {{5}, {5}}};
        int[][] ks = {{0, 0}, {1, 1}, {10, 5}, {3, 3}};
        long[] e = {579, 43, 211, 0};
        for (int i = 0; i < arr.length; i++) {
            ck("heap", e[i], maxHeapSimulation(arr[i][0], arr[i][1], ks[i][0], ks[i][1]));
            ck("counting", e[i], countingLevels(arr[i][0], arr[i][1], ks[i][0], ks[i][1]));
        }
        System.out.println("LC 2333: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
