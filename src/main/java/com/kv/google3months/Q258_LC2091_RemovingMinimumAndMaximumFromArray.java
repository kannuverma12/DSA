package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q258 | LeetCode 2091 - Removing Minimum and Maximum From Array   [Medium]
 * Topics: Array, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2091 - Removing Minimum and Maximum From Array)
 *   https://leetcode.com/problems/removing-minimum-and-maximum-from-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 0-indexed array of distinct integers nums.
 *
 *   There is an element in nums that has the lowest value and an element that has the highest value. We call them the
 *   minimum and maximum respectively. Your goal is to remove both these elements from the array.
 *
 *   A deletion is defined as either removing an element from the front of the array or removing an element from the back
 *   of the array.
 *
 *   Return the minimum number of deletions it would take to remove both the minimum and maximum element from the array.
 *
 *   Example 1:
 *
 *   Input: nums = [2,10,7,5,4,1,8,6]
 *   Output: 5
 *   Explanation:
 *   The minimum element in the array is nums[5], which is 1.
 *   The maximum element in the array is nums[1], which is 10.
 *   We can remove both the minimum and maximum by removing 2 elements from the front and 3 elements from the back.
 *   This results in 2 + 3 = 5 deletions, which is the minimum number possible.
 *
 *   Example 2:
 *
 *   Input: nums = [0,-4,19,1,8,-2,-3,5]
 *   Output: 3
 *   Explanation:
 *   The minimum element in the array is nums[1], which is -4.
 *   The maximum element in the array is nums[2], which is 19.
 *   We can remove both the minimum and maximum by removing 3 elements from the front.
 *   This results in only 3 deletions, which is the minimum number possible.
 *
 *   Example 3:
 *
 *   Input: nums = [101]
 *   Output: 1
 *   Explanation:
 *   There is only one element in the array, which makes it both the minimum and maximum element.
 *   We can remove it with 1 deletion.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - -10^5 <= nums[i] <= 10^5
 *   - The integers in nums are distinct.
 *
 * PROBLEM
 *   nums has DISTINCT integers. A move removes either the FIRST or the LAST element. Return the minimum number of moves needed to
 *   remove BOTH the minimum element and the maximum element.
 *   [2,10,7,5,4,1,8,6] -> 5      [0,-4,19,1,8,-2,-3,5] -> 3      [101] -> 1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- two target POSITIONS, three strategies, take the minimum
 *   Let the two target indices be a = min(idxMin, idxMax) and b = max(idxMin, idxMax). Everything between the two moves we make must
 *   cover both. Only three sensible plans exist:
 *       1) remove from the FRONT until b is gone:                 b + 1 moves
 *       2) remove from the BACK until a is gone:                  n - a moves
 *       3) remove from the FRONT up to a, and from the BACK up to b:   (a + 1) + (n - b) moves
 *   The answer is the minimum of the three. No simulation needed. Brute force: try every number of front removals f and back
 *   removals g and check that both targets lie in the removed prefix/suffix.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 (min and max are the same element) -> 1 ; min and max adjacent ; both near the same end
 *   - the min/max may appear in either order - normalise with min()/max()
 *   - removing from both ends must not double count (the (a+1) + (n-b) plan is valid because a < b)
 */
public class Q258_LC2091_RemovingMinimumAndMaximumFromArray {

    // APPROACH 1: Brute force - try every (front removals f, back removals g) with f + g <= n.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a) {
        int n = a.length, iMin = 0, iMax = 0;
        for (int i = 1; i < n; i++) { if (a[i] < a[iMin]) iMin = i; if (a[i] > a[iMax]) iMax = i; }
        int best = n;
        for (int f = 0; f <= n; f++)
            for (int g = 0; f + g <= n; g++) {
                boolean minGone = iMin < f || iMin >= n - g, maxGone = iMax < f || iMax >= n - g;
                if (minGone && maxGone) best = Math.min(best, f + g);
            }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Positions + the three-plan minimum.
    // Time O(n)   Space O(1)
    static int threePlans(int[] a) {
        int n = a.length, iMin = 0, iMax = 0;
        for (int i = 1; i < n; i++) { if (a[i] < a[iMin]) iMin = i; if (a[i] > a[iMax]) iMax = i; }
        int lo = Math.min(iMin, iMax), hi = Math.max(iMin, iMax);
        int front = hi + 1;                                                    // remove only from the front
        int back = n - lo;                                                     // remove only from the back
        int both = (lo + 1) + (n - hi);                                        // front up to lo, back down to hi
        return Math.min(front, Math.min(back, both));
    }

    /*
     * TIPS & TRICKS
     *  - "Remove from either end until X and Y are gone" => only the POSITIONS of X and Y matter; enumerate the (few) end strategies:
     *    front-only, back-only, split. Take the minimum.
     *  - Always normalise to lo = min(positions), hi = max(positions).
     *  - Brute force over (front count, back count) is a great sanity check for such greedy formulas.
     *  - Related: Q092 1658 (remove from both ends -> maximise the middle), 1423 Maximum Points You Can Obtain from Cards, 2155, 2078.
     */

    public static void main(String[] args) {
        int[][] t = {{2, 10, 7, 5, 4, 1, 8, 6}, {0, -4, 19, 1, 8, -2, -3, 5}, {101}, {1, 2}, {2, 1}, {5, 1, 2, 3, 9}, {1, 5, 9, 3, 2}, {3, 1, 2, 9, 4, 6}};
        int[] e = {5, 3, 1, 2, 2, 3, 3, 4};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("threePlans", e[i], threePlans(t[i]));
        }
        Random rnd = new Random(11);
        for (int it = 0; it < 3000; it++) {
            int n = 1 + rnd.nextInt(12);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = i;
            for (int i = n - 1; i > 0; i--) { int j = rnd.nextInt(i + 1), x = a[i]; a[i] = a[j]; a[j] = x; }       // distinct values
            ck("random", bruteForce(a), threePlans(a));
        }
        System.out.println("LC 2091: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
