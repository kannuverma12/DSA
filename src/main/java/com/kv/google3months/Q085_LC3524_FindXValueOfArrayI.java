package com.kv.google3months;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q085 | LeetCode 3524 - Find X Value of Array I   [Medium]
 * Topics: Array, Math, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3524 - Find X Value of Array I)
 *   https://leetcode.com/problems/find-x-value-of-array-i/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of positive integers nums, and a positive integer k.
 *
 *   You are allowed to perform an operation once on nums, where in each operation you can remove any non-overlapping
 *   prefix and suffix from nums such that nums remains non-empty.
 *
 *   You need to find the x-value of nums, which is the number of ways to perform this operation so that the product of the
 *   remaining elements leaves a remainder of x when divided by k.
 *
 *   Return an array result of size k where result[x] is the x-value of nums for 0 <= x <= k - 1.
 *
 *   A prefix of an array is a subarray that starts from the beginning of the array and extends to any point within it.
 *
 *   A suffix of an array is a subarray that starts at any point within the array and extends to the end of the array.
 *
 *   Note that the prefix and suffix to be chosen for the operation can be empty.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3,4,5], k = 3
 *
 *   Output: [9,2,4]
 *
 *   Explanation:
 *
 *   - For x = 0, the possible operations include all possible ways to remove non-overlapping prefix/suffix that do not
 *     remove nums[2] == 3.
 *
 *   - For x = 1, the possible operations are:
 *   - Remove the empty prefix and the suffix [2, 3, 4, 5]. nums becomes [1].
 *   - Remove the prefix [1, 2, 3] and the suffix [5]. nums becomes [4].
 *   - For x = 2, the possible operations are:
 *   - Remove the empty prefix and the suffix [3, 4, 5]. nums becomes [1, 2].
 *   - Remove the prefix [1] and the suffix [3, 4, 5]. nums becomes [2].
 *   - Remove the prefix [1, 2, 3] and the empty suffix. nums becomes [4, 5].
 *   - Remove the prefix [1, 2, 3, 4] and the empty suffix. nums becomes [5].
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,4,8,16,32], k = 4
 *
 *   Output: [18,1,2,0]
 *
 *   Explanation:
 *
 *   - For x = 0, the only operations that do not result in x = 0 are:
 *   - Remove the empty prefix and the suffix [4, 8, 16, 32]. nums becomes [1, 2].
 *   - Remove the empty prefix and the suffix [2, 4, 8, 16, 32]. nums becomes [1].
 *   - Remove the prefix [1] and the suffix [4, 8, 16, 32]. nums becomes [2].
 *   - For x = 1, the only possible operation is:
 *   - Remove the empty prefix and the suffix [2, 4, 8, 16, 32]. nums becomes [1].
 *   - For x = 2, the possible operations are:
 *   - Remove the empty prefix and the suffix [4, 8, 16, 32]. nums becomes [1, 2].
 *   - Remove the prefix [1] and the suffix [4, 8, 16, 32]. nums becomes [2].
 *   - For x = 3, there is no possible way to perform the operation.
 *
 *   Example 3:
 *
 *   Input: nums = [1,1,2,1,1], k = 2
 *
 *   Output: [9,6]
 *
 *   Constraints:
 *
 *   - 1 <= nums[i] <= 10^9
 *   - 1 <= nums.length <= 10^5
 *   - 1 <= k <= 5
 *
 * PROBLEM
 *   Given positive integers nums and a positive integer k (k <= 5). You may remove a prefix and a suffix
 *   (possibly empty) as long as the remaining SUBARRAY is non-empty. For every x in [0, k-1] count the
 *   subarrays whose PRODUCT leaves remainder x when divided by k. Return result[0..k-1].
 *   nums=[1,2,3,4,5], k=3 -> [9,2,4]        nums=[1,1,2,1,1], k=2 -> [9,6]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "count subarrays by a modular state ending at i"
 *   Products blow up, but we only need them MODULO k. Let cnt[r] = number of subarrays ENDING at the
 *   current index whose product mod k equals r. Extending each of them with a new element a:
 *        newCnt[(r * a) % k] += cnt[r]          (extend old subarrays)
 *        newCnt[a % k]       += 1               (the subarray [a] alone)
 *   Add newCnt to the global answer after every element. State space = k (<= 5), so O(n * k).
 *   General idea: a rolling "distribution of states over subarrays ending here" - the same technique as
 *   counting subarrays with a given prefix property (Q042) but the transition is multiplication.
 *
 * STEP 2: EDGE CASES
 *   - k = 1 -> everything is remainder 0: result = [n(n+1)/2]
 *   - element divisible by k wipes the state: all extended products become 0
 *   - counts reach n(n+1)/2 ~ 5*10^9 for n = 10^5 -> use long
 */
public class Q085_LC3524_FindXValueOfArrayI {

    // APPROACH 1: Brute force - for every start keep a running product mod k.
    // Time O(n^2)   Space O(k)
    static long[] bruteForce(int[] nums, int k) {
        long[] res = new long[k];
        for (int i = 0; i < nums.length; i++) {
            int prod = 1 % k;
            for (int j = i; j < nums.length; j++) {
                prod = prod * (nums[j] % k) % k;
                res[prod]++;
            }
        }
        return res;
    }

    // APPROACH 2 (OPTIMAL): DP over remainder counts of subarrays ending at each index.
    // Time O(n * k)   Space O(k)
    static long[] remainderDp(int[] nums, int k) {
        long[] res = new long[k], cnt = new long[k];
        for (int a : nums) {
            long[] next = new long[k];
            int m = a % k;
            for (int r = 0; r < k; r++) next[r * m % k] += cnt[r];     // extend the existing subarrays
            next[m]++;                                                // start a new subarray at this element
            for (int r = 0; r < k; r++) res[r] += next[r];
            cnt = next;
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "Count subarrays by a small-state property" => DP over subarrays ENDING at i with a count per
     *    state, transition each state by the new element, +1 for the single-element subarray.
     *  - Work modulo k immediately; products never need to be materialised.
     *  - k small (<= 5) => O(n * k). The same skeleton counts subarrays by GCD (GCD of subarray), by AND/OR
     *    value (bitwise states), by parity.
     *  - Related: 3525 (Find X Value of Array II), 1177, 2444 Count Subarrays With Fixed Bounds, 560, 974,
     *    1524 Number of Sub-arrays With Odd Sum, 2262.
     */

    public static void main(String[] args) {
        int[][] nums = {{1, 2, 3, 4, 5}, {1, 2, 4, 8, 16, 32}, {1, 1, 2, 1, 1}, {7}, {3, 3, 3}, {2, 4, 6}};
        int[] k = {3, 4, 2, 1, 3, 5};
        long[][] e = {{9, 2, 4}, {18, 1, 2, 0}, {9, 6}, {1}, {6, 0, 0}, null};
        for (int i = 0; i < nums.length; i++) {
            long[] bf = bruteForce(nums[i], k[i]);
            ck("remainderDp", bf, remainderDp(nums[i], k[i]));
            if (e[i] != null) ck("known", e[i], bf);
        }
        java.util.Random rnd = new java.util.Random(3);
        for (int it = 0; it < 200; it++) {
            int[] a = new int[1 + rnd.nextInt(30)];
            for (int i = 0; i < a.length; i++) a[i] = 1 + rnd.nextInt(50);
            int kk = 1 + rnd.nextInt(5);
            ck("random", bruteForce(a, kk), remainderDp(a, kk));
        }
        System.out.println("LC 3524: all approaches passed");
    }

    private static void ck(String n, long[] e, long[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
