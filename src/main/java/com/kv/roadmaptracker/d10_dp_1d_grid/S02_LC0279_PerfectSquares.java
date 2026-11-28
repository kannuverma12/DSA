package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Stretch 2 of 3

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q228 | LeetCode 279 - Perfect Squares   [Medium]
 * Topics: Math, Dynamic Programming, BFS, Number Theory
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 279 - Perfect Squares)
 *   https://leetcode.com/problems/perfect-squares/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer n, return the least number of perfect square numbers that sum to n.
 *
 *   A perfect square is an integer that is the square of an integer; in other words, it is the product of some integer
 *   with itself. For example, 1, 4, 9, and 16 are perfect squares while 3 and 11 are not.
 *
 *   Example 1:
 *
 *   Input: n = 12
 *   Output: 3
 *   Explanation: 12 = 4 + 4 + 4.
 *
 *   Example 2:
 *
 *   Input: n = 13
 *   Output: 2
 *   Explanation: 13 = 4 + 9.
 *
 *   Constraints:
 *
 *   - 1 <= n <= 10^4
 *
 * PROBLEM
 *   Return the LEAST number of perfect squares (1, 4, 9, 16, ...) that sum to n.   n=12 -> 3 (4+4+4)   n=13 -> 2 (4+9)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- unbounded knapsack / coin change with coins = the squares (Q207 322 in disguise)
 *   dp[i] = 1 + min over squares s <= i of dp[i - s],  dp[0] = 0.  O(n * sqrt(n)).
 *   BFS view: nodes are remainders, edges subtract a square; the first level that reaches 0 is the answer.
 *   MATH SHORTCUT (number theory): Lagrange's four-square theorem says the answer is always <= 4. More precisely:
 *       answer 1  <=> n is a perfect square
 *       answer 4  <=> n = 4^a * (8b + 7)       (Legendre's three-square theorem)
 *       answer 2  <=> n is a sum of two squares (check each i with n - i*i a perfect square)
 *       otherwise 3
 *   -> O(sqrt(n)) time, O(1) space.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> 1 ; perfect squares -> 1 ; n like 7, 15, 23, 28 -> 4
 *   - greedy "take the largest square" is WRONG (12 -> 9+1+1+1 = 4 pieces, optimum is 3)
 *   - n up to 10^4 for the DP ; recursion without memoisation explodes
 */
public class S02_LC0279_PerfectSquares {

    // APPROACH 1: Plain recursion over the remainder.
    // Time exponential   Space O(n)
    static int recursion(int n) {
        if (n == 0) return 0;
        int best = Integer.MAX_VALUE;
        for (int s = 1; s * s <= n; s++) best = Math.min(best, 1 + recursion(n - s * s));
        return best;
    }

    // APPROACH 2: Bottom-up DP.
    // Time O(n * sqrt(n))   Space O(n)
    static int dp(int n) {
        int[] dp = new int[n + 1];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int i = 1; i <= n; i++)
            for (int s = 1; s * s <= i; s++) dp[i] = Math.min(dp[i], dp[i - s * s] + 1);
        return dp[n];
    }

    // APPROACH 3: BFS by levels over remainders (level = number of squares used).
    // Time O(n * sqrt(n))   Space O(n)
    static int bfs(int n) {
        boolean[] seen = new boolean[n + 1];
        Deque<Integer> q = new ArrayDeque<>();
        q.add(n);
        seen[n] = true;
        for (int level = 1; !q.isEmpty(); level++) {
            for (int size = q.size(); size > 0; size--) {
                int rem = q.poll();
                for (int s = 1; s * s <= rem; s++) {
                    int next = rem - s * s;
                    if (next == 0) return level;
                    if (!seen[next]) { seen[next] = true; q.add(next); }
                }
            }
        }
        return -1;
    }

    // APPROACH 4 (OPTIMAL): Number theory - answers are 1, 2, 3 or 4 (Lagrange / Legendre).
    // Time O(sqrt(n))   Space O(1)
    static int mathTheorem(int n) {
        if (isSquare(n)) return 1;
        int m = n;
        while (m % 4 == 0) m /= 4;                                          // remove factors of 4
        if (m % 8 == 7) return 4;                                           // n = 4^a (8b + 7) needs four squares
        for (int i = 1; i * i <= n; i++) if (isSquare(n - i * i)) return 2;
        return 3;
    }

    private static boolean isSquare(int x) { int r = (int) Math.sqrt(x); return r * r == x || (r + 1) * (r + 1) == x; }

    /*
     * TIPS & TRICKS
     *  - "Fewest numbers from a set summing to n" => coin-change DP (Q207). The coins here are the squares <= n.
     *  - Know the theorems: Lagrange (<= 4 squares always), Legendre (4 needed iff n = 4^a (8b + 7)), and the sum-of-two-squares
     *    loop for the answer 2.
     *  - Do NOT use greedy (largest square first): 12 = 9 + 1 + 1 + 1 is not optimal.
     *  - Related: Q207 322, Q148 518, 1025, 343 Integer Break, 650 2 Keys Keyboard, 2578, 204 (Q243 Count Primes).
     */

    public static void main(String[] args) {
        int[] n = {1, 2, 3, 4, 7, 12, 13, 15, 23, 28, 43, 100, 6175, 9999};
        int[] e = {1, 2, 3, 1, 4, 3, 2, 4, 4, 4, 3, 1, 0, 0};
        e[12] = dp(6175);
        e[13] = dp(9999);
        for (int i = 0; i < n.length; i++) {
            if (n[i] <= 20) ck("recursion", e[i], recursion(n[i]));
            ck("dp", e[i], dp(n[i]));
            ck("bfs", e[i], bfs(n[i]));
            ck("mathTheorem", e[i], mathTheorem(n[i]));
        }
        for (int i = 1; i <= 3000; i++) ck("exhaustive math vs dp for " + i, dp(i), mathTheorem(i));
        System.out.println("LC 279: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
