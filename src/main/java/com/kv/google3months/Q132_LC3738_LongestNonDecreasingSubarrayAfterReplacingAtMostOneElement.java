package com.kv.google3months;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q132 | LeetCode 3738 - Longest Non-Decreasing Subarray After Replacing at Most One Element   [Medium]
 * Topics: Array, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3738 - Longest Non-Decreasing Subarray After Replacing at Most One Element)
 *   https://leetcode.com/problems/longest-non-decreasing-subarray-after-replacing-at-most-one-element/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums.
 *
 *   You are allowed to replace at most one element in the array with any other integer value of your choice.
 *
 *   Return the length of the longest non-decreasing subarray that can be obtained after performing at most one
 *   replacement.
 *
 *   An array is said to be non-decreasing if each element is greater than or equal to its previous one (if it exists).
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3,1,2]
 *
 *   Output: 4
 *
 *   Explanation:
 *
 *   Replacing nums[3] = 1 with 3 gives the array [1, 2, 3, 3, 2].
 *
 *   The longest non-decreasing subarray is [1, 2, 3, 3], which has a length of 4.
 *
 *   Example 2:
 *
 *   Input: nums = [2,2,2,2,2]
 *
 *   Output: 5
 *
 *   Explanation:
 *
 *   All elements in nums are equal, so it is already non-decreasing and the entire nums forms a subarray of length 5.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - -10^9 <= nums[i] <= 10^9​​​​​​​
 *
 * PROBLEM  (checked against the official statement above)
 *   You are given an integer array nums. You may replace AT MOST ONE element with ANY integer. Return the
 *   length of the LONGEST NON-DECREASING SUBARRAY obtainable.
 *   [1,2,1,2,3] -> 5 (replace the middle 1 by 2)      [3,2,1] -> 2      [1,2,3] -> 3
 *
 * STEP 1: RECOGNISE THE PATTERN  -- prefix / suffix run lengths ("repair one element")
 *   L[i] = length of the longest non-decreasing subarray ENDING at i,
 *   R[i] = length of the longest non-decreasing subarray STARTING at i.
 *   Replace element i with a value chosen freely:
 *     - it can always extend the LEFT run:  L[i-1] + 1  (set it equal to nums[i-1])
 *     - it can always extend the RIGHT run: R[i+1] + 1  (set it equal to nums[i+1])
 *     - it can BRIDGE both runs iff nums[i-1] <= nums[i+1]: L[i-1] + 1 + R[i+1]
 *   Answer = max over i of the best option, and also max(L) (no replacement) - and at least 1.
 *   The same "prefix-run + suffix-run joined across one bad element" appears in many problems.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> 1 ; n = 2 -> 2 (replace one to match the other) ; already non-decreasing -> n
 *   - replaced element at the border (i = 0 or i = n-1): only one side exists
 *   - bridging requires a[i-1] <= a[i+1] ; a strictly decreasing array -> 2
 *   - the replacement value need not appear in the array
 */
public class Q132_LC3738_LongestNonDecreasingSubarrayAfterReplacingAtMostOneElement {

    // APPROACH 1: Brute force - try replacing every element by every candidate value (all values present).
    // Candidates suffice: the best replacement for position i is nums[i-1] or nums[i+1], both in the array.
    // Time O(n^2 * n)   Space O(n)
    static int bruteForce(int[] a) {
        int n = a.length, best = longestRun(a);
        Set<Integer> values = new HashSet<>();
        for (int x : a) values.add(x);
        for (int i = 0; i < n; i++) {
            int saved = a[i];
            for (int v : values) { a[i] = v; best = Math.max(best, longestRun(a)); }
            a[i] = saved;
        }
        return best;
    }

    private static int longestRun(int[] a) {
        int best = 1, cur = 1;
        for (int i = 1; i < a.length; i++) { cur = a[i] >= a[i - 1] ? cur + 1 : 1; best = Math.max(best, cur); }
        return a.length == 0 ? 0 : best;
    }

    // APPROACH 2 (OPTIMAL): Prefix run L[], suffix run R[], combine around each replaced index.
    // Time O(n)   Space O(n)
    static int prefixSuffix(int[] a) {
        int n = a.length;
        if (n <= 2) return n;
        int[] L = new int[n], R = new int[n];
        L[0] = 1;
        for (int i = 1; i < n; i++) L[i] = a[i] >= a[i - 1] ? L[i - 1] + 1 : 1;
        R[n - 1] = 1;
        for (int i = n - 2; i >= 0; i--) R[i] = a[i] <= a[i + 1] ? R[i + 1] + 1 : 1;
        int best = 1;
        for (int i = 0; i < n; i++) {
            best = Math.max(best, L[i]);                                          // no replacement
            if (i > 0) best = Math.max(best, L[i - 1] + 1);                       // set a[i] = a[i-1]
            if (i < n - 1) best = Math.max(best, R[i + 1] + 1);                   // set a[i] = a[i+1]
            if (i > 0 && i < n - 1 && a[i - 1] <= a[i + 1]) best = Math.max(best, L[i - 1] + 1 + R[i + 1]);   // bridge
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "At most one modification" + "longest run" => compute run lengths from the LEFT and from the RIGHT;
     *    the modified position glues a left run and a right run when their boundary values are compatible.
     *  - Replacing by ANY integer means the only compatibility condition is a[i-1] <= a[i+1].
     *  - Same family: 1186 Maximum Subarray Sum with One Deletion (prefix/suffix Kadane), 1493 Longest Subarray
     *    of 1's After Deleting One Element, 665 Non-decreasing Array, 845, 978 Longest Turbulent Subarray.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 1, 2, 3}, {3, 2, 1}, {1, 2, 3}, {5}, {2, 1}, {1, 3, 2, 4}, {4, 3, 2, 5, 6}, {1, 2, 5, 3, 4}, {5, 1, 5, 1, 5}};
        int[] e = {5, 2, 3, 1, 2, 4, 4, 5, 4};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i].clone()));
            ck("prefixSuffix", e[i], prefixSuffix(t[i]));
        }
        Random rnd = new Random(12);
        for (int it = 0; it < 3000; it++) {
            int[] a = new int[1 + rnd.nextInt(9)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(6);
            ck("random", bruteForce(a.clone()), prefixSuffix(a));
        }
        System.out.println("LC 3738: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
