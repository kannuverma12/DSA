package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Core 1 of 9

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * LeetCode 200 - Number of Islands   [Medium]
 * Topics: Array, DFS, BFS, Union-Find, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 200 - Number of Islands)
 *   https://leetcode.com/problems/number-of-islands/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an m x n 2D binary grid grid which represents a map of '1's (land) and '0's (water), return the number of
 *   islands.
 *
 *   An island is surrounded by water and is formed by connecting adjacent lands horizontally or vertically. You may assume
 *   all four edges of the grid are all surrounded by water.
 *
 *   Example 1:
 *
 *   Input: grid = [
 *     ["1","1","1","1","0"],
 *     ["1","1","0","1","0"],
 *     ["1","1","0","0","0"],
 *     ["0","0","0","0","0"]
 *   ]
 *   Output: 1
 *
 *   Example 2:
 *
 *   Input: grid = [
 *     ["1","1","0","0","0"],
 *     ["1","1","0","0","0"],
 *     ["0","0","1","0","0"],
 *     ["0","0","0","1","1"]
 *   ]
 *   Output: 3
 *
 *   Constraints:
 *
 *   - m == grid.length
 *   - n == grid[i].length
 *   - 1 <= m, n <= 300
 *   - grid[i][j] is '0' or '1'.
 *
 * PROBLEM
 *   Grid of '1' (land) and '0' (water). Count islands = groups of 4-directionally connected 1s.
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Count connected components in a grid" => FLOOD FILL. Scan every cell; when you meet an
 *   unvisited land cell, count++ and flood the whole island (DFS/BFS) so it is never counted
 *   again. A grid is an implicit graph: neighbours = 4 directions, bounds-check each.
 *
 * STEP 2: EDGE CASES
 *   - empty grid / 0 columns
 *   - all water -> 0 ; all land -> 1
 *   - diagonal cells are NOT connected
 *   - deep recursion: a 300x300 snake grid can overflow the DFS stack -> prefer BFS / iterative
 *   - do not mutate the caller's input unless allowed (here we clone it so tests are repeatable)
 */
public class C01_LC0200_NumberOfIslands {

    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: DFS flood fill, "sink" visited land by overwriting it with '0'.
    // Time O(R*C)   Space O(R*C) worst-case recursion depth (no extra visited array)
    static int dfs(char[][] g) {
        int count = 0;
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if (g[r][c] == '1') { 
                    count++; 
                    sink(g, r, c); 
                }
        return count;
    }

    private static void sink(char[][] g, int r, int c) {
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != '1') 
            return;
        g[r][c] = '0';
        for (int[] d : DIRS) 
            sink(g, r + d[0], c + d[1]);
    }

    // APPROACH 2: BFS with an explicit queue (no stack overflow).
    // Time O(R*C)   Space O(min(R, C)) queue frontier
    static int bfs(char[][] g) {
        int R = g.length, C = R == 0 ? 0 : g[0].length, count = 0;
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) {
                if (g[r][c] != '1') continue;
                count++;
                g[r][c] = '0';
                q.add(new int[] {r, c});
                while (!q.isEmpty()) {
                    int[] cur = q.poll();
                    for (int[] d : DIRS) {
                        int nr = cur[0] + d[0], nc = cur[1] + d[1];
                        if (nr >= 0 && nc >= 0 && nr < R && nc < C && g[nr][nc] == '1') {
                            g[nr][nc] = '0';                  // mark when ENQUEUING (avoids duplicates)
                            q.add(new int[] {nr, nc});
                        }
                    }
                }
            }
        return count;
    }

    // APPROACH 3: Union-Find (DSU). Start with count = #land cells; each successful union
    // merges two islands -> count--. Useful when land arrives ONLINE (LC 305 Number of Islands II).
    // Time O(R*C * alpha)   Space O(R*C)
    static int unionFind(char[][] g) {
        int R = g.length, C = R == 0 ? 0 : g[0].length, count = 0;
        int[] parent = new int[R * C];
        for (int i = 0; i < parent.length; i++) parent[i] = i;
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++)
                if (g[r][c] == '1') count++;
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) {
                if (g[r][c] != '1') continue;
                if (r + 1 < R && g[r + 1][c] == '1') count -= union(parent, r * C + c, (r + 1) * C + c);
                if (c + 1 < C && g[r][c + 1] == '1') count -= union(parent, r * C + c, r * C + c + 1);
            }
        return count;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    private static int union(int[] p, int a, int b) {
        int ra = find(p, a), rb = find(p, b);
        if (ra == rb) return 0;
        p[ra] = rb;
        return 1;
    }

    /*
     * TIPS & TRICKS
     *  - Grid + "connected / regions / count groups" => flood fill. Template:
     *       for each cell: if (unvisited target) { count++; fill(cell); }
     *  - Mark visited at PUSH time in BFS, at ENTRY time in DFS.
     *  - `int[][] DIRS = {{1,0},{-1,0},{0,1},{0,-1}}` removes four copy-pasted calls.
     *  - Related: 695 Max Area of Island, 130 Surrounded Regions, 417 Pacific Atlantic,
     *    1254 Closed Islands, 994 Rotting Oranges (multi-source BFS), 827 Making a Large Island,
     *    547 Provinces, 305 Islands II (DSU online).
     */

    private static char[][] grid(String... rows) {
        char[][] g = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray();
        return g;
    }

    public static void main(String[] args) {
        String[][] t = {
            {"11110", "11010", "11000", "00000"},
            {"11000", "11000", "00100", "00011"},
            {"0"}, {"1"}, {"101", "010", "101"}, {"1111", "1111"}, {"0000"}
        };
        int[] e = {1, 3, 0, 1, 5, 1, 0};
        for (int i = 0; i < t.length; i++) {
            ck("dfs", e[i], dfs(grid(t[i])));
            ck("bfs", e[i], bfs(grid(t[i])));
            ck("unionFind", e[i], unionFind(grid(t[i])));
        }
        System.out.println("LC 200: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
