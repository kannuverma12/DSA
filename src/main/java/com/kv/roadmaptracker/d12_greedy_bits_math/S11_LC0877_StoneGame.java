package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 11 of 12

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * Q235 | LeetCode 877 - Stone Game   [Medium]
 * Topics: Array, Math, Dynamic Programming, Game Theory (Minimax)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 877 - Stone Game)
 *   https://leetcode.com/problems/stone-game/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Alice and Bob play a game with piles of stones. There are an even number of piles arranged in a row, and each pile has
 *   a positive integer number of stones piles[i].
 *
 *   The objective of the game is to end with the most stones. The total number of stones across all the piles is odd, so
 *   there are no ties.
 *
 *   Alice and Bob take turns, with Alice starting first. Each turn, a player takes the entire pile of stones either from
 *   the beginning or from the end of the row. This continues until there are no more piles left, at which point the person
 *   with the most stones wins.
 *
 *   Assuming Alice and Bob play optimally, return true if Alice wins the game, or false if Bob wins.
 *
 *   Example 1:
 *
 *   Input: piles = [5,3,4,5]
 *   Output: true
 *   Explanation:
 *   Alice starts first, and can only take the first 5 or the last 5.
 *   Say she takes the first 5, so that the row becomes [3, 4, 5].
 *   If Bob takes 3, then the board is [4, 5], and Alice takes 5 to win with 10 points.
 *   If Bob takes the last 5, then the board is [3, 4], and Alice takes 4 to win with 9 points.
 *   This demonstrated that taking the first 5 was a winning move for Alice, so we return true.
 *
 *   Example 2:
 *
 *   Input: piles = [3,7,2,3]
 *   Output: true
 *
 *   Constraints:
 *
 *   - 2 <= piles.length <= 500
 *   - piles.length is even.
 *   - 1 <= piles[i] <= 500
 *   - sum(piles[i]) is odd.
 *
 * PROBLEM
 *   piles[i] stones in a row (an EVEN number of piles, the total is ODD so there are no ties). Alice and Bob alternate, Alice
 *   first; each turn a player takes the ENTIRE pile at the left or right end. Both play optimally; the player with more stones
 *   wins. Does Alice win?   [5,3,4,5] -> true      [3,7,2,3] -> true
 *
 * STEP 1: RECOGNISE THE PATTERN  -- interval minimax DP, plus a neat parity argument
 *   DP over intervals: dp[l][r] = the MAXIMUM score DIFFERENCE (current player - opponent) the player to move can force on
 *   piles[l..r]:   dp[l][r] = max( piles[l] - dp[l+1][r],  piles[r] - dp[l][r-1] ).   Alice wins iff dp[0][n-1] > 0.
 *   THE TRICK: with an even number of piles Alice can ALWAYS win. Colour the piles alternately by index parity; Alice can
 *   choose to take either ALL the even-indexed piles or ALL the odd-indexed piles (the first move decides it, and Bob is then
 *   forced onto the other colour each time). The two colour totals differ (the grand total is odd), so she picks the larger =>
 *   the answer is always `true`.
 *
 * STEP 2: EDGE CASES
 *   - n = 2 -> Alice takes the larger ; all piles equal is impossible (total must be odd) in valid input
 *   - the difference DP must use SUBTRACTION (opponent's best), not addition
 *   - an ODD number of piles (Stone Game II / III / IV are different problems) is NOT covered by the parity trick
 */
public class S11_LC0877_StoneGame {

    // APPROACH 1: Plain minimax recursion on the score difference.
    // Time O(2^n)   Space O(n)
    static boolean minimax(int[] p) { return diff(p, 0, p.length - 1) > 0; }

    private static int diff(int[] p, int l, int r) {
        if (l == r) return p[l];
        return Math.max(p[l] - diff(p, l + 1, r), p[r] - diff(p, l, r - 1));
    }

    // APPROACH 2: Memoised interval DP (top-down).
    // Time O(n^2)   Space O(n^2)
    static boolean memo(int[] p) {
        int n = p.length;
        Integer[][] m = new Integer[n][n];
        return top(p, 0, n - 1, m) > 0;
    }

    private static int top(int[] p, int l, int r, Integer[][] m) {
        if (l == r) return p[l];
        if (m[l][r] != null) return m[l][r];
        return m[l][r] = Math.max(p[l] - top(p, l + 1, r, m), p[r] - top(p, l, r - 1, m));
    }

    // APPROACH 3: Bottom-up interval DP, O(n) space (diagonal sweep over interval lengths).
    // Time O(n^2)   Space O(n)
    static boolean bottomUp(int[] p) {
        int n = p.length;
        int[] dp = p.clone();                                                   // dp[l] = best difference on the interval starting at l (length 1)
        for (int len = 2; len <= n; len++)
            for (int l = 0; l + len - 1 < n; l++)
                dp[l] = Math.max(p[l] - dp[l + 1], p[l + len - 1] - dp[l]);     // right side uses the previous value of dp[l]
        return dp[0] > 0;
    }

    // APPROACH 4 (OPTIMAL): Mathematics - with an even number of piles Alice always wins.
    // Time O(1)   Space O(1)
    static boolean math(int[] p) { return true; }

    /*
     * TIPS & TRICKS
     *  - Two-player optimal-play games on a sequence => interval DP over the score DIFFERENCE: dp[l][r] = max(p[l] - dp[l+1][r],
     *    p[r] - dp[l][r-1]). The minus sign encodes "the opponent then plays optimally".
     *  - Look for a PARITY / symmetry strategy before coding (even number of piles, alternate colouring => first player wins).
     *  - The same difference-DP solves 486 Predict the Winner (any n, return dp >= 0) and, with more complex state,
     *    1140 Stone Game II, 1406 III, 1510 IV, 1686, 292 Nim Game.
     *  - Bottom-up in O(n) space: iterate by interval length and update dp in place (left-to-right keeps the needed values).
     */

    public static void main(String[] args) {
        int[][] t = {{5, 3, 4, 5}, {3, 7, 2, 3}, {1, 2}, {2, 1}, {1, 100}, {7, 8, 8, 10, 3, 1}, {3, 2, 10, 4}};
        for (int[] p : t) {
            if (!minimax(p) || !memo(p) || !bottomUp(p) || !math(p)) throw new AssertionError("Alice should win " + Arrays.toString(p));
        }
        Random rnd = new Random(8);
        for (int it = 0; it < 3000; it++) {
            int[] p = new int[2 * (1 + rnd.nextInt(5))];                          // even length
            int sum;
            do { for (int i = 0; i < p.length; i++) p[i] = 1 + rnd.nextInt(30); sum = Arrays.stream(p).sum(); } while (sum % 2 == 0);   // odd total
            boolean a = minimax(p);
            if (!a || memo(p) != a || bottomUp(p) != a || math(p) != a) throw new AssertionError("random " + Arrays.toString(p));
        }
        System.out.println("LC 877: all approaches passed");
    }
}
