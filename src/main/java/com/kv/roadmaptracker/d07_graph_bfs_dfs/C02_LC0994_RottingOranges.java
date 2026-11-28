package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Core 2 of 9

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q136 | LeetCode 994 - Rotting Oranges   [Medium]
 * Topics: Array, BFS, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 994 - Rotting Oranges)
 *   https://leetcode.com/problems/rotting-oranges/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an m x n grid where each cell can have one of three values:
 *
 *   - 0 representing an empty cell,
 *   - 1 representing a fresh orange, or
 *   - 2 representing a rotten orange.
 *
 *   Every minute, any fresh orange that is 4-directionally adjacent to a rotten orange becomes rotten.
 *
 *   Return the minimum number of minutes that must elapse until no cell has a fresh orange. If this is impossible, return
 *   -1.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[2,1,1],[1,1,0],[0,1,1]]
 *   Output: 4
 *
 *   Example 2:
 *
 *   Input: grid = [[2,1,1],[0,1,1],[1,0,1]]
 *   Output: -1
 *   Explanation: The orange in the bottom left corner (row 2, column 0) is never rotten, because rotting only happens
 *   4-directionally.
 *
 *   Example 3:
 *
 *   Input: grid = [[0,2]]
 *   Output: 0
 *   Explanation: Since there are already no fresh oranges at minute 0, the answer is just 0.
 *
 *   Constraints:
 *
 *   - m == grid.length
 *   - n == grid[i].length
 *   - 1 <= m, n <= 10
 *   - grid[i][j] is 0, 1, or 2.
 *
 * PROBLEM
 *   grid: 0 empty, 1 fresh orange, 2 rotten orange. Each minute every fresh orange 4-adjacent to a rotten one
 *   rots. Return the minimum minutes until no fresh orange remains, or -1 if impossible.
 *   [[2,1,1],[1,1,0],[0,1,1]] -> 4      [[2,1,1],[0,1,1],[1,0,1]] -> -1 (the bottom-left orange is isolated)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- MULTI-SOURCE BFS ("level = minute")
 *   Rotting spreads simultaneously from ALL rotten oranges, so push every rotten orange into the queue at
 *   time 0 and run BFS level by level; the number of levels needed to infect everything is the answer.
 *   Track the count of FRESH oranges: decrement as they rot; if any remain at the end -> -1.
 *   (Same engine as 542 01 Matrix and the safeness distances in Q028 2812.)
 *
 * STEP 2: EDGE CASES
 *   - no fresh oranges at all -> 0 (even if there are no rotten ones either)
 *   - fresh oranges but no rotten ones -> -1
 *   - unreachable fresh orange (walled off by empty cells) -> -1
 *   - count a minute only when at least one orange rots in that level (avoid the off-by-one at the end)
 */
public class C02_LC0994_RottingOranges {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: Round-by-round simulation of the grid (the literal problem statement).
    // Time O((R*C)^2) worst   Space O(R*C)
    static int simulation(int[][] input) {
        int R = input.length, C = input[0].length;
        int[][] g = new int[R][];
        for (int i = 0; i < R; i++) g[i] = input[i].clone();
        int minutes = 0;
        while (true) {
            java.util.List<int[]> toRot = new java.util.ArrayList<>();
            for (int r = 0; r < R; r++)
                for (int c = 0; c < C; c++)
                    if (g[r][c] == 1)
                        for (int[] d : D) {
                            int nr = r + d[0], nc = c + d[1];
                            if (nr >= 0 && nc >= 0 && nr < R && nc < C && g[nr][nc] == 2) { toRot.add(new int[] {r, c}); break; }
                        }
            if (toRot.isEmpty()) break;
            for (int[] p : toRot) g[p[0]][p[1]] = 2;
            minutes++;
        }
        for (int[] row : g) for (int x : row) if (x == 1) return -1;
        return minutes;
    }

    // APPROACH 2 (OPTIMAL): Multi-source BFS by levels with a fresh-orange counter.
    // Time O(R*C)   Space O(R*C)
    static int multiSourceBfs(int[][] input) {
        int R = input.length, C = input[0].length, fresh = 0;
        int[][] g = new int[R][];
        for (int i = 0; i < R; i++) g[i] = input[i].clone();
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) { if (g[r][c] == 2) q.add(new int[] {r, c}); else if (g[r][c] == 1) fresh++; }
        int minutes = 0;
        while (!q.isEmpty() && fresh > 0) {
            minutes++;
            for (int size = q.size(); size > 0; size--) {
                int[] cur = q.poll();
                for (int[] d : D) {
                    int nr = cur[0] + d[0], nc = cur[1] + d[1];
                    if (nr >= 0 && nc >= 0 && nr < R && nc < C && g[nr][nc] == 1) { g[nr][nc] = 2; fresh--; q.add(new int[] {nr, nc}); }
                }
            }
        }
        return fresh == 0 ? minutes : -1;
    }

    // APPROACH 3: BFS storing the minute with each queue entry (no level loop); answer = last timestamp.
    // Time O(R*C)   Space O(R*C)
    static int bfsWithTimestamps(int[][] input) {
        int R = input.length, C = input[0].length, fresh = 0;
        int[][] g = new int[R][];
        for (int i = 0; i < R; i++) g[i] = input[i].clone();
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) { if (g[r][c] == 2) q.add(new int[] {r, c, 0}); else if (g[r][c] == 1) fresh++; }
        int last = 0;
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            last = cur[2];
            for (int[] d : D) {
                int nr = cur[0] + d[0], nc = cur[1] + d[1];
                if (nr >= 0 && nc >= 0 && nr < R && nc < C && g[nr][nc] == 1) { g[nr][nc] = 2; fresh--; q.add(new int[] {nr, nc, cur[2] + 1}); }
            }
        }
        return fresh == 0 ? last : -1;
    }

    /*
     * TIPS & TRICKS
     *  - "Spreads from several sources at once, minimum time" => MULTI-SOURCE BFS (enqueue all sources first).
     *  - Keep a counter of the things still to infect; the answer is -1 iff the counter is non-zero afterwards.
     *  - Level-by-level BFS (`for size = q.size()`) gives the time directly; stop when the counter hits 0 to
     *    avoid counting an extra empty level.
     *  - Related: 542 01 Matrix, 1091, 286 Walls and Gates, 1162 As Far from Land as Possible, 2812, 200.
     */

    public static void main(String[] args) {
        int[][][] t = {{{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}, {{2, 1, 1}, {0, 1, 1}, {1, 0, 1}}, {{0, 2}}, {{0}}, {{1}}, {{2}}, {{2, 1, 1, 1, 1}}, {{1, 2}, {1, 1}}, {{2, 0, 1}, {0, 0, 0}, {1, 0, 2}}};
        int[] e = {4, -1, 0, 0, -1, 0, 4, 2, -1};
        for (int i = 0; i < t.length; i++) {
            ck("simulation", e[i], simulation(t[i]));
            ck("multiSourceBfs", e[i], multiSourceBfs(t[i]));
            ck("bfsWithTimestamps", e[i], bfsWithTimestamps(t[i]));
        }
        System.out.println("LC 994: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
