package com.kv.google3months;

/**
 * =====================================================================================
 * Q054 | LeetCode 713 - Subarray Product Less Than K   [Medium]
 * Topics: Array, Binary Search, Sliding Window, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 713 - Subarray Product Less Than K)
 *   https://leetcode.com/problems/subarray-product-less-than-k/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of integers nums and an integer k.
 *
 *   Return the number of contiguous subarrays where the product of all the elements in the subarray is strictly less than
 *   k.
 *
 *   Example 1:
 *
 *   Input: nums = [10,5,2,6], k = 100
 *   Output: 8
 *   Explanation: The 8 subarrays that have product less than 100 are:
 *   [10], [5], [2], [6], [10, 5], [5, 2], [2, 6], [5, 2, 6]
 *   Note that [10, 5, 2] is not included as the product of 100 is not strictly less than k.
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,3], k = 0
 *   Output: 0
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 3 * 10^4
 *   - 1 <= nums[i] <= 1000
 *   - 0 <= k <= 10^6
 *
 * PROBLEM
 *   Count contiguous subarrays whose product is STRICTLY less than k. All nums[i] >= 1.
 *   [10,5,2,6], k=100 -> 8     [1,2,3], k=0 -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   All elements are POSITIVE => the product only grows when the window grows: MONOTONIC => SLIDING WINDOW.
 *   For each right end r keep the smallest left l such that product(l..r) < k. Then EVERY subarray
 *   ending at r that starts in [l, r] is valid: add (r - l + 1)  (counting trick: new subarrays
 *   ending at r).
 *   (Binary-search variant: take logs so products become sums -> prefix sums are monotone.)
 *
 * STEP 2: EDGE CASES
 *   - k <= 1 -> 0 (product of any positive-integer subarray is >= 1)
 *   - single element >= k -> window becomes empty (l = r + 1), contributes 0
 *   - all ones ; large values (product overflows int: keep the window product < k, so it stays small)
 *   - ADD (r - l + 1), not just 1, per step
 */
public class Q054_LC0713_SubarrayProductLessThanK {

    // APPROACH 1: Brute force - extend every start while the product stays < k.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a, int k) {
        int count = 0;
        for (int i = 0; i < a.length; i++) {
            long prod = 1;
            for (int j = i; j < a.length; j++) {
                prod *= a[j];
                if (prod >= k) break;
                count++;
            }
        }
        return count;
    }

    // APPROACH 2 (OPTIMAL): Sliding window with a running product.
    // Time O(n)   Space O(1)
    static int slidingWindow(int[] a, int k) {
        if (k <= 1) return 0;
        long prod = 1;
        int left = 0, count = 0;
        for (int right = 0; right < a.length; right++) {
            prod *= a[right];
            while (prod >= k) prod /= a[left++];
            count += right - left + 1;
        }
        return count;
    }

    // APPROACH 3: Prefix sums of logarithms + binary search for each start.
    // product(i..j) < k  <=>  prefLog[j+1] - prefLog[i] < log(k). A small epsilon guards float error.
    // Time O(n log n)   Space O(n)
    static int logBinarySearch(int[] a, int k) {
        if (k <= 1) return 0;
        int n = a.length;
        double[] pref = new double[n + 1];
        for (int i = 0; i < n; i++) pref[i + 1] = pref[i] + Math.log(a[i]);
        double bound = Math.log(k) - 1e-9;
        int count = 0;
        for (int i = 0; i < n; i++) {
            int lo = i + 1, hi = n + 1;                       // first end index (exclusive) where it fails
            while (lo < hi) {
                int mid = lo + (hi - lo) / 2;
                if (pref[mid] - pref[i] < bound) lo = mid + 1; else hi = mid;
            }
            count += lo - (i + 1);
        }
        return count;
    }

    /*
     * TIPS & TRICKS
     *  - Positive numbers + "sum/product < or <= K" => sliding window. Counting rule: ans += window size.
     *  - Negatives or zeros break monotonicity => prefix sums + hash (560) instead.
     *  - Products become sums with logarithms - handy for binary search, but beware precision.
     *  - Related: 209 Min Size Subarray Sum, 904, 3 (atMost patterns), 930 Binary Subarrays With Sum,
     *    992 Subarrays with K Different Integers (atMost(K) - atMost(K-1)), 1004, 560.
     */

    public static void main(String[] args) {
        int[][] a = {{10, 5, 2, 6}, {1, 2, 3}, {1, 1, 1}, {100}, {1, 2, 3, 4, 5}, {10, 9, 10, 4, 3, 8, 3, 3, 6, 2, 10, 10, 9, 3}, {57, 44, 92, 28, 66, 60, 37, 33, 52, 38}};
        int[] k = {100, 0, 2, 100, 1, 19, 18};
        int[] e = {8, 0, 6, 0, 0, 18, 0};
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i], k[i]));
            ck("slidingWindow", e[i], slidingWindow(a[i], k[i]));
            ck("logBinarySearch", e[i], logBinarySearch(a[i], k[i]));
        }
        System.out.println("LC 713: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
