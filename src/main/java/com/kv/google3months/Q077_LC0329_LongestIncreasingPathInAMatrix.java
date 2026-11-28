package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q077 | LeetCode 329 - Longest Increasing Path in a Matrix   [Hard]
 * Topics: Array, DP, DFS, BFS, Topological Sort, Memoization, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 329 - Longest Increasing Path in a Matrix)
 *   https://leetcode.com/problems/longest-increasing-path-in-a-matrix/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an m x n integers matrix, return the length of the longest increasing path in matrix.
 *
 *   From each cell, you can either move in four directions: left, right, up, or down. You may not move diagonally or move
 *   outside the boundary (i.e., wrap-around is not allowed).
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[9,9,4],[6,6,8],[2,1,1]]
 *   Output: 4
 *   Explanation: The longest increasing path is [1, 2, 6, 9].
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[3,4,5],[3,2,6],[2,2,1]]
 *   Output: 4
 *   Explanation: The longest increasing path is [3, 4, 5, 6]. Moving diagonally is not allowed.
 *
 *   Example 3:
 *
 *   Input: matrix = [[1]]
 *   Output: 1
 *
 *   Constraints:
 *
 *   - m == matrix.length
 *   - n == matrix[i].length
 *   - 1 <= m, n <= 200
 *   - 0 <= matrix[i][j] <= 2^31 - 1
 *
 * PROBLEM
 *   From any cell move 4-directionally to a neighbour with a STRICTLY greater value. Return the length
 *   (number of cells) of the longest such path.  [[9,9,4],[6,6,8],[2,1,1]] -> 4 (1 -> 2 -> 6 -> 9)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- DFS + MEMOISATION on a DAG
 *   "Strictly increasing" means the graph of allowed moves has NO CYCLES (a DAG). The longest path in a
 *   DAG = memoised DFS: len(cell) = 1 + max len(bigger neighbour). Each cell is computed once => O(R*C).
 *   Equivalent: TOPOLOGICAL SORT (Kahn) - peel cells with no smaller neighbour, count the number of
 *   layers = longest path.
 *
 * STEP 2: EDGE CASES
 *   - 1x1 -> 1 ; all equal values -> 1 ; strictly increasing snake -> R*C (deep recursion!)
 *   - no `visited` array is needed in DFS (DAG); the memo doubles as the visited marker
 *   - recursion depth up to R*C (200x200): fine on typical stacks, use Kahn if worried
 */
public class Q077_LC0329_LongestIncreasingPathInAMatrix {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: Plain DFS from every cell, no memo.
    // Time O(2^(R+C)) worst   Space O(R*C) depth
    static int bruteDfs(int[][] m) {
        int best = 0;
        for (int r = 0; r < m.length; r++) for (int c = 0; c < m[0].length; c++) best = Math.max(best, dfs(m, r, c));
        return best;
    }

    private static int dfs(int[][] m, int r, int c) {
        int best = 1;
        for (int[] d : D) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nc >= 0 && nr < m.length && nc < m[0].length && m[nr][nc] > m[r][c]) best = Math.max(best, 1 + dfs(m, nr, nc));
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL, standard): DFS + memoisation.
    // Time O(R*C)   Space O(R*C)
    static int memoDfs(int[][] m) {
        int[][] memo = new int[m.length][m[0].length];
        int best = 0;
        for (int r = 0; r < m.length; r++) for (int c = 0; c < m[0].length; c++) best = Math.max(best, solve(m, r, c, memo));
        return best;
    }

    private static int solve(int[][] m, int r, int c, int[][] memo) {
        if (memo[r][c] != 0) return memo[r][c];
        int best = 1;
        for (int[] d : D) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nc >= 0 && nr < m.length && nc < m[0].length && m[nr][nc] > m[r][c]) best = Math.max(best, 1 + solve(m, nr, nc, memo));
        }
        return memo[r][c] = best;
    }

    // APPROACH 3: Topological sort (Kahn) - the number of BFS layers is the longest path. No recursion.
    // Time O(R*C)   Space O(R*C)
    static int kahnLayers(int[][] m) {
        int R = m.length, C = m[0].length;
        int[][] indeg = new int[R][C];
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++)
                for (int[] d : D) {
                    int nr = r + d[0], nc = c + d[1];
                    if (nr >= 0 && nc >= 0 && nr < R && nc < C && m[nr][nc] < m[r][c]) indeg[r][c]++;     // edge smaller -> bigger
                }
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (indeg[r][c] == 0) q.add(new int[] {r, c});
        int layers = 0;
        while (!q.isEmpty()) {
            layers++;
            for (int size = q.size(); size > 0; size--) {
                int[] cur = q.poll();
                for (int[] d : D) {
                    int nr = cur[0] + d[0], nc = cur[1] + d[1];
                    if (nr >= 0 && nc >= 0 && nr < R && nc < C && m[nr][nc] > m[cur[0]][cur[1]] && --indeg[nr][nc] == 0) q.add(new int[] {nr, nc});
                }
            }
        }
        return layers;
    }

    // APPROACH 4: Sort cells by value ascending and relax into bigger neighbours (DP over sorted order).
    // Time O(RC log RC)   Space O(R*C)
    static int sortedDp(int[][] m) {
        int R = m.length, C = m[0].length;
        Integer[] order = new Integer[R * C];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> m[a / C][a % C] - m[b / C][b % C]);
        int[][] dp = new int[R][C];
        int best = 0;
        for (int id : order) {
            int r = id / C, c = id % C;
            dp[r][c] = 1;
            for (int[] d : D) {
                int nr = r + d[0], nc = c + d[1];
                if (nr >= 0 && nc >= 0 && nr < R && nc < C && m[nr][nc] < m[r][c]) dp[r][c] = Math.max(dp[r][c], dp[nr][nc] + 1);
            }
            best = Math.max(best, dp[r][c]);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Path with strictly increasing values" => the move graph is a DAG => memoised DFS (no visited set)
     *    or topological order. Non-strict would need cycle handling.
     *  - Memo array doubles as visited: 0 = not computed.
     *  - Kahn layering counts the longest chain; DP over values sorted ascending is the iterative twin.
     *  - Related: 300 LIS, 1048 Longest String Chain, 354, 124, 128, 2050, 2328 Number of Increasing Paths.
     */

    public static void main(String[] args) {
        int[][][] t = {{{9, 9, 4}, {6, 6, 8}, {2, 1, 1}}, {{3, 4, 5}, {3, 2, 6}, {2, 2, 1}}, {{1}}, {{5, 5}, {5, 5}}, {{1, 2, 3}, {6, 5, 4}, {7, 8, 9}}};
        int[] e = {4, 4, 1, 1, 9};
        for (int i = 0; i < t.length; i++) {
            ck("bruteDfs", e[i], bruteDfs(t[i]));
            ck("memoDfs", e[i], memoDfs(t[i]));
            ck("kahnLayers", e[i], kahnLayers(t[i]));
            ck("sortedDp", e[i], sortedDp(t[i]));
        }
        System.out.println("LC 329: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
