package com.kv.google3months;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q139 | LeetCode 698 - Partition to K Equal Sum Subsets   [Medium]
 * Topics: Array, Dynamic Programming, Backtracking, Bit Manipulation, Bitmask DP
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 698 - Partition to K Equal Sum Subsets)
 *   https://leetcode.com/problems/partition-to-k-equal-sum-subsets/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums and an integer k, return true if it is possible to divide this array into k non-empty
 *   subsets whose sums are all equal.
 *
 *   Example 1:
 *
 *   Input: nums = [4,3,2,3,5,2,1], k = 4
 *   Output: true
 *   Explanation: It is possible to divide it into 4 subsets (5), (1, 4), (2,3), (2,3) with equal sums.
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,3,4], k = 3
 *   Output: false
 *
 *   Constraints:
 *
 *   - 1 <= k <= nums.length <= 16
 *   - 1 <= nums[i] <= 10^4
 *   - The frequency of each element is in the range [1, 4].
 *
 * PROBLEM
 *   Can nums be divided into k NON-EMPTY subsets with equal sums?   [4,3,2,3,5,2,1], k=4 -> true
 *   ({5},{1,4},{2,3},{2,3})      [1,2,3,4], k=3 -> false
 *
 * STEP 1: RECOGNISE THE PATTERN  -- bucket filling / assignment with PRUNING (NP-hard: n <= 16)
 *   target = sum / k must be an integer and every element <= target. Two classic formulations:
 *     (a) BACKTRACKING over BUCKETS: fill one bucket up to `target` at a time, choosing unused elements
 *         (index order, never reuse); when a bucket is full start the next. Prune: sort DESC (big items fail
 *         fast), skip equal values after a failed attempt, stop if the first item of an empty bucket fails.
 *     (b) BITMASK DP: dp[mask] = (sum of the chosen items) % target when `mask` can be partitioned into full
 *         buckets plus one partially-filled bucket, or -1 if impossible. 2^n * n time.
 *
 * STEP 2: EDGE CASES
 *   - k = 1 -> true ; k > n -> false ; sum % k != 0 -> false ; max element > target -> false
 *   - zeros / duplicates (skip identical attempts to avoid exponential repeats)
 *   - n up to 16 (2^16 masks) - that is the signal for bitmask DP
 */
public class Q139_LC0698_PartitionToKEqualSumSubsets {

    // APPROACH 1: Backtracking per ITEM - try placing each number in every bucket (with simple pruning).
    // Time O(k^n) worst   Space O(n + k)
    static boolean itemToBucket(int[] nums, int k) {
        int sum = Arrays.stream(nums).sum();
        if (sum % k != 0) return false;
        int target = sum / k;
        int[] a = nums.clone();
        Arrays.sort(a);
        if (a[a.length - 1] > target) return false;
        int[] bucket = new int[k];
        return place(a, a.length - 1, bucket, target);
    }

    private static boolean place(int[] a, int i, int[] bucket, int target) {
        if (i < 0) return true;
        for (int b = 0; b < bucket.length; b++) {
            if (bucket[b] + a[i] > target) continue;
            if (b > 0 && bucket[b] == bucket[b - 1]) continue;             // identical buckets are interchangeable
            bucket[b] += a[i];
            if (place(a, i - 1, bucket, target)) return true;
            bucket[b] -= a[i];
            if (bucket[b] == 0) break;                                     // an empty bucket failing means every empty bucket fails
        }
        return false;
    }

    // APPROACH 2: Backtracking per BUCKET - fill buckets one by one (usually faster).
    // Time O(k * 2^n) worst with memo-free pruning   Space O(n)
    static boolean bucketToItems(int[] nums, int k) {
        int sum = Arrays.stream(nums).sum();
        if (sum % k != 0) return false;
        int target = sum / k;
        int[] a = nums.clone();
        Arrays.sort(a);
        if (a[a.length - 1] > target) return false;
        return fill(a, new boolean[a.length], k, 0, 0, target);
    }

    private static boolean fill(int[] a, boolean[] used, int bucketsLeft, int start, int cur, int target) {
        if (bucketsLeft == 1) return true;                                 // the remaining items must sum to `target`
        if (cur == target) return fill(a, used, bucketsLeft - 1, 0, 0, target);
        for (int i = start; i < a.length; i++) {
            if (used[i] || cur + a[i] > target) continue;
            if (i > 0 && a[i] == a[i - 1] && !used[i - 1]) continue;       // skip duplicate branch
            used[i] = true;
            if (fill(a, used, bucketsLeft, i + 1, cur + a[i], target)) return true;
            used[i] = false;
        }
        return false;
    }

    // APPROACH 3 (OPTIMAL for n <= 16): Bitmask DP. dp[mask] = sum of mask's items modulo target if reachable,
    // else -1. Adding an item to a reachable mask is allowed if the current partial bucket doesn't overflow.
    // Time O(2^n * n)   Space O(2^n)
    static boolean bitmaskDp(int[] nums, int k) {
        int n = nums.length, sum = Arrays.stream(nums).sum();
        if (sum % k != 0) return false;
        int target = sum / k;
        for (int x : nums) if (x > target) return false;
        int[] dp = new int[1 << n];
        Arrays.fill(dp, -1);
        dp[0] = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (dp[mask] < 0) continue;
            for (int i = 0; i < n; i++) {
                if ((mask >> i & 1) == 1 || dp[mask] + nums[i] > target) continue;
                int next = mask | (1 << i);
                dp[next] = (dp[mask] + nums[i]) % target;                  // a full bucket wraps to 0
            }
        }
        return dp[(1 << n) - 1] == 0;
    }

    /*
     * TIPS & TRICKS
     *  - n <= 16 or 20 and "partition / assign" => BITMASK DP over subsets (state = which items are used).
     *  - Backtracking pruning checklist: sort descending; skip equal values after a failure; abort if an EMPTY
     *    bucket cannot take the current item; precheck divisibility and the max-element bound.
     *  - Fill buckets one at a time (bucketToItems) instead of placing items into k buckets - far fewer symmetric
     *    states.
     *  - Related: 416 Partition Equal Subset Sum (k = 2, DP on sums), 473 Matchsticks to Square, 2305 Fair
     *    Distribution of Cookies, 1723, 1986, 1815.
     */

    public static void main(String[] args) {
        int[][] a = {{4, 3, 2, 3, 5, 2, 1}, {1, 2, 3, 4}, {2, 2, 2, 2, 3, 4, 5}, {1}, {1, 1, 1, 1}, {10, 10, 10, 7, 7, 7, 7, 7, 7, 6, 6, 6}, {5, 5, 5, 5, 4, 4, 4, 4, 3, 3, 3, 3}, {2, 2, 10, 5, 2, 7, 2, 2, 13}};
        int[] k = {4, 3, 4, 1, 2, 3, 4, 3};
        boolean[] e = {true, false, false, true, true, true, true, true};
        for (int i = 0; i < a.length; i++) {
            ck("itemToBucket", e[i], itemToBucket(a[i], k[i]));
            ck("bucketToItems", e[i], bucketToItems(a[i], k[i]));
            ck("bitmaskDp", e[i], bitmaskDp(a[i], k[i]));
        }
        System.out.println("LC 698: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
