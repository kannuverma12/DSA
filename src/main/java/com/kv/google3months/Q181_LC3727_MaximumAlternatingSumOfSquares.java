package com.kv.google3months;

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * Q181 | LeetCode 3727 - Maximum Alternating Sum of Squares   [Medium]
 * Topics: Array, Greedy, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3727 - Maximum Alternating Sum of Squares)
 *   https://leetcode.com/problems/maximum-alternating-sum-of-squares/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums. You may rearrange the elements in any order.
 *
 *   The alternating score of an array arr is defined as:
 *
 *   - score = arr[0]^2 - arr[1]^2 + arr[2]^2 - arr[3]^2 + ...
 *
 *   Return an integer denoting the maximum possible alternating score of nums after rearranging its elements.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3]
 *
 *   Output: 12
 *
 *   Explanation:
 *
 *   A possible rearrangement for nums is [2,1,3], which gives the maximum alternating score among all possible
 *   rearrangements.
 *
 *   The alternating score is calculated as:
 *
 *   score = 2^2 - 1^2 + 3^2 = 4 - 1 + 9 = 12
 *
 *   Example 2:
 *
 *   Input: nums = [1,-1,2,-2,3,-3]
 *
 *   Output: 16
 *
 *   Explanation:
 *
 *   A possible rearrangement for nums is [-3,-1,-2,1,3,2], which gives the maximum alternating score among all possible
 *   rearrangements.
 *
 *   The alternating score is calculated as:
 *
 *   score = (-3)^2 - (-1)^2 + (-2)^2 - (1)^2 + (3)^2 - (2)^2 = 9 - 1 + 4 - 1 + 9 - 4 = 16
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - -4 * 10^4 <= nums[i] <= 4 * 10^4
 *
 * PROBLEM  (checked against the official statement above)
 *   You may REORDER the elements of nums in any way. The alternating score of an array arr is
 *        arr[0]^2 - arr[1]^2 + arr[2]^2 - arr[3]^2 + ...
 *   Return the MAXIMUM alternating score over all reorderings.   [1,2,3] -> 12 (3^2 + 2^2 - 1^2)
 *   [1,-1,2,-2,3,-3] -> 16
 *
 * STEP 1: RECOGNISE THE PATTERN  -- only the SQUARES matter, and positions are just "+" or "-" slots
 *   Squaring removes signs, so work with s[i] = nums[i]^2 >= 0. A reordering simply decides WHICH values land in the
 *   ceil(n/2) "+" slots (even indices) and which in the floor(n/2) "-" slots (odd indices). To maximise
 *   sum(plus) - sum(minus) put the LARGEST squares in the plus slots and the SMALLEST in the minus slots:
 *        sort squares ascending; answer = sum of the top ceil(n/2) - sum of the bottom floor(n/2).
 *   (Exchange argument: swapping a smaller value in a + slot with a larger one in a - slot always improves it.)
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> nums[0]^2 ; negatives (square first) ; zeros ; duplicates
 *   - odd n has ONE MORE plus slot than minus slots
 *   - use long: squares up to 10^8 and n up to 10^5 -> sums up to 10^13
 */
public class Q181_LC3727_MaximumAlternatingSumOfSquares {

    // APPROACH 1: Brute force - try every permutation (n <= 8).
    // Time O(n! * n)   Space O(n)
    static long bruteForce(int[] nums) { return permute(nums.clone(), 0, Long.MIN_VALUE); }

    private static long permute(int[] a, int k, long best) {
        if (k == a.length) {
            long score = 0;
            for (int i = 0; i < a.length; i++) score += (i % 2 == 0 ? 1L : -1L) * a[i] * a[i];
            return Math.max(best, score);
        }
        for (int i = k; i < a.length; i++) {
            int t = a[k]; a[k] = a[i]; a[i] = t;
            best = permute(a, k + 1, best);
            t = a[k]; a[k] = a[i]; a[i] = t;
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Sort the squares; largest half (rounded up) is added, the rest subtracted.
    // Time O(n log n)   Space O(n)
    static long sortedGreedy(int[] nums) {
        long[] sq = new long[nums.length];
        for (int i = 0; i < nums.length; i++) sq[i] = (long) nums[i] * nums[i];
        Arrays.sort(sq);
        int minus = nums.length / 2;                                   // number of '-' slots
        long score = 0;
        for (int i = 0; i < sq.length; i++) score += i < minus ? -sq[i] : sq[i];
        return score;
    }

    /*
     * TIPS & TRICKS
     *  - "Rearrange to maximise an alternating +/- sum" => the order inside each group does not matter; assign the
     *    biggest values to the '+' slots and the smallest to the '-' slots (an exchange argument).
     *  - Squares/absolute values erase the sign: reduce to non-negative numbers first.
     *  - Count slots carefully: plus = (n + 1) / 2, minus = n / 2.
     *  - Related: Q111 1911 Maximum Alternating Subsequence Sum (subsequence version, DP), 3723 (next), 561 Array
     *    Partition (pair sums), 2279, 1029, 976, 2086.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 3}, {1, -1, 2, -2, 3, -3}, {5}, {-4}, {0, 0}, {2, 2, 2}, {3, -1}, {10, 9, 8, 7, 6, 5, 4}};
        long[] e = {12, 16, 25, 16, 0, 4, 8, 0};
        e[7] = bruteForce(t[7]);
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("sortedGreedy", e[i], sortedGreedy(t[i]));
        }
        Random rnd = new Random(1);
        for (int it = 0; it < 300; it++) {
            int[] a = new int[1 + rnd.nextInt(7)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(21) - 10;
            ck("random", bruteForce(a), sortedGreedy(a));
        }
        System.out.println("LC 3727: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
