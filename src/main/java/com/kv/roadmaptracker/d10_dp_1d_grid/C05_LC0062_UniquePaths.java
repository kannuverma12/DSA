package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Core 5 of 9

import java.util.Arrays;

/**
 * =====================================================================================
 * Q223 | LeetCode 62 - Unique Paths   [Medium]
 * Topics: Math, Dynamic Programming, Combinatorics
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 62 - Unique Paths)
 *   https://leetcode.com/problems/unique-paths/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There is a robot on an m x n grid. The robot is initially located at the top-left corner (i.e., grid[0][0]). The robot
 *   tries to move to the bottom-right corner (i.e., grid[m - 1][n - 1]). The robot can only move either down or right at
 *   any point in time.
 *
 *   Given the two integers m and n, return the number of possible unique paths that the robot can take to reach the
 *   bottom-right corner.
 *
 *   The test cases are generated so that the answer will be less than or equal to 2 * 10^9.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: m = 3, n = 7
 *   Output: 28
 *
 *   Example 2:
 *
 *   Input: m = 3, n = 2
 *   Output: 3
 *   Explanation: From the top-left corner, there are a total of 3 ways to reach the bottom-right corner:
 *   1. Right -> Down -> Down
 *   2. Down -> Down -> Right
 *   3. Down -> Right -> Down
 *
 *   Constraints:
 *
 *   - 1 <= m, n <= 100
 *
 * PROBLEM
 *   A robot starts at the top-left of an m x n grid and can only move RIGHT or DOWN. How many distinct paths lead to the
 *   bottom-right corner?   m=3, n=7 -> 28      m=3, n=2 -> 3      m=1, n=1 -> 1      m=23, n=12 -> 193536720
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the base case of every grid-path DP (sibling of Q151 64 Min Path Sum)
 *   You reach (r, c) from above or from the left:   ways(r, c) = ways(r-1, c) + ways(r, c-1),  first row/column = 1.
 *   Or count with COMBINATORICS: every path is a sequence of (m - 1) DOWN moves and (n - 1) RIGHT moves in some order, so
 *        paths = C(m + n - 2, m - 1)       (choose which of the m + n - 2 moves are the downs)
 *   Compute the binomial multiplicatively (no factorial overflow): result = result * (n - 1 + i) / i for i = 1..m-1 -
 *   each intermediate value is an integer, so the integer division is exact.
 *
 * STEP 2: EDGE CASES
 *   - m = 1 or n = 1 -> exactly 1 path ; 1 x 1 -> 1
 *   - answers up to 2 * 10^9 -> may overflow int: use long in the combinatorial product
 *   - choose the SMALLER of (m-1, n-1) as the binomial's k to minimise the loop
 *   - with obstacles (Unique Paths II, LC 63) combinatorics no longer works; only the DP does
 */
public class C05_LC0062_UniquePaths {

    // APPROACH 1: Plain recursion.
    // Time O(2^(m+n))   Space O(m + n)
    static int recursion(int m, int n) {
        if (m == 1 || n == 1) return 1;
        return recursion(m - 1, n) + recursion(m, n - 1);
    }

    // APPROACH 2: Memoised recursion.
    // Time O(m * n)   Space O(m * n)
    static int memo(int m, int n) { return top(m, n, new int[m + 1][n + 1]); }

    private static int top(int m, int n, int[][] mem) {
        if (m == 1 || n == 1) return 1;
        if (mem[m][n] != 0) return mem[m][n];
        return mem[m][n] = top(m - 1, n, mem) + top(m, n - 1, mem);
    }

    // APPROACH 3: Bottom-up 2D table.
    // Time O(m * n)   Space O(m * n)
    static int dp2D(int m, int n) {
        int[][] dp = new int[m][n];
        for (int[] row : dp) Arrays.fill(row, 1);
        for (int r = 1; r < m; r++) for (int c = 1; c < n; c++) dp[r][c] = dp[r - 1][c] + dp[r][c - 1];
        return dp[m - 1][n - 1];
    }

    // APPROACH 4: One rolling row - dp[c] += dp[c - 1].
    // Time O(m * n)   Space O(n)
    static int dp1D(int m, int n) {
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        for (int r = 1; r < m; r++) for (int c = 1; c < n; c++) dp[c] += dp[c - 1];
        return dp[n - 1];
    }

    // APPROACH 5 (OPTIMAL): Combinatorics C(m + n - 2, min(m, n) - 1) computed multiplicatively.
    // Time O(min(m, n))   Space O(1)
    static int combinatorics(int m, int n) {
        int k = Math.min(m, n) - 1, total = m + n - 2;
        long result = 1;
        for (int i = 1; i <= k; i++) result = result * (total - k + i) / i;       // C(total, i) built step by step: always an integer
        return (int) result;
    }

    /*
     * TIPS & TRICKS
     *  - Grid paths with only two move types => C(total moves, moves of one type). With obstacles or different costs => DP.
     *  - Multiply THEN divide (result * (a + i) / i) to keep every intermediate value an exact binomial coefficient.
     *  - Rolling array: dp[c] (old, from above) += dp[c - 1] (new, from the left).
     *  - Related: Q151 64, 63 Unique Paths II (obstacles), 980, Q128 174, 120 Triangle, 931, Q179 1621 (binomial by stars
     *    and bars), 1643.
     */

    public static void main(String[] args) {
        int[][] t = {{3, 7}, {3, 2}, {1, 1}, {1, 5}, {5, 1}, {2, 2}, {10, 10}, {23, 12}, {7, 3}};
        int[] e = {28, 3, 1, 1, 1, 2, 48620, 193536720, 28};
        for (int i = 0; i < t.length; i++) {
            if (t[i][0] + t[i][1] <= 16) ck("recursion", e[i], recursion(t[i][0], t[i][1]));
            ck("memo", e[i], memo(t[i][0], t[i][1]));
            ck("dp2D", e[i], dp2D(t[i][0], t[i][1]));
            ck("dp1D", e[i], dp1D(t[i][0], t[i][1]));
            ck("combinatorics", e[i], combinatorics(t[i][0], t[i][1]));
        }
        System.out.println("LC 62: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
