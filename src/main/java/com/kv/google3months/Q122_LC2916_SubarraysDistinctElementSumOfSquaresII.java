package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * =====================================================================================
 * Q122 | LeetCode 2916 - Subarrays Distinct Element Sum of Squares II   [Hard]
 * Topics: Array, Hash Table, Binary Indexed Tree, Segment Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2916 - Subarrays Distinct Element Sum of Squares II)
 *   https://leetcode.com/problems/subarrays-distinct-element-sum-of-squares-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 0-indexed integer array nums.
 *
 *   The distinct count of a subarray of nums is defined as:
 *
 *   - Let nums[i..j] be a subarray of nums consisting of all the indices from i to j such that 0 <= i <= j < nums.length.
 *     Then the number of distinct values in nums[i..j] is called the distinct count of nums[i..j].
 *
 *   Return the sum of the squares of distinct counts of all subarrays of nums.
 *
 *   Since the answer may be very large, return it modulo 10^9 + 7.
 *
 *   A subarray is a contiguous non-empty sequence of elements within an array.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,1]
 *   Output: 15
 *   Explanation: Six possible subarrays are:
 *   [1]: 1 distinct value
 *   [2]: 1 distinct value
 *   [1]: 1 distinct value
 *   [1,2]: 2 distinct values
 *   [2,1]: 2 distinct values
 *   [1,2,1]: 2 distinct values
 *   The sum of the squares of the distinct counts in all subarrays is equal to 12 + 12 + 12 + 22 + 22 + 22 = 15.
 *
 *   Example 2:
 *
 *   Input: nums = [2,2]
 *   Output: 3
 *   Explanation: Three possible subarrays are:
 *   [2]: 1 distinct value
 *   [2]: 1 distinct value
 *   [2,2]: 1 distinct value
 *   The sum of the squares of the distinct counts in all subarrays is equal to 12 + 12 + 12 = 3.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - 1 <= nums[i] <= 10^5
 *
 * PROBLEM
 *   distinctCount(sub) = number of distinct values in the subarray. Return the SUM over all subarrays of
 *   distinctCount(sub)^2, modulo 10^9 + 7.   [1,2,1] -> 15      [2,2] -> 3
 *   n up to 10^5 -> O(n^2) is too slow (that is the "I" version with n <= 100).
 *
 * STEP 1: RECOGNISE THE PATTERN  -- sweep the right end, range-update the left ends
 *   Fix the RIGHT end r and let c[l] = distinctCount(nums[l..r]). When we move to r:
 *       element x = nums[r] adds +1 to c[l] exactly for the l's where x did not already occur in [l..r-1],
 *       i.e. for l in (prev[x], r] where prev[x] = previous index of x (or -1).
 *   So each step is a RANGE ADD of +1 on c. The quantity we want after each step is sum over l of c[l]^2.
 *   A SEGMENT TREE with LAZY range-add stores per node: sum(c) and sum(c^2):
 *        adding v to every element of a node of length len:
 *            sumSq += 2 * v * sum + v * v * len ;   sum += v * len
 *   answer += (sum of c^2 over l in [0, r]) after processing r.
 *   Complexity: O(n log n).
 *
 * STEP 2: EDGE CASES
 *   - all equal values (prev[x] = r - 1: the range is just [r, r])
 *   - all distinct (every step adds to the whole prefix)
 *   - modular arithmetic: keep every product reduced mod 1e9+7 and use long
 *   - positions > r have c = 0, so querying the whole tree is fine
 */
public class Q122_LC2916_SubarraysDistinctElementSumOfSquaresII {

    private static final long MOD = 1_000_000_007L;

    // APPROACH 1: Brute force - enumerate every subarray with a running distinct counter.
    // Time O(n^2)   Space O(n)   (the "I" version)
    static long bruteForce(int[] a) {
        long total = 0;
        for (int i = 0; i < a.length; i++) {
            Map<Integer, Integer> seen = new HashMap<>();
            for (int j = i; j < a.length; j++) {
                seen.merge(a[j], 1, Integer::sum);
                long d = seen.size();
                total = (total + d * d) % MOD;
            }
        }
        return total;
    }

    // APPROACH 2 (OPTIMAL): Lazy segment tree maintaining (sum, sumOfSquares) with range +1.
    // Time O(n log n)   Space O(n)
    static long segmentTree(int[] a) {
        int n = a.length;
        long[] sum = new long[4 * n], sq = new long[4 * n], lazy = new long[4 * n];
        Map<Integer, Integer> last = new HashMap<>();
        long total = 0;
        for (int r = 0; r < n; r++) {
            int prev = last.getOrDefault(a[r], -1);
            update(sum, sq, lazy, 1, 0, n - 1, prev + 1, r);                 // c[l] += 1 for l in (prev, r]
            last.put(a[r], r);
            total = (total + sq[1]) % MOD;                                   // root holds sum of c[l]^2 over all l
        }
        return total;
    }

    private static void update(long[] sum, long[] sq, long[] lazy, int node, int lo, int hi, int l, int r) {
        if (r < lo || hi < l) return;
        if (l <= lo && hi <= r) { apply(sum, sq, lazy, node, hi - lo + 1, 1); return; }
        int mid = lo + (hi - lo) / 2;
        push(sum, sq, lazy, node, lo, mid, hi);
        update(sum, sq, lazy, 2 * node, lo, mid, l, r);
        update(sum, sq, lazy, 2 * node + 1, mid + 1, hi, l, r);
        sum[node] = (sum[2 * node] + sum[2 * node + 1]) % MOD;
        sq[node] = (sq[2 * node] + sq[2 * node + 1]) % MOD;
    }

    // add v to every element of a node of length len: sq += 2*v*sum + v*v*len ; sum += v*len
    private static void apply(long[] sum, long[] sq, long[] lazy, int node, int len, long v) {
        sq[node] = (sq[node] + 2 * v % MOD * sum[node] + v * v % MOD * len) % MOD;
        sum[node] = (sum[node] + v * len) % MOD;
        lazy[node] = (lazy[node] + v) % MOD;
    }

    private static void push(long[] sum, long[] sq, long[] lazy, int node, int lo, int mid, int hi) {
        if (lazy[node] == 0) return;
        apply(sum, sq, lazy, 2 * node, mid - lo + 1, lazy[node]);
        apply(sum, sq, lazy, 2 * node + 1, hi - mid, lazy[node]);
        lazy[node] = 0;
    }

    /*
     * TIPS & TRICKS
     *  - "Sum over ALL subarrays of f(distinct count)" => sweep the RIGHT end and maintain, for every left
     *    end, its current value; the update from a new element is a RANGE ADD on (prev occurrence, r].
     *  - Squares need more than a sum: store (sum, sumSquares) in the node and update with
     *    sq += 2*v*sum + v^2*len. This lets a lazy tree answer "sum of squares" in O(1) at the root.
     *  - Linear version for f = identity (LC 2262/828): contribution technique - each element contributes
     *    (i - prev) * (next - i). Squares break that decomposition, hence the segment tree.
     *  - Related: 2262 Total Appeal of A String, 992, 3, 2913 (the "I" version, brute force), 1/2/3 BIT range
     *    updates, 307 Range Sum Query - Mutable, 315, 327.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 1}, {2, 2}, {1}, {1, 2, 3, 4, 5}, {5, 5, 5, 5}, {1, 2, 1, 2, 1}};
        long[] e = {15, 3, 1, bruteForce(new int[] {1, 2, 3, 4, 5}), 10, bruteForce(new int[] {1, 2, 1, 2, 1})};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("segmentTree", e[i], segmentTree(t[i]));
        }
        Random rnd = new Random(99);
        for (int it = 0; it < 500; it++) {
            int[] a = new int[1 + rnd.nextInt(40)];
            int values = 1 + rnd.nextInt(8);
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(values);
            ck("random", bruteForce(a), segmentTree(a));
        }
        int[] big = new int[100000];                                          // constraint size: brute force would take ~10^10
        for (int i = 0; i < big.length; i++) big[i] = rnd.nextInt(100000);
        long r1 = segmentTree(big), r2 = segmentTree(big);
        ck("deterministic big", r1, r2);
        System.out.println("LC 2916: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
