package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q212 | LeetCode 1014 - Best Sightseeing Pair   [Medium]
 * Topics: Array, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1014 - Best Sightseeing Pair)
 *   https://leetcode.com/problems/best-sightseeing-pair/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array values where values[i] represents the value of the i^th sightseeing spot. Two
 *   sightseeing spots i and j have a distance j - i between them.
 *
 *   The score of a pair (i < j) of sightseeing spots is values[i] + values[j] + i - j: the sum of the values of the
 *   sightseeing spots, minus the distance between them.
 *
 *   Return the maximum score of a pair of sightseeing spots.
 *
 *   Example 1:
 *
 *   Input: values = [8,1,5,2,6]
 *   Output: 11
 *   Explanation: i = 0, j = 2, values[i] + values[j] + i - j = 8 + 5 + 0 - 2 = 11
 *
 *   Example 2:
 *
 *   Input: values = [1,2]
 *   Output: 2
 *
 *   Constraints:
 *
 *   - 2 <= values.length <= 5 * 10^4
 *   - 1 <= values[i] <= 1000
 *
 * PROBLEM
 *   values[i] is the score of spot i. A pair (i, j) with i < j has score  values[i] + values[j] + i - j  (the distance
 *   between the spots is subtracted). Return the MAXIMUM score of a pair.   [8,1,5,2,6] -> 11 (i=0, j=2)   [1,2] -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- SPLIT the expression so the two indices are independent
 *   score(i, j) = (values[i] + i) + (values[j] - j). For a fixed j we want the BEST (values[i] + i) among i < j - a running
 *   maximum! So one pass: keep `bestLeft = max(values[i] + i)` over earlier i, update the answer with
 *   bestLeft + values[j] - j, then fold j into bestLeft. Same "maximise f(i) + g(j) with i < j" decomposition as the
 *   stock problems (121 Best Time to Buy and Sell Stock: max(price[j] - min price before)).
 *
 * STEP 2: EDGE CASES
 *   - exactly two spots ; all equal values ; strictly decreasing (distance penalty dominates)
 *   - the running maximum must include only indices < j (update bestLeft AFTER using it)
 *   - results fit in int (values <= 1000, n <= 5 * 10^4)
 */
public class Q212_LC1014_BestSightseeingPair {

    // APPROACH 1: Brute force - every pair.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] v) {
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < v.length; i++) for (int j = i + 1; j < v.length; j++) best = Math.max(best, v[i] + v[j] + i - j);
        return best;
    }

    // APPROACH 2: Prefix-maximum array of (values[i] + i), then scan j.
    // Time O(n)   Space O(n)
    static int prefixMaxArray(int[] v) {
        int n = v.length;
        int[] left = new int[n];
        left[0] = v[0];
        for (int i = 1; i < n; i++) left[i] = Math.max(left[i - 1], v[i] + i);
        int best = Integer.MIN_VALUE;
        for (int j = 1; j < n; j++) best = Math.max(best, left[j - 1] + v[j] - j);
        return best;
    }

    // APPROACH 3 (OPTIMAL): One pass with a single running maximum.
    // Time O(n)   Space O(1)
    static int onePass(int[] v) {
        int bestLeft = v[0], best = Integer.MIN_VALUE;                     // bestLeft = max(values[i] + i) for i < j
        for (int j = 1; j < v.length; j++) {
            best = Math.max(best, bestLeft + v[j] - j);
            bestLeft = Math.max(bestLeft, v[j] + j);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Maximise f(i) + g(j) over i < j" => separate the terms and keep a running best of f over the prefix:
     *    O(n) one pass. Rewrite expressions like  v[i] + v[j] + i - j  as  (v[i] + i) + (v[j] - j).
     *  - Same decomposition: 121 Best Time to Buy and Sell Stock (max(p[j] - min p[i])), 1131 Maximum of Absolute Value
     *    Expression (split sign cases), 2016 Maximum Difference Between Increasing Elements, Q008 53 (Kadane).
     *  - Update the running best AFTER using it for index j (strict i < j).
     */

    public static void main(String[] args) {
        int[][] t = {{8, 1, 5, 2, 6}, {1, 2}, {5, 5, 5}, {9, 8, 7, 6}, {1, 3, 5, 7, 9}, {10, 1, 1, 1, 10}, {3, 1, 100}, {1000, 1, 1, 1, 1000}};
        int[] e = {11, 2, 9, 16, 15, 14, 100, 1992};
        e[5] = bruteForce(t[5]);
        e[6] = bruteForce(t[6]);
        e[7] = bruteForce(t[7]);
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("prefixMaxArray", e[i], prefixMaxArray(t[i]));
            ck("onePass", e[i], onePass(t[i]));
        }
        Random rnd = new Random(14);
        for (int it = 0; it < 3000; it++) {
            int[] a = new int[2 + rnd.nextInt(10)];
            for (int i = 0; i < a.length; i++) a[i] = 1 + rnd.nextInt(20);
            int b = bruteForce(a);
            ck("random array", b, prefixMaxArray(a));
            ck("random onePass", b, onePass(a));
        }
        System.out.println("LC 1014: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
