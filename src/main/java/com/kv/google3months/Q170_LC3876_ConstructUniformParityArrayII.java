package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q170 | LeetCode 3876 - Construct Uniform Parity Array II   [Medium]
 * Topics: Array, Math (parity), Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3876 - Construct Uniform Parity Array II)
 *   https://leetcode.com/problems/construct-uniform-parity-array-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array nums1 of n distinct integers.
 *
 *   You want to construct another array nums2 of length n such that the elements in nums2 are either all odd or all even.
 *
 *   For each index i, you must choose exactly one of the following (in any order):
 *
 *   - nums2[i] = nums1[i]​​​​​​​
 *   - nums2[i] = nums1[i] - nums1[j], for an index j != i, such that nums1[i] - nums1[j] >= 1
 *
 *   Return true if it is possible to construct such an array, otherwise return false.
 *
 *   Example 1:
 *
 *   Input: nums1 = [1,4,7]
 *
 *   Output: true
 *
 *   Explanation:​​​​​​​​​​​​​​
 *
 *   - Set nums2[0] = nums1[0] = 1.
 *   - Set nums2[1] = nums1[1] - nums1[0] = 4 - 1 = 3.
 *   - Set nums2[2] = nums1[2] = 7.
 *   - nums2 = [1, 3, 7], and all elements are odd. Thus, the answer is true.
 *
 *   Example 2:
 *
 *   Input: nums1 = [2,3]
 *
 *   Output: false
 *
 *   Explanation:
 *
 *   It is not possible to construct nums2 such that all elements have the same parity. Thus, the answer is false.
 *
 *   Example 3:
 *
 *   Input: nums1 = [4,6]
 *
 *   Output: true
 *
 *   Explanation:
 *
 *   - Set nums2[0] = nums1[0] = 4.
 *   - Set nums2[1] = nums1[1] = 6.
 *   - nums2 = [4, 6], and all elements are even. Thus, the answer is true.
 *
 *   Constraints:
 *
 *   - 1 <= n == nums1.length <= 10^5
 *   - 1 <= nums1[i] <= 10^9
 *   - nums1 consists of distinct integers.
 *
 * PROBLEM
 *   nums1 has n DISTINCT integers. Build nums2 where each nums2[i] is either nums1[i] itself, or nums1[i] - nums1[j] for some j != i with
 *   nums1[i] - nums1[j] >= 1. Can nums2 be made entirely odd or entirely even?
 *   [1,4,7] -> true      [2,3] -> false      [4,6] -> true
 *
 * STEP 1: RECOGNISE THE PATTERN  -- parity arithmetic + independent choices per index
 *   Each index chooses independently, so test the two target parities separately; a target works iff EVERY index has a legal option.
 *   Parity of a difference: odd - odd = even, even - odd = odd, even - even = even, odd - even = odd.
 *     TARGET EVEN: an even element is already fine. An odd element x must become x - y with the SAME parity as x removed -> y must be
 *       ODD and smaller. The smallest odd element has no smaller odd -> impossible. So "all even" works iff there is NO odd element.
 *     TARGET ODD: an odd element is fine. An even element x needs x - y odd -> y must be ODD and y < x. So it works iff every even
 *       element is larger than some odd element, i.e. (no evens at all) or (min odd < min even).  (Needs an odd to exist if any even does.)
 *   Final rule:  no odd element -> true ;  otherwise true iff there is no even element or min(odd) < min(even).
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> true (the single element is its own parity) ; all even -> true ; all odd -> true
 *   - [2,3]: the even 2 is smaller than every odd -> false ; [3,2,5]: min odd 3 > min even 2 -> false ; [1,2,..] -> true
 *   - distinctness guarantees nums1[i] - nums1[j] >= 1 is exactly "nums1[j] < nums1[i]"
 */
public class Q170_LC3876_ConstructUniformParityArrayII {

    // APPROACH 1: Brute force - for each target parity, check that every index has some legal option (O(n) options each).
    // Time O(n^2)   Space O(1)
    static boolean bruteForce(int[] a) {
        for (int parity = 0; parity < 2; parity++) {
            boolean ok = true;
            for (int i = 0; i < a.length && ok; i++) {
                boolean can = (a[i] & 1) == parity;
                for (int j = 0; j < a.length && !can; j++)
                    if (j != i && a[i] - a[j] >= 1 && ((a[i] - a[j]) & 1) == parity) can = true;
                ok = can;
            }
            if (ok) return true;
        }
        return false;
    }

    // APPROACH 2 (OPTIMAL): Only the smallest odd and the smallest even matter.
    // Time O(n)   Space O(1)
    static boolean minOddMinEven(int[] a) {
        int minOdd = Integer.MAX_VALUE, minEven = Integer.MAX_VALUE;
        for (int x : a) {
            if ((x & 1) == 1) minOdd = Math.min(minOdd, x);
            else minEven = Math.min(minEven, x);
        }
        if (minOdd == Integer.MAX_VALUE) return true;                           // all even
        if (minEven == Integer.MAX_VALUE) return true;                          // all odd
        return minOdd < minEven;                                                 // every even element has a smaller odd to subtract
    }

    /*
     * TIPS & TRICKS
     *  - Parity problems: write the 2x2 table of (even/odd) -/+ (even/odd) first; usually only ONE combination changes parity.
     *  - Independent per-index choices => check each target (all-odd / all-even) separately and AND over indices.
     *  - The minimum of a class is the hardest element to fix (it has nothing smaller to subtract) - that is the pivotal element.
     *  - Related: 3 "Uniform Parity" series, 1486, 2441, 905 Sort Array By Parity.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 4, 7}, {2, 3}, {4, 6}, {5}, {2}, {3, 2, 5}, {1, 2}, {9, 8, 2}, {7, 3, 10, 12}};
        boolean[] e = {true, false, true, true, true, false, true, false, true};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce " + i, e[i], bruteForce(t[i]));
            ck("minOddMinEven " + i, e[i], minOddMinEven(t[i]));
        }
        Random rnd = new Random(170);
        for (int it = 0; it < 20000; it++) {
            int n = 1 + rnd.nextInt(8);
            int[] pool = new int[20];
            for (int i = 0; i < 20; i++) pool[i] = i + 1;
            for (int i = 19; i > 0; i--) { int j = rnd.nextInt(i + 1), x = pool[i]; pool[i] = pool[j]; pool[j] = x; }   // distinct values
            int[] a = java.util.Arrays.copyOf(pool, n);
            ck("random", bruteForce(a) ? 1 : 0, minOddMinEven(a) ? 1 : 0);
        }
        System.out.println("LC 3876: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
