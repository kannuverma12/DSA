package com.kv.google3months;

/**
 * =====================================================================================
 * Q111 | LeetCode 1911 - Maximum Alternating Subsequence Sum   [Medium]
 * Topics: Array, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1911 - Maximum Alternating Subsequence Sum)
 *   https://leetcode.com/problems/maximum-alternating-subsequence-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   The alternating sum of a 0-indexed array is defined as the sum of the elements at even indices minus the sum of the
 *   elements at odd indices.
 *
 *
 *
 *
 *
 *   - For example, the alternating sum of [4,2,5,3] is (4 + 5) - (2 + 3) = 4.
 *
 *
 *
 *   Given an array nums, return the maximum alternating sum of any subsequence of nums (after reindexing the elements of
 *   the subsequence).
 *
 *
 *
 *
 *
 *
 *
 *   A subsequence of an array is a new array generated from the original array by deleting some elements (possibly none)
 *   without changing the remaining elements' relative order. For example, [2,7,4] is a subsequence of [4,2,3,7,2,1,4] (the
 *   underlined elements), while [2,4,2] is not.
 *
 *
 *
 *
 *
 *   Example 1:
 *
 *
 *
 *
 *
 *   Input: nums = [4,2,5,3]
 *   Output: 7
 *   Explanation: It is optimal to choose the subsequence [4,2,5] with alternating sum (4 + 5) - 2 = 7.
 *
 *
 *
 *   Example 2:
 *
 *
 *
 *
 *
 *   Input: nums = [5,6,7,8]
 *   Output: 8
 *   Explanation: It is optimal to choose the subsequence [8] with alternating sum 8.
 *
 *
 *
 *   Example 3:
 *
 *
 *
 *
 *
 *   Input: nums = [6,2,1,2,4,5]
 *   Output: 10
 *   Explanation: It is optimal to choose the subsequence [6,1,5] with alternating sum (6 + 5) - 1 = 10.
 *
 *
 *
 *
 *
 *   Constraints:
 *
 *
 *
 *
 *
 *   - 1 <= nums.length <= 10^5
 *   - 1 <= nums[i] <= 10^5
 *
 * PROBLEM
 *   Alternating sum of a (0-indexed) sequence = even-indexed elements MINUS odd-indexed elements.
 *   Choose a SUBSEQUENCE of nums with the maximum alternating sum.   [4,2,5,3] -> 7 (4 - 2 + 5)
 *   [5,6,7,8] -> 8      [6,2,1,2,4,5] -> 10 (6 - 1 + 5)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- take / skip DP with a PARITY state
 *   Each element is either skipped or taken as the next element at an even position (+) or an odd position
 *   (-). State = parity of the NEXT taken position:
 *       even = best sum so far if the sequence taken has an ODD length (next is a '-')... (see code)
 *   Use two variables: `plus` = best total ending with a '+' term, `minus` = best total ending with a
 *   '-' term:
 *       plus  = max(plus, minus + x)       (x becomes a '+' term)
 *       minus = max(minus, plus - x)       (x becomes a '-' term)
 *   GREEDY VIEW: the optimum picks the PEAKS (as +) and VALLEYS (as -) of the sequence: sum of all
 *   positive adjacent differences + handle the first element: answer = nums[0] + sum(max(0, a[i]-a[i+1]))...
 *   precisely: sum over i of max(0, a[i] - a[i+1]) with a[n] = 0 appended.
 *
 * STEP 2: EDGE CASES
 *   - single element -> that element ; strictly increasing -> the last element
 *   - strictly decreasing -> first element ; all equal -> one element
 *   - use long (values up to 10^5, n up to 10^5 -> 10^10)
 */
public class Q111_LC1911_MaximumAlternatingSubsequenceSum {

    // APPROACH 1: Recursion over (index, whether the next taken element is a '+' or '-').
    // Time O(2^n)   Space O(n)
    static long recursion(int[] a) { return rec(a, 0, true); }

    private static long rec(int[] a, int i, boolean plus) {
        if (i == a.length) return 0;
        long skip = rec(a, i + 1, plus);
        long take = (plus ? a[i] : -a[i]) + rec(a, i + 1, !plus);
        return Math.max(skip, take);
    }

    // APPROACH 2: Memoised recursion.
    // Time O(n)   Space O(n)
    static long memo(int[] a) {
        long[][] m = new long[a.length + 1][2];
        boolean[][] done = new boolean[a.length + 1][2];
        return top(a, 0, 0, m, done);
    }

    private static long top(int[] a, int i, int parity, long[][] m, boolean[][] done) {
        if (i == a.length) return 0;
        if (done[i][parity]) return m[i][parity];
        long skip = top(a, i + 1, parity, m, done);
        long take = (parity == 0 ? a[i] : -a[i]) + top(a, i + 1, 1 - parity, m, done);
        done[i][parity] = true;
        return m[i][parity] = Math.max(skip, take);
    }

    // APPROACH 3 (OPTIMAL): Two rolling states, O(1) space.
    // Time O(n)   Space O(1)
    static long twoStates(int[] a) {
        long plus = 0, minus = 0;                       // best sum whose last term is +, or -
        for (int x : a) {
            long newPlus = Math.max(plus, minus + x);    // x taken as '+' after a '-' term (or as the first term)
            long newMinus = Math.max(minus, plus - x);   // x taken as '-' after a '+' term
            plus = newPlus;
            minus = newMinus;
        }
        return plus;                                     // an optimal sequence always ends with a '+'
    }

    // APPROACH 4 (OPTIMAL, greedy): sum of the "downhill" drops (peaks minus following valleys), ending at 0.
    // Time O(n)   Space O(1)
    static long peaksAndValleys(int[] a) {
        long sum = 0;
        for (int i = 0; i < a.length; i++) {
            int next = i + 1 < a.length ? a[i + 1] : 0;
            if (a[i] > next) sum += a[i] - next;
        }
        return sum;
    }

    /*
     * TIPS & TRICKS
     *  - "Alternating" / "pick with alternating signs" => 2-state DP (last sign) - same as stock problems.
     *  - Greedy equivalence: take every local maximum as '+' and the next local minimum as '-'. For stock
     *    buying with unlimited transactions (122) the answer is the sum of positive rises; here it is the sum
     *    of positive DROPS (sequence ends at a peak).
     *  - Rolling variables with a temp: compute both new values from the OLD ones.
     *  - Related: 122 Best Time to Buy and Sell Stock II, 309, 714, 376 Wiggle Subsequence, 1749, 1186.
     */

    public static void main(String[] args) {
        int[][] t = {{4, 2, 5, 3}, {5, 6, 7, 8}, {6, 2, 1, 2, 4, 5}, {1}, {7, 7, 7}, {9, 8, 7, 6}, {1, 2, 3, 4, 5}, {3, 1, 4, 1, 5, 9, 2, 6}};
        long[] e = {7, 8, 10, 1, 7, 9, 5, 18};
        for (int i = 0; i < t.length; i++) {
            ck("recursion", e[i], recursion(t[i]));
            ck("memo", e[i], memo(t[i]));
            ck("twoStates", e[i], twoStates(t[i]));
            ck("peaksAndValleys", e[i], peaksAndValleys(t[i]));
        }
        System.out.println("LC 1911: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
