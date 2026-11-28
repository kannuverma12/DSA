package com.kv.google3months;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q215 | LeetCode 2897 - Apply Operations on Array to Maximize Sum of Squares   [Hard]
 * Topics: Array, Hash Table, Greedy, Bit Manipulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2897 - Apply Operations on Array to Maximize Sum of Squares)
 *   https://leetcode.com/problems/apply-operations-on-array-to-maximize-sum-of-squares/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 0-indexed integer array nums and a positive integer k.
 *
 *   You can do the following operation on the array any number of times:
 *
 *   - Choose any two distinct indices i and j and simultaneously update the values of nums[i] to (nums[i] AND nums[j]) and
 *     nums[j] to (nums[i] OR nums[j]). Here, OR denotes the bitwise OR operation, and AND denotes the bitwise AND
 *     operation.
 *
 *   You have to choose k elements from the final array and calculate the sum of their squares.
 *
 *   Return the maximum sum of squares you can achieve.
 *
 *   Since the answer can be very large, return it modulo 10^9 + 7.
 *
 *   Example 1:
 *
 *   Input: nums = [2,6,5,8], k = 2
 *   Output: 261
 *   Explanation: We can do the following operations on the array:
 *   - Choose i = 0 and j = 3, then change nums[0] to (2 AND 8) = 0 and nums[3] to (2 OR 8) = 10. The resulting array is
 *     nums = [0,6,5,10].
 *   - Choose i = 2 and j = 3, then change nums[2] to (5 AND 10) = 0 and nums[3] to (5 OR 10) = 15. The resulting array is
 *     nums = [0,6,0,15].
 *   We can choose the elements 15 and 6 from the final array. The sum of squares is 152 + 62 = 261.
 *   It can be shown that this is the maximum value we can get.
 *
 *   Example 2:
 *
 *   Input: nums = [4,5,4,7], k = 3
 *   Output: 90
 *   Explanation: We do not need to apply any operations.
 *   We can choose the elements 7, 5, and 4 with a sum of squares: 72 + 52 + 42 = 90.
 *   It can be shown that this is the maximum value we can get.
 *
 *   Constraints:
 *
 *   - 1 <= k <= nums.length <= 10^5
 *   - 1 <= nums[i] <= 10^9
 *
 * PROBLEM
 *   nums and k. Operation (any number of times): pick two DISTINCT indices i, j and replace nums[i] by (nums[i] AND nums[j]),
 *   nums[j] by (nums[i] OR nums[j]). Finally choose k elements and return the maximum SUM OF SQUARES of the chosen elements,
 *   modulo 10^9 + 7.   [2,6,5,8], k=2 -> 261 (15^2 + 6^2)      [4,5,4,7], k=3 -> 90 (7^2 + 5^2 + 4^2)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the operation MOVES BITS between numbers; the multiset of bit COUNTS is invariant
 *   AND/OR is a "sort the bits": after the operation the bits of both numbers are preserved in COUNT per bit position
 *   (a bit set in both stays in both; a bit set in only one moves entirely into the OR). Repeating it lets you concentrate
 *   every bit position's set bits into as FEW numbers as possible: for bit b with cnt[b] ones, they can all sit in cnt[b]
 *   different numbers, arbitrary choice. Squares reward concentration (convexity - see Q182), so build the k LARGEST numbers:
 *       repeat k times: x = OR of 2^b for all bits b with cnt[b] > 0 ; decrement those cnt[b] ; add x^2
 *   i.e. the first number takes one copy of every available bit, the second takes the bits that still have copies, ...
 *
 * STEP 2: EDGE CASES
 *   - k = n (all elements chosen) ; k = 1 (single number = OR of everything)
 *   - values up to 10^9 (30 bits) ; squares up to ~10^18 -> compute x^2 mod p with long (x < 2^30 so x * x < 2^60 fits)
 *   - the answer is modulo 10^9 + 7 ; do not use Math.pow
 */
public class Q215_LC2897_ApplyOperationsOnArrayToMaximizeSumOfSquares {

    private static final long MOD = 1_000_000_007L;

    // APPROACH 1: Brute force - BFS over every reachable multiset of values (tiny n and small values), then pick the best k.
    // Time exponential   Space exponential   (n <= 4, values < 16)
    static long bruteForce(int[] nums, int k) {
        Set<String> seen = new HashSet<>();
        long best = 0;
        java.util.Deque<int[]> q = new java.util.ArrayDeque<>();
        int[] start = nums.clone();
        Arrays.sort(start);
        q.add(start);
        seen.add(Arrays.toString(start));
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            best = Math.max(best, topKSquares(cur, k));
            for (int i = 0; i < cur.length; i++)
                for (int j = i + 1; j < cur.length; j++) {
                    int[] next = cur.clone();
                    next[i] = cur[i] & cur[j];
                    next[j] = cur[i] | cur[j];
                    Arrays.sort(next);
                    if (seen.add(Arrays.toString(next))) q.add(next);
                }
        }
        return best % MOD;
    }

    private static long topKSquares(int[] a, int k) {                          // a sorted ascending
        long s = 0;
        for (int i = a.length - 1; i >= a.length - k; i--) s += (long) a[i] * a[i];
        return s;
    }

    // APPROACH 2 (OPTIMAL): Count the set bits per position, then greedily assemble the k largest numbers.
    // Time O(31 * (n + k))   Space O(31)
    static long bitCounting(int[] nums, int k) {
        int[] cnt = new int[31];
        for (int x : nums) for (int b = 0; b < 31; b++) if ((x >> b & 1) == 1) cnt[b]++;
        long ans = 0;
        for (int i = 0; i < k; i++) {
            long x = 0;
            for (int b = 0; b < 31; b++) if (cnt[b] > 0) { x |= 1L << b; cnt[b]--; }
            ans = (ans + x % MOD * (x % MOD)) % MOD;
        }
        return ans;
    }

    /*
     * TIPS & TRICKS
     *  - AND/OR "swap" operations preserve the NUMBER of set bits per bit position; they let you redistribute bits freely
     *    among elements. Think per-bit, not per-number.
     *  - Maximising a sum of SQUARES (convex) => concentrate the bits in as few numbers as possible: build the largest
     *    number first, then the next, ...
     *  - Always confirm such a claim against a brute force on tiny inputs (BFS over reachable states, as above).
     *  - Related: Q184 3644 (AND bounds), 2275 Largest Combination With Bitwise AND Greater Than Zero, 2680, 2871, 1863,
     *    Q182 3723 (concentrate digits), 3022 Minimize OR of Remaining Elements.
     */

    public static void main(String[] args) {
        ck("example 1", 261, bitCounting(new int[] {2, 6, 5, 8}, 2));
        ck("example 2", 90, bitCounting(new int[] {4, 5, 4, 7}, 3));
        ck("example 1 brute", 261, bruteForce(new int[] {2, 6, 5, 8}, 2));
        ck("example 2 brute", 90, bruteForce(new int[] {4, 5, 4, 7}, 3));
        Random rnd = new Random(7);
        for (int it = 0; it < 150; it++) {
            int[] a = new int[1 + rnd.nextInt(4)];
            for (int i = 0; i < a.length; i++) a[i] = 1 + rnd.nextInt(15);
            int k = 1 + rnd.nextInt(a.length);
            ck("random " + Arrays.toString(a) + " k=" + k, bruteForce(a, k), bitCounting(a, k));
        }
        int[] big = new int[100000];
        for (int i = 0; i < big.length; i++) big[i] = rnd.nextInt(1_000_000_000);
        ck("big smoke test deterministic", bitCounting(big, 50000), bitCounting(big, 50000));
        System.out.println("LC 2897: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
