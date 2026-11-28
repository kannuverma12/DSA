package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Core 2 of 9

/**
 * =====================================================================================
 * LeetCode 53 - Maximum Subarray   [Medium]
 * Topics: Array, Divide and Conquer, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 53 - Maximum Subarray)
 *   https://leetcode.com/problems/maximum-subarray/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums, find the subarray with the largest sum, and return its sum.
 *
 *   Example 1:
 *
 *   Input: nums = [-2,1,-3,4,-1,2,1,-5,4]
 *   Output: 6
 *   Explanation: The subarray [4,-1,2,1] has the largest sum 6.
 *
 *   Example 2:
 *
 *   Input: nums = [1]
 *   Output: 1
 *   Explanation: The subarray [1] has the largest sum 1.
 *
 *   Example 3:
 *
 *   Input: nums = [5,4,-1,7,8]
 *   Output: 23
 *   Explanation: The subarray [5,4,-1,7,8] has the largest sum 23.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - -10^4 <= nums[i] <= 10^4
 *
 *   Follow up: If you have figured out the O(n) solution, try coding another solution using the divide and conquer
 *   approach, which is more subtle.
 *
 * PROBLEM
 *   Find the contiguous non-empty subarray with the largest sum; return the sum.
 *   [-2,1,-3,4,-1,2,1,-5,4] -> 6 ([4,-1,2,1])      [-3,-1,-2] -> -1
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Best contiguous segment ending/starting somewhere" => ask: "what is the best subarray
 *   that ENDS at index i?"   best[i] = nums[i] + max(0, best[i-1])
 *   i.e. extend the previous run only if it helps, otherwise restart. That is KADANE.
 *   Equivalent view: sum(i..j) = prefix[j] - prefix[i-1] -> keep the MIN prefix seen so far.
 *
 * STEP 2: EDGE CASES
 *   - ALL negative: answer is the largest single element (do NOT initialise best = 0!)
 *   - single element
 *   - zeros / mix; very long arrays (int is fine: 1e5 * 1e4 = 1e9 < 2^31, use long if unsure)
 */
public class C02_LC0053_MaximumSubarray {

    // APPROACH 1: Brute force over all (i, j) recomputing sums.
    // Time O(n^3)   Space O(1)
    static int bruteForce(int[] a) {
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < a.length; i++)
            for (int j = i; j < a.length; j++) {
                int s = 0;
                for (int k = i; k <= j; k++) s += a[k];
                best = Math.max(best, s);
            }
        return best;
    }

    // APPROACH 2: Running sum per start index (drop the innermost loop).
    // Time O(n^2)   Space O(1)
    static int quadratic(int[] a) {
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < a.length; i++) {
            int s = 0;
            for (int j = i; j < a.length; j++) {
                s += a[j];
                best = Math.max(best, s);
            }
        }
        return best;
    }

    // APPROACH 3: Divide and conquer.
    // Best subarray is entirely in the left half, entirely in the right half, or CROSSES the
    // middle (= best suffix of left + best prefix of right).
    // Time O(n log n)  (T(n) = 2T(n/2) + O(n))   Space O(log n) recursion
    static int divideAndConquer(int[] a) { return dc(a, 0, a.length - 1); }

    private static int dc(int[] a, int lo, int hi) {
        if (lo == hi) return a[lo];
        int mid = lo + (hi - lo) / 2;
        int left = dc(a, lo, mid), right = dc(a, mid + 1, hi);
        int s = 0, bestL = Integer.MIN_VALUE;
        for (int i = mid; i >= lo; i--) { s += a[i]; bestL = Math.max(bestL, s); }
        s = 0;
        int bestR = Integer.MIN_VALUE;
        for (int i = mid + 1; i <= hi; i++) { s += a[i]; bestR = Math.max(bestR, s); }
        return Math.max(Math.max(left, right), bestL + bestR);
    }

    // APPROACH 4 (OPTIMAL): Kadane's algorithm.
    // cur = best sum of a subarray ending here. If the carried sum is negative it only hurts,
    // so restart at the current element.
    // Time O(n)   Space O(1)
    static int kadane(int[] a) {
        int cur = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            cur = Math.max(a[i], cur + a[i]);
            best = Math.max(best, cur);
        }
        return best;
    }

    // APPROACH 5: Prefix sums + minimum prefix so far (same answer, different mental model).
    // Time O(n)   Space O(1)
    static int prefixMin(int[] a) {
        long prefix = 0, minPrefix = 0, best = Long.MIN_VALUE;
        for (int x : a) {
            prefix += x;
            best = Math.max(best, prefix - minPrefix);   // subarray must be non-empty: minPrefix is from BEFORE x
            minPrefix = Math.min(minPrefix, prefix);
        }
        return (int) best;
    }

    /*
     * TIPS & TRICKS
     *  - "Max/min sum of contiguous ..." => Kadane / prefix sums. Memorise: cur = max(x, cur + x).
     *  - Initialise from a[0] (or MIN_VALUE), never 0, because of all-negative inputs.
     *  - To RETURN the subarray also track a `start` that resets when you restart.
     *  - Variants: 152 Max Product Subarray (track max AND min because negatives flip),
     *    918 Circular (answer = max(kadane, total - minSubarray)), 1186 One Deletion (two states),
     *    1749, 121 Best Time to Buy/Sell Stock (Kadane on price differences).
     */

    public static void main(String[] args) {
        int[][] t = {{-2, 1, -3, 4, -1, 2, 1, -5, 4}, {1}, {5, 4, -1, 7, 8}, {-3, -1, -2}, {-1}, {0, 0}, {2, -1, 2, -1, 2}};
        int[] e = {6, 1, 23, -1, -1, 0, 4};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("quadratic", e[i], quadratic(t[i]));
            ck("divideAndConquer", e[i], divideAndConquer(t[i]));
            ck("kadane", e[i], kadane(t[i]));
            ck("prefixMin", e[i], prefixMin(t[i]));
        }
        System.out.println("LC 53: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
