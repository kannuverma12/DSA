package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 4 of 10

import java.util.Arrays;

/**
 * =====================================================================================
 * Q185 | LeetCode 238 - Product of Array Except Self   [Medium]
 * Topics: Array, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 238 - Product of Array Except Self)
 *   https://leetcode.com/problems/product-of-array-except-self/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums, return an array answer such that answer[i] is equal to the product of all the elements of
 *   nums except nums[i].
 *
 *   The product of any prefix or suffix of nums is guaranteed to fit in a 32-bit integer.
 *
 *   You must write an algorithm that runs in O(n) time and without using the division operation.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3,4]
 *   Output: [24,12,8,6]
 *
 *   Example 2:
 *
 *   Input: nums = [-1,1,0,-3,3]
 *   Output: [0,0,9,0,0]
 *
 *   Constraints:
 *
 *   - 2 <= nums.length <= 10^5
 *   - -30 <= nums[i] <= 30
 *   - The input is generated such that answer[i] is guaranteed to fit in a 32-bit integer.
 *
 *   Follow up: Can you solve the problem in O(1) extra space complexity? (The output array does not count as extra space
 *   for space complexity analysis.)
 *
 * PROBLEM
 *   Return answer[] where answer[i] = product of ALL elements of nums EXCEPT nums[i]. Do it in O(n) WITHOUT using
 *   division. Follow-up: O(1) extra space (the output array does not count).
 *   [1,2,3,4] -> [24,12,8,6]      [-1,1,0,-3,3] -> [0,0,9,0,0]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- PREFIX x SUFFIX products
 *   answer[i] = (product of everything LEFT of i) * (product of everything RIGHT of i). Build prefix[i] by one left
 *   scan and suffix[i] by one right scan; multiply. Space optimisation: store the prefix products directly in the
 *   OUTPUT array, then sweep from the right keeping a running `suffix` variable and multiply it in place.
 *   Why not division? total / nums[i] fails when nums[i] == 0 and the problem forbids it; handling zeros by
 *   counting them is a valid but fragile alternative (shown as Approach 2).
 *
 * STEP 2: EDGE CASES
 *   - ONE zero: only the position of the zero gets a non-zero value (the product of the others) ; TWO or more zeros:
 *     everything is 0
 *   - negatives ; n = 2 ; products fit in 32 bits by the problem guarantee
 *   - do not initialise a running product with 0
 */
public class C04_LC0238_ProductOfArrayExceptSelf {

    // APPROACH 1: Brute force - for each i multiply all the other elements.
    // Time O(n^2)   Space O(1) besides the output
    static int[] bruteForce(int[] a) {
        int n = a.length;
        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            int p = 1;
            for (int j = 0; j < n; j++) if (j != i) p *= a[j];
            res[i] = p;
        }
        return res;
    }

    // APPROACH 2: Total product of the non-zero elements + count of zeros, then divide (violates "no division").
    // Time O(n)   Space O(1) besides the output
    static int[] divisionWithZeroCount(int[] a) {
        int zeros = 0, product = 1;
        for (int x : a) { if (x == 0) zeros++; else product *= x; }
        int[] res = new int[a.length];
        for (int i = 0; i < a.length; i++) res[i] = zeros > 1 ? 0 : zeros == 1 ? (a[i] == 0 ? product : 0) : product / a[i];
        return res;
    }

    // APPROACH 3: Prefix array and suffix array, multiply (the clearest division-free solution).
    // Time O(n)   Space O(n)
    static int[] prefixSuffixArrays(int[] a) {
        int n = a.length;
        int[] prefix = new int[n], suffix = new int[n], res = new int[n];
        prefix[0] = 1;
        for (int i = 1; i < n; i++) prefix[i] = prefix[i - 1] * a[i - 1];
        suffix[n - 1] = 1;
        for (int i = n - 2; i >= 0; i--) suffix[i] = suffix[i + 1] * a[i + 1];
        for (int i = 0; i < n; i++) res[i] = prefix[i] * suffix[i];
        return res;
    }

    // APPROACH 4 (OPTIMAL): Prefix products in the output array, then one right-to-left pass with a running suffix.
    // Time O(n)   Space O(1) extra
    static int[] constantSpace(int[] a) {
        int n = a.length;
        int[] res = new int[n];
        res[0] = 1;
        for (int i = 1; i < n; i++) res[i] = res[i - 1] * a[i - 1];          // res[i] = product of a[0..i-1]
        int suffix = 1;
        for (int i = n - 1; i >= 0; i--) { res[i] *= suffix; suffix *= a[i]; }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "Everything except me" => PREFIX x SUFFIX. Reuse the output array to hold the prefix and fold the suffix in
     *    on the way back with ONE variable - the standard O(1)-space trick.
     *  - Division only works when no zero is present; with zeros you must count them (0 zeros / 1 zero / >= 2).
     *  - The same prefix/suffix idea: 42 Trapping Rain Water (Q010), 135 Candy, 1177, 724 Pivot Index, 2256,
     *    Q141 1186 (one deletion), 2438.
     *  - Related: 152 Maximum Product Subarray, 560 (Q042), 1524, 2574 Left and Right Sum Differences.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 3, 4}, {-1, 1, 0, -3, 3}, {0, 0}, {1, 0}, {5, 2}, {2, 3, 4, 5}, {-2, -3}, {1, 1, 1, 1}, {0, 4, 0}, {3, 0, 2}};
        int[][] e = {{24, 12, 8, 6}, {0, 0, 9, 0, 0}, {0, 0}, {0, 1}, {2, 5}, {60, 40, 30, 24}, {-3, -2}, {1, 1, 1, 1}, {0, 0, 0}, {0, 6, 0}};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("divisionWithZeroCount", e[i], divisionWithZeroCount(t[i]));
            ck("prefixSuffixArrays", e[i], prefixSuffixArrays(t[i]));
            ck("constantSpace", e[i], constantSpace(t[i]));
        }
        System.out.println("LC 238: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
