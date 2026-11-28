package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q254 | LeetCode 1567 - Maximum Length of Subarray With Positive Product   [Medium]
 * Topics: Array, Dynamic Programming, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1567 - Maximum Length of Subarray With Positive Product)
 *   https://leetcode.com/problems/maximum-length-of-subarray-with-positive-product/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of integers nums, find the maximum length of a subarray where the product of all its elements is
 *   positive.
 *
 *   A subarray of an array is a consecutive sequence of zero or more values taken out of that array.
 *
 *   Return the maximum length of a subarray with positive product.
 *
 *   Example 1:
 *
 *   Input: nums = [1,-2,-3,4]
 *   Output: 4
 *   Explanation: The array nums already has a positive product of 24.
 *
 *   Example 2:
 *
 *   Input: nums = [0,1,-2,-3,-4]
 *   Output: 3
 *   Explanation: The longest subarray with positive product is [1,-2,-3] which has a product of 6.
 *   Notice that we cannot include 0 in the subarray since that'll make the product 0 which is not positive.
 *
 *   Example 3:
 *
 *   Input: nums = [-1,-2,-3,0,1]
 *   Output: 2
 *   Explanation: The longest subarray with positive product is [-1,-2] or [-2,-3].
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - -10^9 <= nums[i] <= 10^9
 *
 * PROBLEM
 *   Return the length of the LONGEST subarray whose product is STRICTLY POSITIVE.
 *   [1,-2,-3,4] -> 4      [0,1,-2,-3,-4] -> 3 ([1,-2,-3])      [-1,-2,-3,0,1] -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- only the SIGN matters; track two lengths (Q194 152 reduced to signs)
 *   Replace every number by its sign (+1, -1, 0). For each position keep
 *       pos = length of the longest subarray ENDING here with a POSITIVE product
 *       neg = length of the longest subarray ENDING here with a NEGATIVE product
 *   Transition for the next element x:
 *       x > 0 :  pos' = pos + 1                   neg' = neg > 0 ? neg + 1 : 0
 *       x < 0 :  pos' = neg > 0 ? neg + 1 : 0     neg' = pos + 1
 *       x == 0:  pos' = neg' = 0                  (a zero kills every product through it)
 *   Answer = max pos over all positions.
 *   Alternative: split on zeros; in a zero-free segment with an even count of negatives the whole segment works, otherwise drop the
 *   prefix up to the first negative OR the suffix from the last negative.
 *
 * STEP 2: EDGE CASES
 *   - zeros split the array ; a segment containing a single negative ; all negatives (even count -> everything, odd -> n - 1)
 *   - a lone negative gives `neg = 1`, `pos = 0` (product negative) ; a lone zero gives 0
 *   - careful: neg stays 0 (not "-1") when no negative-product subarray ends here, and pos' = neg + 1 only if neg > 0
 */
public class Q254_LC1567_MaximumLengthOfSubarrayWithPositiveProduct {

    // APPROACH 1: Brute force - track the sign while extending every subarray.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            int sign = 1;
            for (int j = i; j < a.length; j++) {
                if (a[j] == 0) break;
                if (a[j] < 0) sign = -sign;
                if (sign > 0) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): DP with the longest positive-product / negative-product subarray ending at each index.
    // Time O(n)   Space O(1)
    static int dpTwoLengths(int[] a) {
        int pos = 0, neg = 0, best = 0;
        for (int x : a) {
            int newPos, newNeg;
            if (x > 0) { newPos = pos + 1; newNeg = neg > 0 ? neg + 1 : 0; }
            else if (x < 0) { newPos = neg > 0 ? neg + 1 : 0; newNeg = pos + 1; }
            else { newPos = 0; newNeg = 0; }
            pos = newPos;
            neg = newNeg;
            best = Math.max(best, pos);
        }
        return best;
    }

    // APPROACH 3: Split by zeros, use the position of the FIRST negative in each segment.
    // Time O(n)   Space O(1)
    static int segmentFirstNegative(int[] a) {
        int best = 0, n = a.length, i = 0;
        while (i < n) {
            while (i < n && a[i] == 0) i++;
            int start = i, negatives = 0, firstNeg = -1;
            while (i < n && a[i] != 0) {
                if (a[i] < 0) { negatives++; if (firstNeg == -1) firstNeg = i; }
                i++;
            }
            int end = i - 1;                                                      // segment [start, end] is zero-free (if start <= end)
            if (start > end) continue;
            if (negatives % 2 == 0) best = Math.max(best, end - start + 1);
            else {                                                                // drop the prefix through the first negative, or the suffix from the last
                int lastNeg = firstNeg;
                for (int k = start; k <= end; k++) if (a[k] < 0) lastNeg = k;
                best = Math.max(best, Math.max(end - firstNeg, lastNeg - start));
            }
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - Product sign problems: forget magnitudes - track the sign (or parity of negatives). Zero resets everything.
     *  - Longest subarray ending at i with a given sign => two DP lengths; the transitions swap pos/neg when the next number is negative.
     *  - `neg > 0 ? neg + 1 : 0`: a positive-product subarray can only be extended through a negative if a NEGATIVE-product subarray ended before.
     *  - Related: Q194 152 Maximum Product Subarray, 1594, 1578, Q141 1186, Q008 53, 2348, Q189 918.
     */

    public static void main(String[] args) {
        int[][] t = {{1, -2, -3, 4}, {0, 1, -2, -3, -4}, {-1, -2, -3, 0, 1}, {-1}, {0}, {1}, {-1, 2}, {5, 0, -1, -1, 0, 3}, {-1, -1, -1}, {0, 0, 0}};
        int[] e = {4, 3, 2, 0, 0, 1, 1, 2, 2, 0};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("dpTwoLengths", e[i], dpTwoLengths(t[i]));
            ck("segmentFirstNegative", e[i], segmentFirstNegative(t[i]));
        }
        Random rnd = new Random(21);
        for (int it = 0; it < 5000; it++) {
            int[] a = new int[1 + rnd.nextInt(12)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(5) - 2;
            int b = bruteForce(a);
            ck("random dp", b, dpTwoLengths(a));
            ck("random segment", b, segmentFirstNegative(a));
        }
        System.out.println("LC 1567: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
