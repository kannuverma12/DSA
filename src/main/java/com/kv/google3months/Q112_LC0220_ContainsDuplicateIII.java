package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

/**
 * =====================================================================================
 * Q112 | LeetCode 220 - Contains Duplicate III   [Hard]
 * Topics: Array, Sliding Window, Sorting, Bucket Sort, Ordered Set
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 220 - Contains Duplicate III)
 *   https://leetcode.com/problems/contains-duplicate-iii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums and two integers indexDiff and valueDiff.
 *
 *   Find a pair of indices (i, j) such that:
 *
 *   - i != j,
 *   - abs(i - j) <= indexDiff.
 *   - abs(nums[i] - nums[j]) <= valueDiff, and
 *
 *   Return true if such pair exists or false otherwise.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3,1], indexDiff = 3, valueDiff = 0
 *   Output: true
 *   Explanation: We can choose (i, j) = (0, 3).
 *   We satisfy the three conditions:
 *   i != j --> 0 != 3
 *   abs(i - j) <= indexDiff --> abs(0 - 3) <= 3
 *   abs(nums[i] - nums[j]) <= valueDiff --> abs(1 - 1) <= 0
 *
 *   Example 2:
 *
 *   Input: nums = [1,5,9,1,5,9], indexDiff = 2, valueDiff = 3
 *   Output: false
 *   Explanation: After trying all the possible pairs (i, j), we cannot satisfy the three conditions, so we return false.
 *
 *   Constraints:
 *
 *   - 2 <= nums.length <= 10^5
 *   - -10^9 <= nums[i] <= 10^9
 *   - 1 <= indexDiff <= nums.length
 *   - 0 <= valueDiff <= 10^9
 *
 * PROBLEM
 *   Do there exist indices i != j with |i - j| <= indexDiff AND |nums[i] - nums[j]| <= valueDiff?
 *   [1,2,3,1], indexDiff=3, valueDiff=0 -> true      [1,5,9,1,5,9], 2, 3 -> false
 *
 * STEP 1: RECOGNISE THE PATTERN  -- sliding window of size k + an "almost equal" lookup
 *   Keep a window of the last `indexDiff` elements. For the new value x we need to know: is there a window
 *   element in [x - t, x + t]?  Two good data structures:
 *     (a) ORDERED SET (TreeSet): ceiling(x - t) <= x + t ?        O(n log k)
 *     (b) BUCKETS of width (t + 1): two values in the same bucket differ by <= t; values in ADJACENT buckets
 *         need an explicit difference check. At most one element per bucket exists (else we would have
 *         already returned true). O(n) average.
 *
 * STEP 2: EDGE CASES
 *   - valueDiff = 0 (plain "contains nearby duplicate", Q-LC 219) ; indexDiff = 0 -> false
 *   - OVERFLOW: nums[i] - t can underflow int -> use long
 *   - NEGATIVE numbers: bucket id must use floor division (x / (t+1) rounds toward 0 for negatives!)
 *   - remove the element that falls out of the window BEFORE/AFTER checking consistently
 */
public class Q112_LC0220_ContainsDuplicateIII {

    // APPROACH 1: Brute force - compare every pair within the index window.
    // Time O(n * k)   Space O(1)
    static boolean bruteForce(int[] a, int k, int t) {
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length && j - i <= k; j++)
                if (Math.abs((long) a[i] - a[j]) <= t) return true;
        return false;
    }

    // APPROACH 2: Sliding window + TreeSet (ceiling lookup).
    // Time O(n log k)   Space O(k)
    static boolean treeSet(int[] a, int k, int t) {
        TreeSet<Long> window = new TreeSet<>();
        for (int i = 0; i < a.length; i++) {
            long x = a[i];
            Long ceil = window.ceiling(x - t);                       // smallest element >= x - t
            if (ceil != null && ceil <= x + t) return true;
            window.add(x);
            if (i >= k) window.remove((long) a[i - k]);              // keep at most k previous elements
        }
        return false;
    }

    // APPROACH 3 (OPTIMAL): Bucket sort - bucket width t + 1.
    // Time O(n)   Space O(k)
    static boolean buckets(int[] a, int k, int t) {
        if (t < 0 || k <= 0) return false;
        Map<Long, Long> bucket = new HashMap<>();
        long width = (long) t + 1;
        for (int i = 0; i < a.length; i++) {
            long x = a[i], id = Math.floorDiv(x, width);
            if (bucket.containsKey(id)) return true;                                  // same bucket: difference <= t
            Long left = bucket.get(id - 1), right = bucket.get(id + 1);
            if (left != null && x - left <= t) return true;
            if (right != null && right - x <= t) return true;
            bucket.put(id, x);
            if (i >= k) bucket.remove(Math.floorDiv((long) a[i - k], width));         // evict the element leaving the window
        }
        return false;
    }

    /*
     * TIPS & TRICKS
     *  - "Near in index AND near in value" => sliding window + ordered structure (TreeSet floor/ceiling) or
     *    bucket hashing with width = diff + 1 (pigeonhole: one element per bucket).
     *  - Floor division for negative values: Math.floorDiv(x, w).
     *  - Promote to long before subtracting: nums[i] - t can overflow.
     *  - Related: 217, 219 Contains Duplicate II (HashSet window), 1438, 683, 855, 2817 Minimum Absolute
     *    Difference Between Elements With Constraint, 352, 729/731 (ordered set).
     */

    public static void main(String[] args) {
        int[][] a = {{1, 2, 3, 1}, {1, 0, 1, 1}, {1, 5, 9, 1, 5, 9}, {-3, 3}, {Integer.MIN_VALUE, Integer.MAX_VALUE}, {1}, {2, 2}, {4, 1, 6, 3}, {-1, -1}, {7, 1, 3}, {10, 100, 11, 9, 100, 10}};
        int[] k = {3, 1, 2, 2, 1, 1, 3, 100, 1, 2, 1};
        int[] t = {0, 2, 3, 4, Integer.MAX_VALUE, 0, 0, 1, 0, 2, 1};
        for (int i = 0; i < a.length; i++) {
            boolean e = bruteForce(a[i], k[i], t[i]);
            ck("treeSet", e, treeSet(a[i], k[i], t[i]));
            ck("buckets", e, buckets(a[i], k[i], t[i]));
        }
        ck("known1", true, buckets(a[0], 3, 0));
        ck("known2", true, buckets(a[1], 1, 2));
        ck("known3", false, buckets(a[2], 2, 3));
        java.util.Random rnd = new java.util.Random(31);
        for (int it = 0; it < 5000; it++) {
            int[] arr = new int[1 + rnd.nextInt(12)];
            for (int i = 0; i < arr.length; i++) arr[i] = rnd.nextInt(41) - 20;
            int kk = 1 + rnd.nextInt(5), tt = rnd.nextInt(6);
            boolean e = bruteForce(arr, kk, tt);
            ck("random treeSet", e, treeSet(arr, kk, tt));
            ck("random buckets", e, buckets(arr, kk, tt));
        }
        System.out.println("LC 220: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
