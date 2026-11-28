package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q134 | LeetCode 3886 - Sum of Sortable Integers   [Hard]
 * Topics: Array, Math (divisors), Simulation, Cyclic rotation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3886 - Sum of Sortable Integers)
 *   https://leetcode.com/problems/sum-of-sortable-integers/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums of length n.
 *
 *   An integer k is called sortable if k divides n and you can sort nums in non-decreasing order by sequentially
 *   performing the following operations:
 *
 *   - Partition nums into consecutive subarrays of length k.
 *   - Cyclically rotate each subarray independently any number of times to the left or to the right.
 *
 *   Return an integer denoting the sum of all possible sortable integers k.
 *
 *   Example 1:
 *
 *   Input: nums = [3,1,2]
 *
 *   Output: 3
 *
 *   Explanation:​​​​​​​
 *
 *   - For n = 3, possible divisors are 1 and 3.
 *   - For k = 1: each subarray has one element. No rotation can sort the array.
 *   - For k = 3: the single subarray [3, 1, 2] can be rotated once to produce [1, 2, 3], which is sorted.
 *   - Only k = 3 is sortable. Hence, the answer is 3.
 *
 *   Example 2:
 *
 *   Input: nums = [7,6,5]
 *
 *   Output: 0
 *
 *   Explanation:
 *
 *   - For n = 3, possible divisors are 1 and 3.
 *   - For k = 1: each subarray has one element. No rotation can sort the array.
 *   - For k = 3: the single subarray [7, 6, 5] cannot be rotated into non-decreasing order.
 *   - No k is sortable. Hence, the answer is 0.
 *
 *   Example 3:
 *
 *   Input: nums = [5,8]
 *
 *   Output: 3
 *
 *   Explanation:​​​​​​​
 *
 *   - For n = 2, possible divisors are 1 and 2.
 *   - Since [5, 8] is already sorted, every divisor is sortable. Hence, the answer is 1 + 2 = 3.
 *
 *   Constraints:
 *
 *   - 1 <= n == nums.length <= 10^5
 *   - 1 <= nums[i] <= 10^5
 *
 * PROBLEM
 *   k is SORTABLE if k divides n and, after cutting nums into consecutive blocks of length k and cyclically rotating each block
 *   independently (any number of times, left or right), the whole array can be non-decreasing. Return the SUM of all sortable k.
 *   [3,1,2] -> 3 (only k = 3)     [7,6,5] -> 0     [5,8] -> 3 (k = 1 and 2)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "a rotation can only produce a sorted block if the block is a rotation of a sorted block"
 *   Rotations never change a block's multiset, so the only possible sorted result of a block is its sorted version. Hence for a given k:
 *     (a) every block must be sortable BY ROTATION: walking the block CYCLICALLY (last wraps to first) there is at most ONE
 *         descent b[i] > b[(i+1) % k].  (zero descents = already sorted/constant; one descent = a rotation of a sorted array)
 *     (b) the sorted blocks glued together must be non-decreasing: max(block j) <= min(block j+1).
 *   Test (a) and (b) in one O(n) pass per divisor; n <= 10^5 has at most 128 divisors -> about 1.3 * 10^7 steps.
 *
 * STEP 2: EDGE CASES
 *   - k = 1: blocks are single elements, nothing can rotate -> sortable iff nums is already non-decreasing
 *   - k = n: a single block; (b) is vacuous
 *   - duplicates: [2,1,2,...] cyclic descents count only STRICT '>' ; equal neighbours are not descents
 *   - the sum can reach ~ sigma(n) <= about 4*10^5, fits int; use long anyway
 */
public class Q134_LC3886_SumOfSortableIntegers {

    // APPROACH 1: Brute force - for every divisor really try every rotation of every block, then test the whole array.
    // Time O(d(n) * (n/k) * k * k) = O(d(n) * n * k)   Space O(n)
    static long bruteForce(int[] nums) {
        int n = nums.length;
        long total = 0;
        for (int k = 1; k <= n; k++) {
            if (n % k != 0) continue;
            int[] out = new int[n];
            boolean ok = true;
            for (int s = 0; s < n && ok; s += k) {
                boolean found = false;
                for (int rot = 0; rot < k && !found; rot++) {                    // try each rotation until the block is sorted
                    boolean sortedBlock = true;
                    for (int i = 0; i + 1 < k; i++)
                        if (nums[s + (rot + i) % k] > nums[s + (rot + i + 1) % k]) { sortedBlock = false; break; }
                    if (sortedBlock) {
                        for (int i = 0; i < k; i++) out[s + i] = nums[s + (rot + i) % k];
                        found = true;
                    }
                }
                ok = found;
            }
            for (int i = 0; ok && i + 1 < n; i++) if (out[i] > out[i + 1]) ok = false;
            if (ok) total += k;
        }
        return total;
    }

    // APPROACH 2 (OPTIMAL): one pass per divisor - cyclic descents <= 1 per block, then block max <= next block min.
    // Time O(n * d(n))   Space O(1)
    static long cyclicDescents(int[] nums) {
        int n = nums.length;
        long total = 0;
        for (int k = 1; k <= n; k++) {
            if (n % k != 0) continue;
            boolean ok = true;
            int prevMax = Integer.MIN_VALUE;
            for (int s = 0; s < n && ok; s += k) {
                int descents = 0, mn = Integer.MAX_VALUE, mx = Integer.MIN_VALUE;
                for (int i = 0; i < k; i++) {
                    int cur = nums[s + i], nxt = nums[s + (i + 1) % k];
                    if (cur > nxt) descents++;
                    mn = Math.min(mn, cur);
                    mx = Math.max(mx, cur);
                }
                if (descents > 1 || mn < prevMax) ok = false;                      // not a rotation of a sorted block / blocks overlap
                prevMax = mx;
            }
            if (ok) total += k;
        }
        return total;
    }

    /*
     * TIPS & TRICKS
     *  - "Rotate a block any number of times then sort" => a block is rotation-sortable iff its CYCLIC sequence has <= 1 descent
     *    (same fact as LC 1752 Check if Array Is Sorted and Rotated).
     *  - "For every divisor k of n" => loop k = 1..n with n % k == 0; there are at most 128 divisors for n <= 10^5, so O(n) work each is fine.
     *  - After sorting each block independently, only the block BOUNDARIES matter: max(left block) <= min(right block).
     *  - Related: 1752, 189 Rotate Array, 796 Rotate String, 2155.
     */

    public static void main(String[] args) {
        ck("ex1", 3, cyclicDescents(new int[]{3, 1, 2}));
        ck("ex2", 0, cyclicDescents(new int[]{7, 6, 5}));
        ck("ex3", 3, cyclicDescents(new int[]{5, 8}));
        ck("bf ex1", 3, bruteForce(new int[]{3, 1, 2}));
        ck("bf ex2", 0, bruteForce(new int[]{7, 6, 5}));
        ck("bf ex3", 3, bruteForce(new int[]{5, 8}));
        ck("single", 1, cyclicDescents(new int[]{4}));
        ck("sorted 6", 1 + 2 + 3 + 6, cyclicDescents(new int[]{1, 2, 3, 4, 5, 6}));
        Random rnd = new Random(134);
        for (int it = 0; it < 6000; it++) {
            int n = 1 + rnd.nextInt(12);
            int[] a = new int[n];
            int mode = rnd.nextInt(3);
            for (int i = 0; i < n; i++) a[i] = 1 + rnd.nextInt(mode == 0 ? 3 : 8);
            if (mode == 2) {                                                          // build a likely-sortable array: sorted then rotate blocks
                java.util.Arrays.sort(a);
                int k = 1 + rnd.nextInt(n);
                while (n % k != 0) k++;
                for (int s = 0; s < n; s += k) {
                    int r = rnd.nextInt(k);
                    int[] b = new int[k];
                    for (int i = 0; i < k; i++) b[i] = a[s + (i + r) % k];
                    System.arraycopy(b, 0, a, s, k);
                }
            }
            ck("random", bruteForce(a), cyclicDescents(a));
        }
        System.out.println("LC 3886: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
