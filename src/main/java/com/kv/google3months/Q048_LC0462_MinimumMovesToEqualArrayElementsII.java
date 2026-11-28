package com.kv.google3months;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q048 | LeetCode 462 - Minimum Moves to Equal Array Elements II   [Medium]
 * Topics: Array, Math, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 462 - Minimum Moves to Equal Array Elements II)
 *   https://leetcode.com/problems/minimum-moves-to-equal-array-elements-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums of size n, return the minimum number of moves required to make all array elements equal.
 *
 *   In one move, you can increment or decrement an element of the array by 1.
 *
 *   Test cases are designed so that the answer will fit in a 32-bit integer.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3]
 *   Output: 2
 *   Explanation:
 *   Only two moves are needed (remember each move increments or decrements one element):
 *   [1,2,3]  =>  [2,2,3]  =>  [2,2,2]
 *
 *   Example 2:
 *
 *   Input: nums = [1,10,2,9]
 *   Output: 16
 *
 *   Constraints:
 *
 *   - n == nums.length
 *   - 1 <= nums.length <= 10^5
 *   - -10^9 <= nums[i] <= 10^9
 *
 * PROBLEM
 *   One move = increment or decrement ANY element by 1. Minimum moves to make all elements equal?
 *   [1,2,3] -> 2 (to 2)        [1,10,2,9] -> 16 (to 2..9)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "minimise sum of absolute deviations => MEDIAN"
 *   Cost(t) = sum |a[i] - t| is a convex piecewise-linear function; its minimum is at the MEDIAN
 *   (any value between the two middle elements for even n). Intuition: moving t right by 1 helps the
 *   elements on the right and hurts those on the left; the balance point has half on each side.
 *   (Mean minimises SQUARED deviations; median minimises ABSOLUTE deviations.)
 *
 * STEP 2: EDGE CASES
 *   - single element -> 0 ; all equal -> 0
 *   - even length (either middle element works) ; negative numbers
 *   - sum can exceed int -> long
 */
public class Q048_LC0462_MinimumMovesToEqualArrayElementsII {

    // APPROACH 1: Brute force - try every array element (the optimum is attained at one) as target.
    // Time O(n^2)   Space O(1)
    static long bruteForce(int[] a) {
        long best = Long.MAX_VALUE;
        for (int t : a) {
            long cost = 0;
            for (int x : a) 
                cost += Math.abs((long) x - t);
            best = Math.min(best, cost);
        }
        return best;
    }

    // APPROACH 2: Sort, take the median, sum distances.
    // Time O(n log n)   Space O(1)
    static long sortMedian(int[] a) {
        int[] c = a.clone();
        Arrays.sort(c);
        int med = c[c.length / 2];
        long cost = 0;
        for (int x : c) 
            cost += Math.abs((long) x - med);
        return cost;
    }

    // APPROACH 3: Sort + two pointers pairing smallest with largest.
    // Each pair (lo, hi) contributes exactly hi - lo moves (meet anywhere in between) - no median needed.
    // Time O(n log n)   Space O(1)
    static long pairing(int[] a) {
        int[] c = a.clone();
        Arrays.sort(c);
        long cost = 0;
        for (int i = 0, j = c.length - 1; i < j; i++, j--) 
            cost += (long) c[j] - c[i];
        return cost;
    }

    // APPROACH 4 (OPTIMAL): Quickselect the median in O(n) average, then sum distances.
    // Time O(n) average   Space O(1)
    static long quickSelectMedian(int[] a) {
        int[] c = a.clone();
        int med = select(c, c.length / 2);
        long cost = 0;
        for (int x : c) cost += Math.abs((long) x - med);
        return cost;
    }

    private static int select(int[] c, int target) {
        int lo = 0, hi = c.length - 1;
        java.util.Random rnd = new java.util.Random();
        while (lo < hi) {
            int pivot = c[lo + rnd.nextInt(hi - lo + 1)], lt = lo, gt = hi, i = lo;
            while (i <= gt) {
                if (c[i] < pivot) { int t = c[lt]; c[lt++] = c[i]; c[i++] = t; }
                else if (c[i] > pivot) { int t = c[gt]; c[gt--] = c[i]; c[i] = t; }
                else i++;
            }
            if (target < lt) hi = lt - 1; else if (target > gt) lo = gt + 1; else return pivot;
        }
        return c[lo];
    }

    /*
     * TIPS & TRICKS
     *  - "Make all equal with +/-1 moves" => median. "Minimise squared distances" => mean.
     *  - Pairing trick: sum over (a[n-1-i] - a[i]) removes the need to compute the median.
     *  - 1D facility location (best post-office position) = median. In 2D with Manhattan distance,
     *    treat x and y independently (296 Best Meeting Point).
     *  - Related: 453 (Min Moves I: +1 to n-1 elems = reduce to min), 296, 1478 Allocate Mailboxes, 2448, 2602.
     */

    public static void main(String[] args) {
        int[][] a = {{1, 2, 3}, {1, 10, 2, 9}, {1}, {5, 5, 5}, {-1, 1}, {1, 0, 0, 8, 6}, {1000000000, -1000000000, 0}};
        long[] e = {2, 16, 0, 0, 2, 14, 2000000000L};
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i]));
            ck("sortMedian", e[i], sortMedian(a[i]));
            ck("pairing", e[i], pairing(a[i]));
            ck("quickSelectMedian", e[i], quickSelectMedian(a[i]));
        }
        System.out.println("LC 462: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
