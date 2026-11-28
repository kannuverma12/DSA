package com.kv.google3months;

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * Q239 | LeetCode 16 - 3Sum Closest   [Medium]
 * Topics: Array, Two Pointers, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 16 - 3Sum Closest)
 *   https://leetcode.com/problems/3sum-closest/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums of length n and an integer target.
 *
 *   Find three integers at distinct indices in nums such that the sum is closest to target.
 *
 *   Return the sum of the three integers.
 *
 *   You may assume that each input would have exactly one solution.
 *
 *   Example 1:
 *
 *   Input: nums = [-1,2,1,-4], target = 1
 *   Output: 2
 *   Explanation: The sum that is closest to the target is 2. (-1 + 2 + 1 = 2).
 *
 *   Example 2:
 *
 *   Input: nums = [0,0,0], target = 1
 *   Output: 0
 *   Explanation: The sum that is closest to the target is 0. (0 + 0 + 0 = 0).
 *
 *   Constraints:
 *
 *   - 3 <= nums.length <= 500
 *   - -1000 <= nums[i] <= 1000
 *   - -10^4 <= target <= 10^4
 *
 * PROBLEM
 *   Find three integers in nums whose sum is CLOSEST to `target` and return that sum (exactly one such sum exists).
 *   [-1,2,1,-4], target=1 -> 2 (-1 + 2 + 1)      [0,0,0], target=1 -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Q003 3Sum with a "closest" objective (sort + fix one + two pointers)
 *   Sort. For each i run two pointers lo = i + 1, hi = n - 1 on the rest:
 *       sum = a[i] + a[lo] + a[hi]; update best if |sum - target| is smaller;
 *       sum < target -> lo++ (need more)     sum > target -> hi-- (need less)     sum == target -> return target (cannot do better)
 *   Because the array is sorted, moving a pointer in the right direction discards candidates that are provably no better.
 *   O(n^2) time, O(1) space. No dedup of triplets is needed for correctness (only an optimisation).
 *
 * STEP 2: EDGE CASES
 *   - exactly three elements ; an exact match (early return) ; all positive / all negative ; duplicates
 *   - use long (or int carefully) for the difference: values up to 1000 and target up to 10^4 are fine in int, but
 *     (long) is safer if constraints grow
 *   - track the best SUM, not the best difference
 */
public class Q239_LC0016_ThreeSumClosest {

    // APPROACH 1: Brute force - all triples.
    // Time O(n^3)   Space O(1)
    static int bruteForce(int[] a, int target) {
        long best = Long.MAX_VALUE;
        int bestSum = 0;
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                for (int k = j + 1; k < a.length; k++) {
                    int sum = a[i] + a[j] + a[k];
                    if (Math.abs((long) sum - target) < best) { best = Math.abs((long) sum - target); bestSum = sum; }
                }
        return bestSum;
    }

    // APPROACH 2: Sort, fix i, binary search the best partner sum for each pair (i, j).
    // Time O(n^2 log n)   Space O(1)
    static int binarySearch(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        long best = Long.MAX_VALUE;
        int bestSum = 0;
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++) {
                int need = target - a[i] - a[j];
                int lo = j + 1, hi = a.length - 1;                                  // first index >= need in (j, n)
                while (lo < hi) { int mid = lo + (hi - lo) / 2; if (a[mid] >= need) hi = mid; else lo = mid + 1; }
                for (int k : new int[] {lo - 1, lo}) {                              // the two neighbours around `need`
                    if (k <= j || k >= a.length) continue;
                    int sum = a[i] + a[j] + a[k];
                    if (Math.abs((long) sum - target) < best) { best = Math.abs((long) sum - target); bestSum = sum; }
                }
            }
        return bestSum;
    }

    // APPROACH 3 (OPTIMAL): Sort + two pointers.
    // Time O(n^2)   Space O(1)
    static int twoPointers(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int bestSum = a[0] + a[1] + a[2];
        for (int i = 0; i < a.length - 2; i++) {
            int lo = i + 1, hi = a.length - 1;
            while (lo < hi) {
                int sum = a[i] + a[lo] + a[hi];
                if (Math.abs((long) sum - target) < Math.abs((long) bestSum - target)) bestSum = sum;
                if (sum == target) return sum;                                       // cannot be closer
                if (sum < target) lo++; else hi--;
            }
        }
        return bestSum;
    }

    /*
     * TIPS & TRICKS
     *  - k-Sum family with sorted input: fix k - 2 elements and run two pointers on the rest. "Closest" = track the best
     *    |sum - target|; an exact hit allows an early return.
     *  - Pointer rule: sum too small -> move the LOW pointer up; too large -> move the HIGH pointer down.
     *  - Initialise the best sum with a REAL triple (first three elements), not 0 or MAX_VALUE arithmetic that overflows.
     *  - Related: Q003 15 3Sum, Q199 167 Two Sum II, 18 4Sum (Q245), 259 3Sum Smaller, 923 3Sum With Multiplicity, 611.
     */

    public static void main(String[] args) {
        int[][] t = {{-1, 2, 1, -4}, {0, 0, 0}, {1, 1, 1, 0}, {4, 0, 5, -5, 3, 3, 0, -4, -5}, {1, 2, 5, 10, 11}, {-100, -98, -2, -1}, {10, 20, 30, 40}};
        int[] target = {1, 1, -100, -2, 12, -101, 5};
        int[] e = {2, 0, 2, -2, 13, -101, 60};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i], target[i]));
            ck("binarySearch", e[i], binarySearch(t[i], target[i]));
            ck("twoPointers", e[i], twoPointers(t[i], target[i]));
        }
        Random rnd = new Random(26);
        for (int it = 0; it < 2000; it++) {
            int[] a = new int[3 + rnd.nextInt(8)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(41) - 20;
            int tg = rnd.nextInt(81) - 40;
            int b = bruteForce(a, tg);
            if (Math.abs(b - tg) != Math.abs(twoPointers(a, tg) - tg)) throw new AssertionError("random twoPointers");
            if (Math.abs(b - tg) != Math.abs(binarySearch(a, tg) - tg)) throw new AssertionError("random binarySearch");
        }
        System.out.println("LC 16: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
