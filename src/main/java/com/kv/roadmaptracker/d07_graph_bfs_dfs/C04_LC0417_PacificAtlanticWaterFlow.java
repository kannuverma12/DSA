package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Core 4 of 9

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q066 | LeetCode 417 - Pacific Atlantic Water Flow   [Medium]
 * Topics: Array, DFS, BFS, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 417 - Pacific Atlantic Water Flow)
 *   https://leetcode.com/problems/pacific-atlantic-water-flow/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There is an m x n rectangular island that borders both the Pacific Ocean and Atlantic Ocean. The Pacific Ocean touches
 *   the island's left and top edges, and the Atlantic Ocean touches the island's right and bottom edges.
 *
 *   The island is partitioned into a grid of square cells. You are given an m x n integer matrix heights where
 *   heights[r][c] represents the height above sea level of the cell at coordinate (r, c).
 *
 *   The island receives a lot of rain, and the rain water can flow to neighboring cells directly north, south, east, and
 *   west if the neighboring cell's height is less than or equal to the current cell's height. Water can flow from any cell
 *   adjacent to an ocean into the ocean.
 *
 *   Return a 2D list of grid coordinates result where result[i] = [r_i, c_i] denotes that rain water can flow from cell
 *   (r_i, c_i) to both the Pacific and Atlantic oceans.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: heights = [[1,2,2,3,5],[3,2,3,4,4],[2,4,5,3,1],[6,7,1,4,5],[5,1,1,2,4]]
 *   Output: [[0,4],[1,3],[1,4],[2,2],[3,0],[3,1],[4,0]]
 *   Explanation: The following cells can flow to the Pacific and Atlantic oceans, as shown below:
 *   [0,4]: [0,4] -> Pacific Ocean
 *          [0,4] -> Atlantic Ocean
 *   [1,3]: [1,3] -> [0,3] -> Pacific Ocean
 *          [1,3] -> [1,4] -> Atlantic Ocean
 *   [1,4]: [1,4] -> [1,3] -> [0,3] -> Pacific Ocean
 *          [1,4] -> Atlantic Ocean
 *   [2,2]: [2,2] -> [1,2] -> [0,2] -> Pacific Ocean
 *          [2,2] -> [2,3] -> [2,4] -> Atlantic Ocean
 *   [3,0]: [3,0] -> Pacific Ocean
 *          [3,0] -> [4,0] -> Atlantic Ocean
 *   [3,1]: [3,1] -> [3,0] -> Pacific Ocean
 *          [3,1] -> [4,1] -> Atlantic Ocean
 *   [4,0]: [4,0] -> Pacific Ocean
 *          [4,0] -> Atlantic Ocean
 *   Note that there are other possible paths for these cells to flow to the Pacific and Atlantic oceans.
 *
 *   Example 2:
 *
 *   Input: heights = [[1]]
 *   Output: [[0,0]]
 *   Explanation: The water can flow from the only cell to the Pacific and Atlantic oceans.
 *
 *   Constraints:
 *
 *   - m == heights.length
 *   - n == heights[r].length
 *   - 1 <= m, n <= 200
 *   - 0 <= heights[r][c] <= 10^5
 *
 * PROBLEM
 *   heights[r][c]. Water flows from a cell to a 4-neighbour with height <= its own. The Pacific touches
 *   the top and left edges, the Atlantic the bottom and right edges. Return all cells from which water
 *   can reach BOTH oceans.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- REVERSE THE SEARCH (multi-source flood fill)
 *   Asking "from each cell, can water reach the ocean?" repeats work for every cell.
 *   Reverse it: start from the ocean border cells and climb UPHILL (to neighbours with height >= current).
 *   The set reachable from the Pacific border and the set reachable from the Atlantic border are computed
 *   ONCE each; the answer is their INTERSECTION. Total O(R*C).
 *
 * STEP 2: EDGE CASES
 *   - 1x1 grid -> the single cell touches both oceans
 *   - single row / column (every cell is on both borders' reach)
 *   - flat plateau (equal heights flow both ways)
 *   - corners: top-right and bottom-left touch both oceans
 *   - recursion depth on large grids -> BFS / iterative
 */
public class C04_LC0417_PacificAtlanticWaterFlow {

    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: Brute force - for every cell run a DFS DOWNHILL and see whether it reaches both oceans.
    // Time O((R*C)^2)   Space O(R*C)
    static List<List<Integer>> brute(int[][] h) {
        int R = h.length, C = h[0].length;
        List<List<Integer>> res = new ArrayList<>();
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) {
                boolean[] reach = new boolean[2];
                downhill(h, r, c, new boolean[R][C], reach);
                if (reach[0] && reach[1]) res.add(java.util.Arrays.asList(r, c));
            }
        return res;
    }

    private static void downhill(int[][] h, int r, int c, boolean[][] seen, boolean[] reach) {
        seen[r][c] = true;
        if (r == 0 || c == 0) reach[0] = true;
        if (r == h.length - 1 || c == h[0].length - 1) reach[1] = true;
        for (int[] d : DIRS) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nc >= 0 && nr < h.length && nc < h[0].length && !seen[nr][nc] && h[nr][nc] <= h[r][c])
                downhill(h, nr, nc, seen, reach);
        }
    }

    // APPROACH 2 (OPTIMAL): Reverse DFS from each ocean's border, intersect the visited sets.
    // Time O(R*C)   Space O(R*C)
    static List<List<Integer>> reverseDfs(int[][] h) {
        int R = h.length, C = h[0].length;
        boolean[][] pac = new boolean[R][C], atl = new boolean[R][C];
        for (int r = 0; r < R; r++) { climb(h, r, 0, pac); climb(h, r, C - 1, atl); }
        for (int c = 0; c < C; c++) { climb(h, 0, c, pac); climb(h, R - 1, c, atl); }
        return intersect(pac, atl);
    }

    private static void climb(int[][] h, int r, int c, boolean[][] seen) {
        if (seen[r][c]) return;
        seen[r][c] = true;
        for (int[] d : DIRS) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nc >= 0 && nr < h.length && nc < h[0].length && h[nr][nc] >= h[r][c]) climb(h, nr, nc, seen);
        }
    }

    // APPROACH 3: Reverse multi-source BFS (no recursion).
    // Time O(R*C)   Space O(R*C)
    static List<List<Integer>> reverseBfs(int[][] h) {
        int R = h.length, C = h[0].length;
        boolean[][] pac = new boolean[R][C], atl = new boolean[R][C];
        Deque<int[]> qp = new ArrayDeque<>(), qa = new ArrayDeque<>();
        for (int r = 0; r < R; r++) { qp.add(new int[] {r, 0}); pac[r][0] = true; qa.add(new int[] {r, C - 1}); atl[r][C - 1] = true; }
        for (int c = 0; c < C; c++) { qp.add(new int[] {0, c}); pac[0][c] = true; qa.add(new int[] {R - 1, c}); atl[R - 1][c] = true; }
        bfs(h, qp, pac);
        bfs(h, qa, atl);
        return intersect(pac, atl);
    }

    private static void bfs(int[][] h, Deque<int[]> q, boolean[][] seen) {
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            for (int[] d : DIRS) {
                int nr = cur[0] + d[0], nc = cur[1] + d[1];
                if (nr >= 0 && nc >= 0 && nr < h.length && nc < h[0].length && !seen[nr][nc] && h[nr][nc] >= h[cur[0]][cur[1]]) {
                    seen[nr][nc] = true;
                    q.add(new int[] {nr, nc});
                }
            }
        }
    }

    private static List<List<Integer>> intersect(boolean[][] a, boolean[][] b) {
        List<List<Integer>> res = new ArrayList<>();
        for (int r = 0; r < a.length; r++) for (int c = 0; c < a[0].length; c++) if (a[r][c] && b[r][c]) res.add(java.util.Arrays.asList(r, c));
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "Which cells can reach X?" => search BACKWARDS from X over reversed edges (here: uphill).
     *    This turns R*C searches into 2.
     *  - Multi-source: start from ALL border cells of an ocean at once.
     *  - Condition flips when reversing: downhill `<=` becomes uphill `>=`.
     *  - Related: 130 Surrounded Regions (flood from the border), 200, 1020 Number of Enclaves, 1254,
     *    542 01 Matrix, 994 Rotting Oranges, 1905, 827.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{1, 2, 2, 3, 5}, {3, 2, 3, 4, 4}, {2, 4, 5, 3, 1}, {6, 7, 1, 4, 5}, {5, 1, 1, 2, 4}}, {{1}}, {{1, 2, 3}}, {{3}, {2}, {1}}, {{2, 1}, {1, 2}}, {{1, 1}, {1, 1}}
        };
        for (int[][] g : t) {
            Set<List<Integer>> exp = new HashSet<>(brute(g));
            if (!exp.equals(new HashSet<>(reverseDfs(g)))) throw new AssertionError("reverseDfs");
            if (!exp.equals(new HashSet<>(reverseBfs(g)))) throw new AssertionError("reverseBfs");
        }
        Set<List<Integer>> known = new HashSet<>(reverseBfs(t[0]));
        if (known.size() != 7 || !known.contains(java.util.Arrays.asList(2, 2)) || !known.contains(java.util.Arrays.asList(0, 4))) throw new AssertionError("known answer");
        System.out.println("LC 417: all approaches passed");
    }
}
