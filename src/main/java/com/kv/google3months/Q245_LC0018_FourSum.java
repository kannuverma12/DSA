package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q245 | LeetCode 18 - 4Sum   [Medium]
 * Topics: Array, Two Pointers, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 18 - 4Sum)
 *   https://leetcode.com/problems/4sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array nums of n integers, return an array of all the unique quadruplets [nums[a], nums[b], nums[c], nums[d]]
 *   such that:
 *
 *   - 0 <= a, b, c, d < n
 *   - a, b, c, and d are distinct.
 *   - nums[a] + nums[b] + nums[c] + nums[d] == target
 *
 *   You may return the answer in any order.
 *
 *   Example 1:
 *
 *   Input: nums = [1,0,-1,0,-2,2], target = 0
 *   Output: [[-2,-1,1,2],[-2,0,0,2],[-1,0,0,1]]
 *
 *   Example 2:
 *
 *   Input: nums = [2,2,2,2,2], target = 8
 *   Output: [[2,2,2,2]]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 200
 *   - -10^9 <= nums[i] <= 10^9
 *   - -10^9 <= target <= 10^9
 *
 * PROBLEM
 *   Return all UNIQUE quadruplets [a,b,c,d] (distinct indices) of nums with a + b + c + d == target.
 *   [1,0,-1,0,-2,2], 0 -> [[-2,-1,1,2],[-2,0,0,2],[-1,0,0,1]]      [2,2,2,2,2], 8 -> [[2,2,2,2]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the k-Sum ladder from Q003 3Sum: sort, fix k - 2 elements, two pointers for the rest
 *   4Sum = fix the first TWO elements (two nested loops, each skipping duplicates) + two pointers on the remainder: O(n^3).
 *   The generic version is a RECURSIVE kSum(start, k, target): for k > 2 loop an element and recurse with k - 1; base case k = 2 is
 *   the sorted two-pointer scan. Pruning with sortedness makes it fast: break when the smallest possible sum already exceeds the
 *   target, or the largest possible is below it.
 *
 * STEP 2: EDGE CASES
 *   - INTEGER OVERFLOW: four values near 10^9 sum beyond int -> add as long
 *   - duplicates: skip equal values at EVERY level (after the first use) so identical quadruplets are not repeated
 *   - fewer than 4 elements ; all equal ; target unreachable
 *   - results need not be in a particular order
 */
public class Q245_LC0018_FourSum {

    // APPROACH 1: Brute force over all index quadruples + a Set to remove duplicates.
    // Time O(n^4)   Space O(answers)
    static List<List<Integer>> bruteForce(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        Set<List<Integer>> out = new HashSet<>();
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                for (int k = j + 1; k < a.length; k++)
                    for (int l = k + 1; l < a.length; l++)
                        if ((long) a[i] + a[j] + a[k] + a[l] == target) out.add(Arrays.asList(a[i], a[j], a[k], a[l]));
        return new ArrayList<>(out);
    }

    // APPROACH 2 (OPTIMAL for k = 4): sort + two nested loops + two pointers, skipping duplicates.
    // Time O(n^3)   Space O(1) besides the output
    static List<List<Integer>> twoPointers(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int n = a.length;
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < n - 3; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;
            if ((long) a[i] + a[i + 1] + a[i + 2] + a[i + 3] > target) break;                 // smallest possible already too big
            if ((long) a[i] + a[n - 3] + a[n - 2] + a[n - 1] < target) continue;              // largest possible still too small
            for (int j = i + 1; j < n - 2; j++) {
                if (j > i + 1 && a[j] == a[j - 1]) continue;
                int lo = j + 1, hi = n - 1;
                while (lo < hi) {
                    long sum = (long) a[i] + a[j] + a[lo] + a[hi];
                    if (sum < target) lo++;
                    else if (sum > target) hi--;
                    else {
                        res.add(Arrays.asList(a[i], a[j], a[lo], a[hi]));
                        lo++; hi--;
                        while (lo < hi && a[lo] == a[lo - 1]) lo++;
                        while (lo < hi && a[hi] == a[hi + 1]) hi--;
                    }
                }
            }
        }
        return res;
    }

    // APPROACH 3: Generic recursive kSum (works for any k; the base case k == 2 is the two-pointer scan).
    // Time O(n^(k-1))   Space O(k) recursion
    static List<List<Integer>> kSum(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        return kSum(a, 0, 4, target);
    }

    private static List<List<Integer>> kSum(int[] a, int start, int k, long target) {
        List<List<Integer>> res = new ArrayList<>();
        if (start >= a.length || (long) a[start] * k > target || (long) a[a.length - 1] * k < target) return res;   // pruning
        if (k == 2) {
            int lo = start, hi = a.length - 1;
            while (lo < hi) {
                long sum = (long) a[lo] + a[hi];
                if (sum < target) lo++;
                else if (sum > target) hi--;
                else { res.add(new ArrayList<>(Arrays.asList(a[lo], a[hi]))); lo++; hi--; while (lo < hi && a[lo] == a[lo - 1]) lo++; }
            }
            return res;
        }
        for (int i = start; i < a.length - k + 1; i++) {
            if (i > start && a[i] == a[i - 1]) continue;
            for (List<Integer> sub : kSum(a, i + 1, k - 1, target - a[i])) { sub.add(0, a[i]); res.add(sub); }
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - k-Sum = sort + (k - 2) nested loops with duplicate skipping + two pointers; or recurse on k down to the k = 2 base case.
     *  - Prune using sortedness: smallest possible sum > target -> break ; largest possible sum < target -> continue.
     *  - Cast to long BEFORE adding (four 10^9 values overflow int).
     *  - Duplicate skipping rule: `if (i > start && a[i] == a[i-1]) continue;` at every level.
     *  - Related: Q003 15, Q239 16, Q199 167, 454 4Sum II (HashMap of pair sums: O(n^2)), 259, 923.
     */

    private static Set<List<Integer>> canon(List<List<Integer>> l) { return new HashSet<>(l); }

    public static void main(String[] args) {
        int[][] t = {{1, 0, -1, 0, -2, 2}, {2, 2, 2, 2, 2}, {}, {1, 2, 3}, {1000000000, 1000000000, 1000000000, 1000000000}, {-3, -1, 0, 2, 4, 5}, {0, 0, 0, 0, 0, 0}, {1, -2, -5, -4, -3, 3, 3, 5}};
        int[] target = {0, 8, 0, 6, -294967296, 2, 0, -11};
        for (int i = 0; i < t.length; i++) {
            Set<List<Integer>> ref = canon(bruteForce(t[i], target[i]));
            List<List<Integer>> a = twoPointers(t[i], target[i]), b = kSum(t[i], target[i]);
            if (a.size() != ref.size() || !canon(a).equals(ref)) throw new AssertionError("twoPointers case " + i);
            if (b.size() != ref.size() || !canon(b).equals(ref)) throw new AssertionError("kSum case " + i);
        }
        if (canon(twoPointers(t[0], 0)).size() != 3) throw new AssertionError("known example size");
        System.out.println("LC 18: all approaches passed");
    }
}
