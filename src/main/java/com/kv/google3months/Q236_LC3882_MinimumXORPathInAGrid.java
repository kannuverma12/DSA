package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q236 | LeetCode 3882 - Minimum XOR Path in a Grid   [Medium]
 * Topics: Array, Dynamic Programming, Bit Manipulation, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3882 - Minimum XOR Path in a Grid)
 *   https://leetcode.com/problems/minimum-xor-path-in-a-grid/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 2D integer array grid of size m * n.
 *
 *   You start at the top-left cell (0, 0) and want to reach the bottom-right cell (m - 1, n - 1).
 *
 *   At each step, you may move either right or down.
 *
 *   The cost of a path is defined as the bitwise XOR of all the values in the cells along that path, including the start
 *   and end cells.
 *
 *   Return the minimum possible XOR value among all valid paths from (0, 0) to (m - 1, n - 1).
 *
 *   Example 1:
 *
 *   Input: grid = [[1,2],[3,4]]
 *
 *   Output: 6
 *
 *   Explanation:
 *
 *   There are two valid paths:
 *
 *   - (0, 0) → (0, 1) → (1, 1) with XOR: 1 XOR 2 XOR 4 = 7
 *   - (0, 0) → (1, 0) → (1, 1) with XOR: 1 XOR 3 XOR 4 = 6
 *
 *   The minimum XOR value among all valid paths is 6.
 *
 *   Example 2:
 *
 *   Input: grid = [[6,7],[5,8]]
 *
 *   Output: 9
 *
 *   Explanation:
 *
 *   There are two valid paths:
 *
 *   - (0, 0) → (0, 1) → (1, 1) with XOR: 6 XOR 7 XOR 8 = 9
 *   - (0, 0) → (1, 0) → (1, 1) with XOR: 6 XOR 5 XOR 8 = 11
 *
 *   The minimum XOR value among all valid paths is 9.
 *
 *   Example 3:
 *
 *   Input: grid = [[2,7,5]]
 *
 *   Output: 0
 *
 *   Explanation:
 *
 *   There is only one valid path:
 *
 *   - (0, 0) → (0, 1) → (0, 2) with XOR: 2 XOR 7 XOR 5 = 0
 *
 *   The XOR value of this path is 0, which is the minimum possible.
 *
 *   Constraints:
 *
 *   - 1 <= m == grid.length <= 1000
 *   - 1 <= n == grid[i].length <= 1000
 *   - m * n <= 1000
 *   - 0 <= grid[i][j] <= 1023​
 *
 * PROBLEM  (checked against the official statement above)
 *   An m x n grid of non-negative integers (each value < 1024 = 2^10). Move only RIGHT or DOWN from the top-left to the
 *   bottom-right cell. The cost of a path is the bitwise XOR of ALL values on it (both end cells included). Return the
 *   MINIMUM possible cost.   [[1,2],[3,4]] -> min(1^2^4, 1^3^4) = min(7, 6) = 6
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "reachable VALUES" DP (a greedy / min-DP does not work for XOR)
 *   For sums, dp[r][c] = min(top, left) + value is valid. For XOR it is NOT: min(x ^ v) over candidate x does not come from the
 *   minimum x. But the value space is SMALL (< 1024 because values < 2^10), so store for each cell the SET of XOR values that
 *   some path can have when it ARRIVES there:
 *        reach[r][c] = { x ^ grid[r][c] : x in reach[r-1][c] } UNION { x ^ grid[r][c] : x in reach[r][c-1] }
 *   with reach[0][0] = { grid[0][0] }. Represent a set as boolean[1024] (a bitset). The answer is the smallest set element at
 *   the bottom-right. Complexity O(m * n * 1024). The brute force enumerates all C(m+n-2, m-1) paths.
 *
 * STEP 2: EDGE CASES
 *   - 1x1 grid -> its value ; single row / column (one path) ; all zeros -> 0
 *   - an empty `reach` is impossible (every cell is reachable from the start)
 *   - the value range bound (1024) is what makes the DP feasible - note it in the complexity
 *   - rolling rows keep memory O(n * 1024)
 */
public class Q236_LC3882_MinimumXORPathInAGrid {

    private static final int RANGE = 1024;

    // APPROACH 1: Brute force - DFS over every right/down path.
    // Time O(C(m+n-2, m-1))   Space O(m + n)
    static int bruteForce(int[][] g) { return dfs(g, 0, 0, 0); }

    private static int dfs(int[][] g, int r, int c, int xor) {
        xor ^= g[r][c];
        if (r == g.length - 1 && c == g[0].length - 1) return xor;
        int best = Integer.MAX_VALUE;
        if (r + 1 < g.length) best = Math.min(best, dfs(g, r + 1, c, xor));
        if (c + 1 < g[0].length) best = Math.min(best, dfs(g, r, c + 1, xor));
        return best;
    }

    // APPROACH 2 (OPTIMAL for this value range): DP over the SET of achievable XORs per cell (boolean[1024] bitsets).
    // Time O(m * n * 1024)   Space O(m * n * 1024)
    static int reachableSets(int[][] g) {
        int m = g.length, n = g[0].length;
        boolean[][][] reach = new boolean[m][n][RANGE];
        reach[0][0][g[0][0]] = true;
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) {
                if (r == 0 && c == 0) continue;
                for (int x = 0; x < RANGE; x++) {
                    boolean ok = (r > 0 && reach[r - 1][c][x]) || (c > 0 && reach[r][c - 1][x]);
                    if (ok) reach[r][c][x ^ g[r][c]] = true;
                }
            }
        for (int x = 0; x < RANGE; x++) if (reach[m - 1][n - 1][x]) return x;
        return -1;
    }

    // APPROACH 3: Same DP with ROLLING rows (only the previous row and the current row are needed).
    // Time O(m * n * 1024)   Space O(n * 1024)
    static int rollingRows(int[][] g) {
        int m = g.length, n = g[0].length;
        boolean[][] prev = new boolean[n][RANGE], cur = new boolean[n][RANGE];
        for (int r = 0; r < m; r++) {
            for (boolean[] row : cur) java.util.Arrays.fill(row, false);
            for (int c = 0; c < n; c++) {
                if (r == 0 && c == 0) { cur[0][g[0][0]] = true; continue; }
                for (int x = 0; x < RANGE; x++) {
                    boolean ok = (r > 0 && prev[c][x]) || (c > 0 && cur[c - 1][x]);
                    if (ok) cur[c][x ^ g[r][c]] = true;
                }
            }
            boolean[][] t = prev; prev = cur; cur = t;
        }
        for (int x = 0; x < RANGE; x++) if (prev[n - 1][x]) return x;
        return -1;
    }

    /*
     * TIPS & TRICKS
     *  - A path-DP where the combining operator is NOT monotone (XOR, bitwise ops, modulo) cannot keep only one best value per
     *    cell. If the VALUE RANGE is small, keep the SET of reachable values (a bitset) per state.
     *  - The state space size = cells * range: check the constraint (values < 1024) before choosing this approach.
     *  - Sum/min/max paths (Q151 64, Q128 174) keep ONE value; modular/XOR paths keep a SET.
     *  - Related: Q151 64, Q223 62, 2435 Paths in Matrix Whose Sum Is Divisible by K (mod state), 1594 Maximum Non Negative Product
     *    in a Matrix, 741, 980, Q231 421.
     */

    public static void main(String[] args) {
        int[][] ex = {{1, 2}, {3, 4}};
        ck("example brute", 6, bruteForce(ex));
        ck("example sets", 6, reachableSets(ex));
        ck("example rolling", 6, rollingRows(ex));
        ck("1x1", 5, reachableSets(new int[][] {{5}}));
        ck("row", 7 ^ 1 ^ 2, reachableSets(new int[][] {{7, 1, 2}}));
        Random rnd = new Random(2);
        for (int it = 0; it < 400; it++) {
            int m = 1 + rnd.nextInt(5), n = 1 + rnd.nextInt(5);
            int[][] g = new int[m][n];
            for (int[] row : g) for (int c = 0; c < n; c++) row[c] = rnd.nextInt(RANGE);
            int b = bruteForce(g);
            ck("random sets", b, reachableSets(g));
            ck("random rolling", b, rollingRows(g));
        }
        System.out.println("LC 3882: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
