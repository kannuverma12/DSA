package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q253 | LeetCode 1254 - Number of Closed Islands   [Medium]
 * Topics: Array, DFS, BFS, Union-Find, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1254 - Number of Closed Islands)
 *   https://leetcode.com/problems/number-of-closed-islands/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a 2D grid consists of 0s (land) and 1s (water).  An island is a maximal 4-directionally connected group of 0s
 *   and a closed island is an island totally (all left, top, right, bottom) surrounded by 1s.
 *
 *   Return the number of closed islands.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[1,1,1,1,1,1,1,0],[1,0,0,0,0,1,1,0],[1,0,1,0,1,1,1,0],[1,0,0,0,0,1,0,1],[1,1,1,1,1,1,1,0]]
 *
 *   Output: 2
 *
 *   Explanation:
 *
 *   - The grid contains four islands of 0s.
 *   - The island spanning rows 1 to 3 and columns 1 to 4 is surrounded entirely by 1s. It also encloses the water cell at
 *     row 2, column 2. It is therefore closed.
 *
 *   - The single 0 at row 3, column 6 has 1s on all four sides, so it is also closed.
 *   - The two remaining islands both lie in column 7, which is on the border of the grid, so neither of them is closed.
 *   - Two islands are closed, shown in gray, so the answer is 2.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[0,0,1,0,0],[0,1,0,1,0],[0,1,1,1,0]]
 *
 *   Output: 1
 *
 *   Explanation:
 *
 *   - The grid contains three islands of 0s.
 *   - The single 0 at row 1, column 2 has 1s above it, below it, to its left and to its right, so it is closed. It is
 *     shown in gray.
 *
 *   - The island formed by rows 0 to 2 of column 0 together with row 0, column 1 lies on the border, so it is not closed.
 *   - The island formed by rows 0 to 2 of column 4 together with row 0, column 3 also lies on the border, so it is not
 *     closed.
 *
 *   - One island is closed, so the answer is 1.
 *
 *   Example 3:
 *
 *   Input: grid = [[1,1,1,1,1,1,1],[1,0,0,0,0,0,1],[1,0,1,1,1,0,1],[1,0,1,0,1,0,1],[1,0,1,1,1,0,1],[1,0,0,0,0,0,1],[1,1,1,1,1,1,1]]
 *
 *   Output: 2
 *
 *   Explanation:
 *
 *   - The grid contains two islands of 0s, one nested inside the other.
 *   - The outer island is the ring of 0s occupying rows 1 to 5 and columns 1 to 5. It is enclosed by the outer border of
 *     1s, so it is closed.
 *
 *   - The inner island is the single 0 at row 3, column 3. It is enclosed by the inner ring of 1s, so it is also closed.
 *   - Both islands are closed, so the answer is 2.
 *
 *   Constraints:
 *
 *   - 1 <= grid.length, grid[0].length <= 100
 *   - 0 <= grid[i][j] <=1
 *
 * PROBLEM
 *   grid of 0 (LAND) and 1 (WATER) - note the inverted meaning compared with Q015. An island is a group of 4-connected 0s. A CLOSED
 *   island is completely surrounded by water (1) on all four sides - i.e. it touches NO border cell. Count the closed islands.
 *   see the examples in main: results 2, 1, 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Q015 (flood fill) + Q164 (flood from the border to eliminate escapees)
 *   Two clean strategies:
 *     (a) FLOOD THE BORDER FIRST: DFS/BFS from every border 0 and turn the whole connected land into water (it can't be closed).
 *         Then every REMAINING island is closed: count them with one more flood-fill pass.
 *     (b) COUNT WITH A FLAG: flood each island; it is closed iff no cell of it lies on the border (the DFS returns false when it
 *         steps outside the grid). The flood must continue after the "escape" is found so the whole island is marked once.
 *
 * STEP 2: EDGE CASES
 *   - land touching the border anywhere (even a single cell) disqualifies the whole island
 *   - grids smaller than 3x3 cannot contain a closed island
 *   - an island enclosed by water that is itself inside another island ("lake inside land") - 4-connectivity only
 *   - mutate a copy so tests can reuse the inputs
 */
public class Q253_LC1254_NumberOfClosedIslands {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: Sink the border-connected land first, then count the remaining islands.
    // Time O(R*C)   Space O(R*C) recursion worst case
    static int floodBorderThenCount(int[][] input) {
        int[][] g = copy(input);
        int R = g.length, C = g[0].length, count = 0;
        for (int r = 0; r < R; r++) { sink(g, r, 0); sink(g, r, C - 1); }
        for (int c = 0; c < C; c++) { sink(g, 0, c); sink(g, R - 1, c); }
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) if (g[r][c] == 0) { count++; sink(g, r, c); }
        return count;
    }

    private static void sink(int[][] g, int r, int c) {
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != 0) return;
        g[r][c] = 1;
        for (int[] d : D) sink(g, r + d[0], c + d[1]);
    }

    // APPROACH 2: One DFS per island that reports whether it ever touched the border.
    // Time O(R*C)   Space O(R*C)
    static int escapeFlag(int[][] input) {
        int[][] g = copy(input);
        int R = g.length, C = g[0].length, count = 0;
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++)
                if (g[r][c] == 0 && closed(g, r, c)) count++;
        return count;
    }

    private static boolean closed(int[][] g, int r, int c) {                    // returns true iff the island has no border cell
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length) return false;  // stepped outside: the island touches the border
        if (g[r][c] != 0) return true;                                           // water or visited: no problem
        g[r][c] = 2;                                                             // visited marker
        boolean ok = true;
        for (int[] d : D) ok &= closed(g, r + d[0], c + d[1]);                   // `&=` keeps exploring (no short circuit)
        return ok;
    }

    // APPROACH 3: BFS version of the border flood (no recursion).
    // Time O(R*C)   Space O(R + C) frontier
    static int bfs(int[][] input) {
        int[][] g = copy(input);
        int R = g.length, C = g[0].length, count = 0;
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) {
                boolean border = r == 0 || c == 0 || r == R - 1 || c == C - 1;
                if (g[r][c] != 0 || !border) continue;
                g[r][c] = 1;
                q.add(new int[] {r, c});
            }
        flood(g, q);
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++)
                if (g[r][c] == 0) { count++; g[r][c] = 1; q.add(new int[] {r, c}); flood(g, q); }
        return count;
    }

    private static void flood(int[][] g, Deque<int[]> q) {
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            for (int[] d : D) {
                int nr = cur[0] + d[0], nc = cur[1] + d[1];
                if (nr >= 0 && nc >= 0 && nr < g.length && nc < g[0].length && g[nr][nc] == 0) { g[nr][nc] = 1; q.add(new int[] {nr, nc}); }
            }
        }
    }

    private static int[][] copy(int[][] g) { int[][] c = new int[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

    /*
     * TIPS & TRICKS
     *  - "Enclosed / closed / surrounded region" => remove everything connected to the BORDER first (Q164, Q066); what is left is the answer.
     *  - If you use the flag version, never short-circuit the neighbour exploration - mark the WHOLE island visited even after finding that it escapes.
     *  - Read the grid legend: here 0 = land and 1 = water (the opposite of Q015).
     *  - Related: Q015 200, Q164 130, Q066 417, 1020 Number of Enclaves, 695, 1905 Count Sub Islands, Q163 827, 463.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{1, 1, 1, 1, 1, 1, 1, 0}, {1, 0, 0, 0, 0, 1, 1, 0}, {1, 0, 1, 0, 1, 1, 1, 0}, {1, 0, 0, 0, 0, 1, 0, 1}, {1, 1, 1, 1, 1, 1, 1, 0}},
            {{0, 0, 1, 0, 0}, {0, 1, 0, 1, 0}, {0, 1, 1, 1, 0}},
            {{1, 1, 1, 1, 1, 1, 1}, {1, 0, 0, 0, 0, 0, 1}, {1, 0, 1, 1, 1, 0, 1}, {1, 0, 1, 0, 1, 0, 1}, {1, 0, 1, 1, 1, 0, 1}, {1, 0, 0, 0, 0, 0, 1}, {1, 1, 1, 1, 1, 1, 1}},
            {{0}}, {{1, 1, 1}, {1, 0, 1}, {1, 1, 1}}, {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}, {{1, 1, 1, 1}, {1, 0, 0, 1}, {1, 0, 0, 1}, {1, 1, 1, 1}}, {{1, 0, 1}, {0, 1, 0}, {1, 0, 1}}
        };
        int[] e = {2, 1, 2, 0, 1, 0, 1, 0};
        for (int i = 0; i < t.length; i++) {
            ck("floodBorderThenCount", e[i], floodBorderThenCount(t[i]));
            ck("escapeFlag", e[i], escapeFlag(t[i]));
            ck("bfs", e[i], bfs(t[i]));
        }
        System.out.println("LC 1254: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
