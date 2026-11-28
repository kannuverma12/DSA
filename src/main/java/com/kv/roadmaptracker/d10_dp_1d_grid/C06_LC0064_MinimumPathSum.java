package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Core 6 of 9

import java.util.Arrays;

/**
 * =====================================================================================
 * Q151 | LeetCode 64 - Minimum Path Sum   [Medium]
 * Topics: Array, Dynamic Programming, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 64 - Minimum Path Sum)
 *   https://leetcode.com/problems/minimum-path-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a m x n grid filled with non-negative numbers, find a path from top left to bottom right, which minimizes the
 *   sum of all numbers along its path.
 *
 *   Note: You can only move either down or right at any point in time.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[1,3,1],[1,5,1],[4,2,1]]
 *   Output: 7
 *   Explanation: Because the path 1 → 3 → 1 → 1 → 1 minimizes the sum.
 *
 *   Example 2:
 *
 *   Input: grid = [[1,2,3],[4,5,6]]
 *   Output: 12
 *
 *   Constraints:
 *
 *   - m == grid.length
 *   - n == grid[i].length
 *   - 1 <= m, n <= 200
 *   - 0 <= grid[i][j] <= 200
 *
 * PROBLEM
 *   Move only RIGHT or DOWN from the top-left to the bottom-right of a grid of non-negative numbers; minimise
 *   the sum of the cells on the path.   [[1,3,1],[1,5,1],[4,2,1]] -> 7 (1 -> 3 -> 1 -> 1 -> 1)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the canonical grid DP
 *   You can only arrive at (r, c) from the cell ABOVE or from the LEFT, so
 *        dp[r][c] = grid[r][c] + min(dp[r-1][c], dp[r][c-1])
 *   First row/column have a single predecessor. Learn this shape: "paths with restricted moves" =>
 *   dp[r][c] depends only on top and left, so a single rolling row (or in-place update) is enough.
 *   (If moves could go up/left too, you need Dijkstra - see Q080 1631.)
 *
 * STEP 2: EDGE CASES
 *   - 1x1 grid ; single row / single column (only one possible path)
 *   - zeros ; large values (sums fit in int under the constraints)
 *   - do not modify the caller's grid unless allowed (in-place variant works on a copy here)
 */
public class C06_LC0064_MinimumPathSum {

    // APPROACH 1: Plain recursion from the start.
    // Time O(2^(R+C))   Space O(R + C)
    static int recursion(int[][] g) { return rec(g, 0, 0); }

    private static int rec(int[][] g, int r, int c) {
        int R = g.length, C = g[0].length;
        if (r == R - 1 && c == C - 1) return g[r][c];
        int down = r + 1 < R ? rec(g, r + 1, c) : Integer.MAX_VALUE;
        int right = c + 1 < C ? rec(g, r, c + 1) : Integer.MAX_VALUE;
        return g[r][c] + Math.min(down, right);
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(R*C)   Space O(R*C)
    static int memo(int[][] g) {
        int[][] m = new int[g.length][g[0].length];
        for (int[] row : m) Arrays.fill(row, -1);
        return top(g, 0, 0, m);
    }

    private static int top(int[][] g, int r, int c, int[][] m) {
        int R = g.length, C = g[0].length;
        if (r == R - 1 && c == C - 1) return g[r][c];
        if (m[r][c] != -1) return m[r][c];
        int down = r + 1 < R ? top(g, r + 1, c, m) : Integer.MAX_VALUE;
        int right = c + 1 < C ? top(g, r, c + 1, m) : Integer.MAX_VALUE;
        return m[r][c] = g[r][c] + Math.min(down, right);
    }

    // APPROACH 3: Bottom-up 2D table.
    // Time O(R*C)   Space O(R*C)
    static int dp2D(int[][] g) {
        int R = g.length, C = g[0].length;
        int[][] dp = new int[R][C];
        dp[0][0] = g[0][0];
        for (int c = 1; c < C; c++) dp[0][c] = dp[0][c - 1] + g[0][c];
        for (int r = 1; r < R; r++) dp[r][0] = dp[r - 1][0] + g[r][0];
        for (int r = 1; r < R; r++)
            for (int c = 1; c < C; c++) dp[r][c] = g[r][c] + Math.min(dp[r - 1][c], dp[r][c - 1]);
        return dp[R - 1][C - 1];
    }

    // APPROACH 4 (OPTIMAL space): One rolling row; dp[c] holds the value from the row above until overwritten.
    // Time O(R*C)   Space O(C)
    static int dp1D(int[][] g) {
        int R = g.length, C = g[0].length;
        int[] dp = new int[C];
        dp[0] = g[0][0];
        for (int c = 1; c < C; c++) dp[c] = dp[c - 1] + g[0][c];
        for (int r = 1; r < R; r++) {
            dp[0] += g[r][0];
            for (int c = 1; c < C; c++) dp[c] = g[r][c] + Math.min(dp[c], dp[c - 1]);     // dp[c] = above, dp[c-1] = left
        }
        return dp[C - 1];
    }

    /*
     * TIPS & TRICKS
     *  - Only right/down moves => dp[r][c] = cell + min(top, left): fill row by row. Same template as Unique Paths
     *    (62: add), Minimum Path Sum (min), Dungeon Game (Q128: backwards + clamp), Triangle (120).
     *  - Rolling array: process left to right, `dp[c]` (not yet overwritten) is the top neighbour.
     *  - Recover the actual path by walking back from the end choosing the smaller predecessor.
     *  - Related: 62, 63, 120, 174, 221 (Q035), 931, 1301, 741, 2304.
     */

    public static void main(String[] args) {
        int[][][] t = {{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}, {{1, 2, 3}, {4, 5, 6}}, {{7}}, {{1, 2, 3, 4}}, {{1}, {2}, {3}}, {{0, 0}, {0, 0}}, {{5, 4}, {1, 1}}, {{1, 2, 5}, {3, 2, 1}}};
        int[] e = {7, 12, 7, 10, 6, 0, 7, 6};
        for (int i = 0; i < t.length; i++) {
            ck("recursion", e[i], recursion(t[i]));
            ck("memo", e[i], memo(t[i]));
            ck("dp2D", e[i], dp2D(t[i]));
            ck("dp1D", e[i], dp1D(t[i]));
        }
        System.out.println("LC 64: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
