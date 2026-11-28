package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Core 5 of 9

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q052 | LeetCode 1091 - Shortest Path in Binary Matrix   [Medium]
 * Topics: Array, BFS, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1091 - Shortest Path in Binary Matrix)
 *   https://leetcode.com/problems/shortest-path-in-binary-matrix/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an n x n binary matrix grid, return the length of the shortest clear path in the matrix. If there is no clear
 *   path, return -1.
 *
 *   A clear path in a binary matrix is a path from the top-left cell (i.e., (0, 0)) to the bottom-right cell (i.e., (n -
 *   1, n - 1)) such that:
 *
 *   - All the visited cells of the path are 0.
 *   - All the adjacent cells of the path are 8-directionally connected (i.e., they are different and they share an edge or
 *     a corner).
 *
 *   The length of a clear path is the number of visited cells of this path.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[0,1],[1,0]]
 *   Output: 2
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[0,0,0],[1,1,0],[1,1,0]]
 *   Output: 4
 *
 *   Example 3:
 *
 *   Input: grid = [[1,0,0],[1,1,0],[1,1,0]]
 *   Output: -1
 *
 *   Constraints:
 *
 *   - n == grid.length
 *   - n == grid[i].length
 *   - 1 <= n <= 100
 *   - grid[i][j] is 0 or 1
 *
 * PROBLEM
 *   n x n grid of 0 (open) / 1 (blocked). Move in 8 directions through open cells from (0,0) to
 *   (n-1,n-1). Return the length (number of CELLS) of the shortest clear path, or -1.
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Shortest path, every move costs the same" => BFS (level by level). First time BFS reaches the
 *   target is the shortest. 8 directions instead of 4 - only the direction table changes.
 *   Variant for speed: A* with the Chebyshev distance heuristic (admissible with 8-way moves).
 *
 * STEP 2: EDGE CASES
 *   - start or end blocked -> -1
 *   - 1x1 grid with 0 -> 1 (path length counts cells)
 *   - no path ; path needs diagonal squeeze between two blocked cells (allowed here)
 *   - mark visited when ENQUEUING (otherwise cells get queued many times)
 */
public class C05_LC1091_ShortestPathInBinaryMatrix {

    private static final int[][] DIRS = {{-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}};

    // APPROACH 1: BFS with a visited array and a distance stored in the queue entry.
    // Time O(n^2)   Space O(n^2)
    static int bfsVisited(int[][] g) {
        int n = g.length;
        if (g[0][0] == 1 || g[n - 1][n - 1] == 1) return -1;
        boolean[][] seen = new boolean[n][n];
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[] {0, 0, 1});
        seen[0][0] = true;
        while (!q.isEmpty()) {
            int[] c = q.poll();
            if (c[0] == n - 1 && c[1] == n - 1) return c[2];
            for (int[] d : DIRS) {
                int r = c[0] + d[0], cc = c[1] + d[1];
                if (r >= 0 && cc >= 0 && r < n && cc < n && g[r][cc] == 0 && !seen[r][cc]) {
                    seen[r][cc] = true;
                    q.add(new int[] {r, cc, c[2] + 1});
                }
            }
        }
        return -1;
    }

    // APPROACH 2: BFS that marks visited IN PLACE (reuses the grid) and processes level by level.
    // Time O(n^2)   Space O(n) queue frontier (grid is cloned here to keep tests repeatable)
    static int bfsInPlace(int[][] input) {
        int n = input.length;
        int[][] g = new int[n][];
        for (int i = 0; i < n; i++) g[i] = input[i].clone();
        if (g[0][0] == 1 || g[n - 1][n - 1] == 1) return -1;
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[] {0, 0});
        g[0][0] = 1;
        int steps = 1;
        while (!q.isEmpty()) {
            for (int size = q.size(); size > 0; size--) {
                int[] c = q.poll();
                if (c[0] == n - 1 && c[1] == n - 1) return steps;
                for (int[] d : DIRS) {
                    int r = c[0] + d[0], cc = c[1] + d[1];
                    if (r >= 0 && cc >= 0 && r < n && cc < n && g[r][cc] == 0) { g[r][cc] = 1; q.add(new int[] {r, cc}); }
                }
            }
            steps++;
        }
        return -1;
    }

    // APPROACH 3: A* search - priority = steps so far + Chebyshev distance to the goal.
    // Same worst case as BFS but usually explores far fewer cells on open grids.
    // Time O(n^2 log n) worst   Space O(n^2)
    static int aStar(int[][] g) {
        int n = g.length;
        if (g[0][0] == 1 || g[n - 1][n - 1] == 1) return -1;
        int[][] best = new int[n][n];
        for (int[] row : best) java.util.Arrays.fill(row, Integer.MAX_VALUE);
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[3] - b[3]);          // {r, c, steps, f}
        best[0][0] = 1;
        pq.add(new int[] {0, 0, 1, 1 + (n - 1)});
        while (!pq.isEmpty()) {
            int[] c = pq.poll();
            if (c[0] == n - 1 && c[1] == n - 1) return c[2];
            if (c[2] > best[c[0]][c[1]]) continue;
            for (int[] d : DIRS) {
                int r = c[0] + d[0], cc = c[1] + d[1];
                if (r < 0 || cc < 0 || r >= n || cc >= n || g[r][cc] == 1) continue;
                int steps = c[2] + 1;
                if (steps < best[r][cc]) {
                    best[r][cc] = steps;
                    pq.add(new int[] {r, cc, steps, steps + Math.max(n - 1 - r, n - 1 - cc)});
                }
            }
        }
        return -1;
    }

    /*
     * TIPS & TRICKS
     *  - Unweighted shortest path => BFS; weighted non-negative => Dijkstra; with a good
     *    admissible heuristic => A*.
     *  - Check start/end blocked FIRST. Count cells vs edges carefully (here: cells).
     *  - Level-by-level BFS: `for (size = q.size(); size > 0; size--)` and steps++ after each level.
     *  - Related: 542 01 Matrix (multi-source BFS), 994 Rotting Oranges, 773 Sliding Puzzle, 127 Word
     *    Ladder, 752 Open the Lock, 1293 Shortest Path with Obstacles Elimination, 2812.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{0, 1}, {1, 0}}, {{0, 0, 0}, {1, 1, 0}, {1, 1, 0}}, {{1, 0, 0}, {1, 1, 0}, {1, 1, 0}}, {{0}}, {{1}},
            {{0, 0}, {0, 1}}, {{0, 1, 0, 0}, {0, 1, 0, 1}, {0, 0, 0, 1}, {1, 1, 0, 0}}, {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}
        };
        int[] e = {2, 4, -1, 1, -1, -1, 5, 4};
        for (int i = 0; i < t.length; i++) {
            ck("bfsVisited", e[i], bfsVisited(t[i]));
            ck("bfsInPlace", e[i], bfsInPlace(t[i]));
            ck("aStar", e[i], aStar(t[i]));
        }
        System.out.println("LC 1091: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
