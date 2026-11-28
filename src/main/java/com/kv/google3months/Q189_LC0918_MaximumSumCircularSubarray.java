package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * Q189 | LeetCode 918 - Maximum Sum Circular Subarray   [Medium]
 * Topics: Array, Divide and Conquer, Dynamic Programming, Queue, Monotonic Deque
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 918 - Maximum Sum Circular Subarray)
 *   https://leetcode.com/problems/maximum-sum-circular-subarray/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a circular integer array nums of length n, return the maximum possible sum of a non-empty subarray of nums.
 *
 *   A circular array means the end of the array connects to the beginning of the array. Formally, the next element of
 *   nums[i] is nums[(i + 1) % n] and the previous element of nums[i] is nums[(i - 1 + n) % n].
 *
 *   A subarray may only include each element of the fixed buffer nums at most once. Formally, for a subarray nums[i],
 *   nums[i + 1], ..., nums[j], there does not exist i <= k1, k2 <= j with k1 % n == k2 % n.
 *
 *   Example 1:
 *
 *   Input: nums = [1,-2,3,-2]
 *   Output: 3
 *   Explanation: Subarray [3] has maximum sum 3.
 *
 *   Example 2:
 *
 *   Input: nums = [5,-3,5]
 *   Output: 10
 *   Explanation: Subarray [5,5] has maximum sum 5 + 5 = 10.
 *
 *   Example 3:
 *
 *   Input: nums = [-3,-2,-3]
 *   Output: -2
 *   Explanation: Subarray [-2] has maximum sum -2.
 *
 *   Constraints:
 *
 *   - n == nums.length
 *   - 1 <= n <= 3 * 10^4
 *   - -3 * 10^4 <= nums[i] <= 3 * 10^4
 *
 * PROBLEM
 *   nums is a CIRCULAR array (the end connects to the start). Return the maximum sum of a non-empty subarray, where a
 *   subarray may wrap around the end.   [1,-2,3,-2] -> 3      [5,-3,5] -> 10 (5 + 5 wrapping)      [-3,-2,-3] -> -2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Kadane (Q008) + the complement trick
 *   Two shapes of the best subarray:
 *     (a) it does NOT wrap -> ordinary Kadane maximum
 *     (b) it WRAPS -> it equals  total sum - (a non-wrapping subarray in the MIDDLE that is left out); to maximise the
 *         wrapped sum, MINIMISE that excluded middle part -> total - (Kadane MINIMUM subarray)
 *   answer = max(maxKadane, total - minKadane), with ONE exception: if every element is negative then minKadane equals
 *   the total (the excluded part would be the entire array = an EMPTY chosen subarray, not allowed) - return maxKadane.
 *   Alternative: prefix sums over the doubled array + a monotonic deque for windows of length <= n (the sliding-window
 *   minimum trick, Q020).
 *
 * STEP 2: EDGE CASES
 *   - all negative -> the largest single element (do NOT use total - min = 0)
 *   - single element ; all positive (the whole array) ; zeros
 *   - the wrapped case must leave at least one element - the exception above covers it
 */
public class Q189_LC0918_MaximumSumCircularSubarray {

    // APPROACH 1: Brute force - every start and every length up to n (modulo indexing).
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a) {
        int n = a.length, best = Integer.MIN_VALUE;
        for (int start = 0; start < n; start++) {
            int sum = 0;
            for (int len = 1; len <= n; len++) { sum += a[(start + len - 1) % n]; best = Math.max(best, sum); }
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): max(maxKadane, total - minKadane), with the all-negative exception.
    // Time O(n)   Space O(1)
    static int kadaneComplement(int[] a) {
        int total = 0, curMax = 0, curMin = 0, maxSub = a[0], minSub = a[0];
        for (int x : a) {
            total += x;
            curMax = Math.max(curMax + x, x);
            maxSub = Math.max(maxSub, curMax);
            curMin = Math.min(curMin + x, x);
            minSub = Math.min(minSub, curMin);
        }
        return maxSub < 0 ? maxSub : Math.max(maxSub, total - minSub);       // maxSub < 0 <=> every element is negative
    }

    // APPROACH 3: Prefix sums over the doubled array + monotonic deque for the minimum earlier prefix inside a window
    // of length n.   Time O(n)   Space O(n)
    static int prefixWithDeque(int[] a) {
        int n = a.length;
        long[] prefix = new long[2 * n + 1];
        for (int i = 0; i < 2 * n; i++) prefix[i + 1] = prefix[i] + a[i % n];
        Deque<Integer> dq = new ArrayDeque<>();                              // indices with increasing prefix values
        long best = Long.MIN_VALUE;
        for (int j = 1; j <= 2 * n; j++) {
            while (!dq.isEmpty() && dq.peekFirst() < j - n) dq.pollFirst();     // window: start index in [j - n, j - 1]
            if (!dq.isEmpty()) best = Math.max(best, prefix[j] - prefix[dq.peekFirst()]);
            while (!dq.isEmpty() && prefix[dq.peekLast()] >= prefix[j]) dq.pollLast();
            dq.addLast(j);
        }
        return (int) best;
    }

    /*
     * TIPS & TRICKS
     *  - Circular subarray problems => "wrapping best = total - non-wrapping worst". Compute both Kadane variants in
     *    one pass.
     *  - Guard the empty selection: if all elements are negative, total - min = 0 would correspond to choosing nothing.
     *  - Doubling the array + prefix sums + monotonic deque handles any "window of length <= n" question (also
     *    Q020, 862 Shortest Subarray with Sum at Least K).
     *  - Related: Q008 53, Q141 1186, 152 Maximum Product Subarray, 1749, 213 (Q147 circular house robber), 2321.
     */

    public static void main(String[] args) {
        int[][] t = {{1, -2, 3, -2}, {5, -3, 5}, {-3, -2, -3}, {5}, {-1}, {1, 2, 3}, {3, -1, 2, -1}, {3, -2, 2, -3}, {-2, 4, -5, 4, -5, 9, 4}, {0, 0}, {2, -2, 2, 7, 8, 0}};
        int[] e = {3, 10, -2, 5, -1, 6, 4, 3, 15, 0, 19};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("kadaneComplement", e[i], kadaneComplement(t[i]));
            ck("prefixWithDeque", e[i], prefixWithDeque(t[i]));
        }
        Random rnd = new Random(33);
        for (int it = 0; it < 3000; it++) {
            int[] a = new int[1 + rnd.nextInt(10)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(21) - 10;
            int b = bruteForce(a);
            ck("random kadane", b, kadaneComplement(a));
            ck("random deque", b, prefixWithDeque(a));
        }
        System.out.println("LC 918: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
