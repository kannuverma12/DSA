package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Stretch 1 of 3

/**
 * =====================================================================================
 * Q035 | LeetCode 221 - Maximal Square   [Medium]
 * Topics: Array, Dynamic Programming, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 221 - Maximal Square)
 *   https://leetcode.com/problems/maximal-square/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an m x n binary matrix filled with 0's and 1's, find the largest square containing only 1's and return its area.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [["1","0","1","0","0"],["1","0","1","1","1"],["1","1","1","1","1"],["1","0","0","1","0"]]
 *   Output: 4
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [["0","1"],["1","0"]]
 *   Output: 1
 *
 *   Example 3:
 *
 *   Input: matrix = [["0"]]
 *   Output: 0
 *
 *   Constraints:
 *
 *   - m == matrix.length
 *   - n == matrix[i].length
 *   - 1 <= m, n <= 300
 *   - matrix[i][j] is '0' or '1'.
 *
 * PROBLEM
 *   Binary matrix of '0'/'1'. Find the largest square containing only '1's; return its AREA.
 *   [["1","0","1","0","0"],["1","0","1","1","1"],["1","1","1","1","1"],["1","0","0","1","0"]] -> 4
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Largest square ending at (i, j) as its BOTTOM-RIGHT corner" => 2D DP:
 *        dp[i][j] = 0                                       if cell is '0'
 *        dp[i][j] = 1 + min(dp[i-1][j], dp[i][j-1], dp[i-1][j-1])   if cell is '1'
 *   Intuition: the square's side is limited by the weakest of the three neighbours (top, left,
 *   diagonal). Answer = (max dp)^2.
 *
 * STEP 2: EDGE CASES
 *   - all zeros -> 0 ; all ones -> min(R, C)^2
 *   - single row / column (answer is 0 or 1)
 *   - a ROW/COL of ones is not a square (area 1)
 *   - return area, not side
 */
public class S01_LC0221_MaximalSquare {

    // APPROACH 1: Brute force - for each cell as top-left, grow the side while all cells are '1'.
    // Time O((R*C)^2 * min(R,C)) naive / O(R*C*min(R,C)^2)   Space O(1)
    static int bruteForce(char[][] m) {
        int R = m.length, C = R == 0 ? 0 : m[0].length, best = 0;
        for (int i = 0; i < R; i++)
            for (int j = 0; j < C; j++) {
                if (m[i][j] != '1') continue;
                int side = 1;
                while (i + side < R && j + side < C && squareAllOnes(m, i, j, side + 1)) side++;
                best = Math.max(best, side);
            }
        return best * best;
    }

    private static boolean squareAllOnes(char[][] m, int r, int c, int side) {
        for (int i = r; i < r + side; i++) for (int j = c; j < c + side; j++) if (m[i][j] != '1') return false;
        return true;
    }

    // APPROACH 2 (OPTIMAL, clear): 2D DP, dp[i][j] = side of the largest square with corner (i-1, j-1).
    // Time O(R*C)   Space O(R*C)
    static int dp2D(char[][] m) {
        int R = m.length, C = R == 0 ? 0 : m[0].length, best = 0;
        int[][] dp = new int[R + 1][C + 1];                      // 1-based padding removes boundary checks
        for (int i = 1; i <= R; i++)
            for (int j = 1; j <= C; j++)
                if (m[i - 1][j - 1] == '1') {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
                    best = Math.max(best, dp[i][j]);
                }
        return best * best;
    }

    // APPROACH 3 (OPTIMAL space): Rolling 1D DP - keep the previous row and the saved diagonal.
    // Time O(R*C)   Space O(C)
    static int dp1D(char[][] m) {
        int R = m.length, C = R == 0 ? 0 : m[0].length, best = 0;
        int[] dp = new int[C + 1];
        for (int i = 1; i <= R; i++) {
            int diag = 0;                                         // dp[i-1][j-1]
            for (int j = 1; j <= C; j++) {
                int upOld = dp[j];                                // dp[i-1][j]
                dp[j] = m[i - 1][j - 1] == '1' ? 1 + Math.min(diag, Math.min(dp[j], dp[j - 1])) : 0;
                best = Math.max(best, dp[j]);
                diag = upOld;
            }
        }
        return best * best;
    }

    /*
     * TIPS & TRICKS
     *  - "Largest square/rectangle of 1s" - DP on the CORNER with min of three neighbours.
     *  - Rectangles (85) are different: histogram + monotonic stack per row.
     *  - Padding the DP with an extra row/column of zeros removes all `i == 0 || j == 0` ifs.
     *  - Rolling-array trick: save the diagonal in a temp before overwriting.
     *  - Related: 1277 Count Square Submatrices, 85, 304 Range Sum 2D, 64 Min Path Sum, 562.
     */

    private static char[][] g(String... rows) {
        char[][] r = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) r[i] = rows[i].toCharArray();
        return r;
    }

    public static void main(String[] args) {
        char[][][] t = {
            g("10100", "10111", "11111", "10010"), g("01", "10"), g("0"), g("1"), g("111", "111", "111"),
            g("11111"), g("1", "1", "1"), g("0000"), g("11", "11", "01")
        };
        int[] e = {4, 1, 0, 1, 9, 1, 1, 0, 4};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("dp2D", e[i], dp2D(t[i]));
            ck("dp1D", e[i], dp1D(t[i]));
        }
        System.out.println("LC 221: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
