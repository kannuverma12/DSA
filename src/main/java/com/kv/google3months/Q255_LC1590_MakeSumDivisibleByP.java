package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * =====================================================================================
 * Q255 | LeetCode 1590 - Make Sum Divisible by P   [Medium]
 * Topics: Array, Hash Table, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1590 - Make Sum Divisible by P)
 *   https://leetcode.com/problems/make-sum-divisible-by-p/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of positive integers nums, remove the smallest subarray (possibly empty) such that the sum of the
 *   remaining elements is divisible by p. It is not allowed to remove the whole array.
 *
 *   Return the length of the smallest subarray that you need to remove, or -1 if it's impossible.
 *
 *   A subarray is defined as a contiguous block of elements in the array.
 *
 *   Example 1:
 *
 *   Input: nums = [3,1,4,2], p = 6
 *   Output: 1
 *   Explanation: The sum of the elements in nums is 10, which is not divisible by 6. We can remove the subarray [4], and
 *   the sum of the remaining elements is 6, which is divisible by 6.
 *
 *   Example 2:
 *
 *   Input: nums = [6,3,5,2], p = 9
 *   Output: 2
 *   Explanation: We cannot remove a single element to get a sum divisible by 9. The best way is to remove the subarray
 *   [5,2], leaving us with [6,3] with sum 9.
 *
 *   Example 3:
 *
 *   Input: nums = [1,2,3], p = 3
 *   Output: 0
 *   Explanation: Here the sum is 6. which is already divisible by 3. Thus we do not need to remove anything.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - 1 <= nums[i] <= 10^9
 *   - 1 <= p <= 10^9
 *
 * PROBLEM
 *   Remove the SMALLEST (possibly empty) contiguous subarray - but NOT the whole array - so that the sum of the remaining elements is
 *   divisible by p. Return its length, or -1 if impossible.
 *   [3,1,4,2], p=6 -> 1      [6,3,5,2], p=9 -> 2      [1,2,3], p=3 -> 0      [1,2,3], p=7 -> -1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- prefix remainders + HashMap of LAST index (the divisibility cousin of Q042 / Q043 / Q144)
 *   Let need = total % p. If need == 0 the answer is 0. Otherwise we must remove a subarray whose sum % p == need (so the remainder
 *   becomes 0). With prefix remainders pre[i] (sum of the first i elements mod p), subarray (j, i] has remainder need iff
 *        pre[i] - pre[j] == need (mod p)   <=>   pre[j] == (pre[i] - need + p) % p
 *   Scan i left to right keeping a map  remainder -> LATEST index j  (latest = shortest subarray). Update the answer with i - j and
 *   store pre[i] AFTER the query. Seed pre = 0 at index -1... (index 0 in 1-based prefix terms).
 *   "Not the whole array": if the best length equals n, return -1.
 *
 * STEP 2: EDGE CASES
 *   - total already divisible -> 0 ; the only valid removal is the whole array -> -1 ; p larger than the total
 *   - sums up to 10^5 * 10^9 -> use long (or reduce every element mod p first)
 *   - negative remainder after subtraction: add p before % p
 *   - store the LAST index of each remainder (overwrite), not the first
 */
public class Q255_LC1590_MakeSumDivisibleByP {

    // APPROACH 1: Brute force - try every subarray to remove, check the remaining sum.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a, int p) {
        long total = 0;
        for (int x : a) total += x;
        int best = Integer.MAX_VALUE, n = a.length;
        for (int i = 0; i < n; i++) {
            long removed = 0;
            for (int j = i; j < n; j++) {
                removed += a[j];
                if (j - i + 1 < n && (total - removed) % p == 0) best = Math.min(best, j - i + 1);
            }
        }
        if (total % p == 0) return 0;
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    // APPROACH 2 (OPTIMAL): Prefix remainders with a HashMap of the latest index per remainder.
    // Time O(n)   Space O(min(n, p))
    static int prefixHashMap(int[] a, int p) {
        long total = 0;
        for (int x : a) total += x;
        int need = (int) (total % p);
        if (need == 0) return 0;
        Map<Integer, Integer> last = new HashMap<>();
        last.put(0, -1);                                                       // the empty prefix ends at index -1
        int n = a.length, best = n, pre = 0;
        for (int i = 0; i < n; i++) {
            pre = (int) ((pre + (long) a[i]) % p);
            Integer j = last.get(((pre - need) % p + p) % p);                   // remainder that makes the removed part sum to `need`
            if (j != null) best = Math.min(best, i - j);
            last.put(pre, i);                                                   // latest index wins (shortest subarray)
        }
        return best == n ? -1 : best;
    }

    /*
     * TIPS & TRICKS
     *  - "Remove a subarray to fix the total's remainder" => find the shortest subarray whose sum has remainder = total % p: prefix
     *    remainders + a map of the LATEST index per remainder (query BEFORE storing the current prefix).
     *  - Shortest => latest earlier index; longest (Q021 525, Q043 523 variants) => earliest index.
     *  - Exclude the full-array removal (length n) explicitly.
     *  - Related: Q144 974, Q042 560, Q043 523, Q021 525, Q029 3026, Q092 1658, 862, 1124.
     */

    public static void main(String[] args) {
        int[][] t = {{3, 1, 4, 2}, {6, 3, 5, 2}, {1, 2, 3}, {1, 2, 3}, {1000000000, 1000000000, 1000000000}, {5}, {4, 4, 2}, {8, 32, 31, 18, 34, 20, 21, 13, 1, 27, 23, 22, 11, 15, 30, 4, 2}};
        int[] p = {6, 9, 3, 7, 3, 3, 7, 148};
        int[] e = {1, 2, 0, -1, 0, -1, -1, 7};
        e[7] = bruteForce(t[7], p[7]);
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i], p[i]));
            ck("prefixHashMap", e[i], prefixHashMap(t[i], p[i]));
        }
        Random rnd = new Random(3);
        for (int it = 0; it < 5000; it++) {
            int[] a = new int[1 + rnd.nextInt(10)];
            for (int i = 0; i < a.length; i++) a[i] = 1 + rnd.nextInt(20);
            int pp = 1 + rnd.nextInt(15);
            ck("random", bruteForce(a, pp), prefixHashMap(a, pp));
        }
        System.out.println("LC 1590: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
