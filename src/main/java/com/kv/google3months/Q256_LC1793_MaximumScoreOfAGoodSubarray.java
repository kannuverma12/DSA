package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * Q256 | LeetCode 1793 - Maximum Score of a Good Subarray   [Hard]
 * Topics: Array, Two Pointers, Binary Search, Stack, Monotonic Stack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1793 - Maximum Score of a Good Subarray)
 *   https://leetcode.com/problems/maximum-score-of-a-good-subarray/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of integers nums (0-indexed) and an integer k.
 *
 *   The score of a subarray (i, j) is defined as min(nums[i], nums[i+1], ..., nums[j]) * (j - i + 1). A good subarray is a
 *   subarray where i <= k <= j.
 *
 *   Return the maximum possible score of a good subarray.
 *
 *   Example 1:
 *
 *   Input: nums = [1,4,3,7,4,5], k = 3
 *   Output: 15
 *   Explanation: The optimal subarray is (1, 5) with a score of min(4,3,7,4,5) * (5-1+1) = 3 * 5 = 15.
 *
 *   Example 2:
 *
 *   Input: nums = [5,5,4,5,4,1,1,1], k = 0
 *   Output: 20
 *   Explanation: The optimal subarray is (0, 4) with a score of min(5,5,4,5,4) * (4-0+1) = 4 * 5 = 20.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - 1 <= nums[i] <= 2 * 10^4
 *   - 0 <= k < nums.length
 *
 * PROBLEM
 *   The SCORE of a subarray (i, j) is min(nums[i..j]) * (j - i + 1). A subarray is GOOD if i <= k <= j (it contains index k).
 *   Return the maximum score of a good subarray.   [1,4,3,7,4,5], k=3 -> 15 (indices 1..5, min 3 x 5)
 *   [5,5,4,5,4,1,1,1], k=0 -> 20 (indices 0..3? min 4 x 5 = 20)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "largest rectangle in a histogram" (Q033 84) FORCED to contain index k
 *   Every good subarray must contain k, so start from the window [k, k] with min = nums[k] and EXPAND it one step at a time. As the
 *   window widens the minimum can only drop, so for every possible minimum value we want the WIDEST window with that minimum:
 *   greedy expansion toward the LARGER neighbour (the side that keeps the min from dropping as long as possible) visits exactly the
 *   windows that matter: at each step compute min * length and keep the maximum. O(n).
 *   Equivalent views: monotonic stack (compute each bar's maximal rectangle and keep those whose span contains k) or binary search
 *   on the minimum threshold.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> nums[0] ; k at either end ; strictly increasing / decreasing ; all equal (the whole array wins)
 *   - when one side is exhausted, expand the other ; the window always contains k
 *   - scores up to 2 * 10^4 * 2 * 10^4 = 4 * 10^8 fit in int, use long if constraints grow
 */
public class Q256_LC1793_MaximumScoreOfAGoodSubarray {

    // APPROACH 1: Brute force - every pair (i <= k <= j) with a running minimum.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a, int k) {
        int best = 0;
        for (int i = 0; i <= k; i++) {
            int min = Integer.MAX_VALUE;
            for (int j = i; j < a.length; j++) {
                min = Math.min(min, a[j]);
                if (j >= k) best = Math.max(best, min * (j - i + 1));
            }
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL, elegant): Greedy two-pointer expansion toward the larger neighbour.
    // Time O(n)   Space O(1)
    static int greedyExpand(int[] a, int k) {
        int l = k, r = k, min = a[k], best = a[k];
        while (l > 0 || r < a.length - 1) {
            int left = l > 0 ? a[l - 1] : -1, right = r < a.length - 1 ? a[r + 1] : -1;
            if (left >= right) l--; else r++;                                   // take the neighbour that keeps the minimum high
            min = Math.min(min, Math.min(a[l], a[r]));
            best = Math.max(best, min * (r - l + 1));
        }
        return best;
    }

    // APPROACH 3: Monotonic stack - the largest rectangle of every bar; keep only rectangles whose [left, right] span contains k.
    // Time O(n)   Space O(n)
    static int monotonicStack(int[] a, int k) {
        int n = a.length;
        int[] left = new int[n], right = new int[n];                            // nearest strictly smaller on each side
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && a[st.peek()] >= a[i]) st.pop();
            left[i] = st.isEmpty() ? -1 : st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; i--) {
            while (!st.isEmpty() && a[st.peek()] >= a[i]) st.pop();
            right[i] = st.isEmpty() ? n : st.peek();
            st.push(i);
        }
        int best = 0;
        for (int i = 0; i < n; i++)
            if (left[i] < k && k < right[i]) best = Math.max(best, a[i] * (right[i] - left[i] - 1));    // the rectangle contains index k
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Min x length of a subarray" => largest-rectangle-in-histogram family (Q033 84): monotonic stack of nearest smaller values, or
     *    expansion from a seed.
     *  - With a REQUIRED index k: expand from [k, k]; always extend toward the larger neighbour - the minimum then falls as late as
     *    possible, which is optimal for every length.
     *  - A rectangle candidate is valid only if its [left+1, right-1] range contains k (monotonic-stack version).
     *  - Related: Q033 84, 85 Maximal Rectangle, 907 Sum of Subarray Minimums, 2104, Q010 42, 1856 Maximum Subarray Min-Product.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 4, 3, 7, 4, 5}, {5, 5, 4, 5, 4, 1, 1, 1}, {7}, {1, 2, 3, 4, 5}, {5, 4, 3, 2, 1}, {3, 3, 3, 3}, {2, 5, 1, 4, 6}, {1, 1, 1, 1, 1}};
        int[] k = {3, 0, 0, 2, 2, 1, 2, 4};
        int[] e = {15, 20, 7, 9, 9, 12, 5, 5};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i], k[i]));
            ck("greedyExpand", e[i], greedyExpand(t[i], k[i]));
            ck("monotonicStack", e[i], monotonicStack(t[i], k[i]));
        }
        Random rnd = new Random(25);
        for (int it = 0; it < 5000; it++) {
            int[] a = new int[1 + rnd.nextInt(12)];
            for (int i = 0; i < a.length; i++) a[i] = 1 + rnd.nextInt(10);
            int kk = rnd.nextInt(a.length), b = bruteForce(a, kk);
            ck("random greedy", b, greedyExpand(a, kk));
            ck("random stack", b, monotonicStack(a, kk));
        }
        System.out.println("LC 1793: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
