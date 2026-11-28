package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Core 6 of 8

import java.util.Arrays;

/**
 * =====================================================================================
 * Q018 | LeetCode 410 - Split Array Largest Sum   [Hard]
 * Topics: Array, Binary Search, Dynamic Programming, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 410 - Split Array Largest Sum)
 *   https://leetcode.com/problems/split-array-largest-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums and an integer k, split nums into k non-empty subarrays such that the largest sum of any
 *   subarray is minimized.
 *
 *   Return the minimized largest sum of the split.
 *
 *   A subarray is a contiguous part of the array.
 *
 *   Example 1:
 *
 *   Input: nums = [7,2,5,10,8], k = 2
 *   Output: 18
 *   Explanation: There are four ways to split nums into two subarrays.
 *   The best way is to split it into [7,2,5] and [10,8], where the largest sum among the two subarrays is only 18.
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,3,4,5], k = 2
 *   Output: 9
 *   Explanation: There are four ways to split nums into two subarrays.
 *   The best way is to split it into [1,2,3] and [4,5], where the largest sum among the two subarrays is only 9.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 1000
 *   - 0 <= nums[i] <= 10^6
 *   - 1 <= k <= min(50, nums.length)
 *
 * PROBLEM
 *   Split nums into k NON-EMPTY contiguous subarrays to MINIMISE the LARGEST subarray sum.
 *   [7,2,5,10,8], k=2 -> 18  ([7,2,5] | [10,8])
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Minimise the maximum" over a partition => BINARY SEARCH ON THE ANSWER.
 *   check(limit): greedily pack elements into a part until the next would exceed `limit`, then
 *   open a new part; count parts. parts <= k => limit is feasible (monotonic in limit).
 *   Range: [max(nums), sum(nums)].  DP alternative: dp[j][i] = best answer for first i in j parts.
 *
 * STEP 2: EDGE CASES
 *   - k == 1 -> sum ; k == n -> max element ; single element
 *   - zeros in array ; use long for sums
 *   - lower bound must be max(nums) (some part must hold the biggest element)
 */
public class C06_LC0410_SplitArrayLargestSum {

    // APPROACH 1: Plain recursion - try every cut position.
    // Time exponential O(C(n-1, k-1) * n)   Space O(k)
    static int bruteForce(int[] a, int k) { return rec(a, 0, k); }

    private static int rec(int[] a, int start, int parts) {
        if (parts == 1) { 
            int s = 0; 
            for (int i = start; i < a.length; i++) 
                s += a[i]; 
            return s; 
        }
        int best = Integer.MAX_VALUE, sum = 0;
        for (int i = start; i <= a.length - parts; i++) {
            sum += a[i];
            best = Math.min(best, Math.max(sum, rec(a, i + 1, parts - 1)));
        }
        return best;
    }

    // APPROACH 2: DP + prefix sums.
    // f[j][i] = min over m<i of max(f[j-1][m], prefix[i]-prefix[m]).
    // Time O(k * n^2)   Space O(k * n)
    static int dp(int[] a, int k) {
        int n = a.length;
        long[] pre = new long[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
        long[][] f = new long[k + 1][n + 1];
        for (long[] row : f) Arrays.fill(row, Long.MAX_VALUE);
        f[0][0] = 0;
        for (int j = 1; j <= k; j++)
            for (int i = j; i <= n; i++)
                for (int m = j - 1; m < i; m++)
                    if (f[j - 1][m] != Long.MAX_VALUE)
                        f[j][i] = Math.min(f[j][i], Math.max(f[j - 1][m], pre[i] - pre[m]));
        return (int) f[k][n];
    }

    // APPROACH 3 (OPTIMAL): Binary search on the answer + greedy feasibility check.
    // Time O(n * log(sum - max))   Space O(1)
    static int binarySearch(int[] a, int k) {
        long lo = 0, hi = 0;
        for (int x : a) { 
            lo = Math.max(lo, x); 
            hi += x; 
        }
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (partsNeeded(a, mid) <= k) 
                hi = mid; 
            else 
                lo = mid + 1;
        }
        return (int) lo;
    }

    private static int partsNeeded(int[] a, long limit) {
        int parts = 1;
        long cur = 0;
        for (int x : a) {
            if (cur + x > limit) { 
                parts++; 
                cur = x; 
            } else 
                cur += x;
        }
        return parts;
    }

    /*
     * TIPS & TRICKS
     *  - "Minimise the largest / maximise the smallest ... partition into k" => binary search answer.
     *  - Feasibility = greedy packing; `<= k` parts is fine since parts can always be split more.
     *  - To RECONSTRUCT the split, rerun the greedy with the final limit.
     *  - Same engine: 1011 Ship Packages, 875 Koko, 1482, 774, 1231. DP generalises to 1478.
     */

    public static void main(String[] args) {
        int[][] a = {{7, 2, 5, 10, 8}, {1, 2, 3, 4, 5}, {1, 4, 4}, {10}, {1, 1, 1, 1}, {2, 3, 1, 2, 4, 3}, {0, 0, 5}};
        int[] k = {2, 2, 3, 1, 4, 5, 2};
        int[] e = {18, 9, 4, 10, 1, 4, 5};
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i], k[i]));
            ck("dp", e[i], dp(a[i], k[i]));
            ck("binarySearch", e[i], binarySearch(a[i], k[i]));
        }
        System.out.println("LC 410: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
