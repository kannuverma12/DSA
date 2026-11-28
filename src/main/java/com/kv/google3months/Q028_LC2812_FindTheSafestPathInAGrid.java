package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.ArrayList;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q028 | LeetCode 2812 - Find the Safest Path in a Grid   [Medium]
 * Topics: Array, Binary Search, BFS, Union-Find, Heap, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2812 - Find the Safest Path in a Grid)
 *   https://leetcode.com/problems/find-the-safest-path-in-a-grid/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 0-indexed 2D matrix grid of size n x n, where (r, c) represents:
 *
 *   - A cell containing a thief if grid[r][c] = 1
 *   - An empty cell if grid[r][c] = 0
 *
 *   You are initially positioned at cell (0, 0). In one move, you can move to any adjacent cell in the grid, including
 *   cells containing thieves.
 *
 *   The safeness factor of a path on the grid is defined as the minimum manhattan distance from any cell in the path to
 *   any thief in the grid.
 *
 *   Return the maximum safeness factor of all paths leading to cell (n - 1, n - 1).
 *
 *   An adjacent cell of cell (r, c), is one of the cells (r, c + 1), (r, c - 1), (r + 1, c) and (r - 1, c) if it exists.
 *
 *   The Manhattan distance between two cells (a, b) and (x, y) is equal to |a - x| + |b - y|, where |val| denotes the
 *   absolute value of val.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[1,0,0],[0,0,0],[0,0,1]]
 *   Output: 0
 *   Explanation: All paths from (0, 0) to (n - 1, n - 1) go through the thieves in cells (0, 0) and (n - 1, n - 1).
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[0,0,1],[0,0,0],[0,0,0]]
 *   Output: 2
 *   Explanation: The path depicted in the picture above has a safeness factor of 2 since:
 *   - The closest cell of the path to the thief at cell (0, 2) is cell (0, 0). The distance between them is | 0 - 0 | + |
 *     0 - 2 | = 2.
 *   It can be shown that there are no other paths with a higher safeness factor.
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[0,0,0,1],[0,0,0,0],[0,0,0,0],[1,0,0,0]]
 *   Output: 2
 *   Explanation: The path depicted in the picture above has a safeness factor of 2 since:
 *   - The closest cell of the path to the thief at cell (0, 3) is cell (1, 2). The distance between them is | 0 - 1 | + |
 *     3 - 2 | = 2.
 *   - The closest cell of the path to the thief at cell (3, 0) is cell (3, 2). The distance between them is | 3 - 3 | + |
 *     0 - 2 | = 2.
 *   It can be shown that there are no other paths with a higher safeness factor.
 *
 *   Constraints:
 *
 *   - 1 <= grid.length == n <= 400
 *   - grid[i].length == n
 *   - grid[i][j] is either 0 or 1.
 *   - There is at least one thief in the grid.
 *
 * PROBLEM
 *   n x n grid, grid[r][c] = 1 is a thief. Safeness of a cell = Manhattan distance to the nearest
 *   thief. Safeness of a PATH = min safeness among its cells. Move 4-directionally from (0,0) to
 *   (n-1,n-1); return the maximum possible path safeness.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- two classic stages
 *   Stage A: dist[r][c] = distance to nearest thief for ALL cells = MULTI-SOURCE BFS (push every
 *            thief first at distance 0).
 *   Stage B: "maximise the minimum along a path" (bottleneck path). Three equivalent tools:
 *            (1) BINARY SEARCH the answer s: can we reach the end using only cells with dist >= s?
 *            (2) Dijkstra with a MAX-heap on min-so-far
 *            (3) Union-Find: add cells in decreasing dist, stop when start and end connect.
 *
 * STEP 2: EDGE CASES
 *   - start or end is a thief -> 0
 *   - no thieves can't happen by constraints (>= 1 thief)
 *   - 1x1 grid with a thief -> 0
 *   - distances can reach 2(n-1)
 */
public class Q028_LC2812_FindTheSafestPathInAGrid {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // Stage A (naive): for each cell, scan all thieves.  Time O(n^4)  -- reference only.
    static int[][] distBrute(List<List<Integer>> g) {
        int n = g.size();
        List<int[]> thieves = new ArrayList<>();
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (g.get(r).get(c) == 1) thieves.add(new int[] {r, c});
        int[][] d = new int[n][n];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                int best = Integer.MAX_VALUE;
                for (int[] t : thieves) best = Math.min(best, Math.abs(r - t[0]) + Math.abs(c - t[1]));
                d[r][c] = best;
            }
        return d;
    }

    // Stage A (optimal): multi-source BFS.   Time O(n^2)   Space O(n^2)
    static int[][] distBfs(List<List<Integer>> g) {
        int n = g.size();
        int[][] d = new int[n][n];
        for (int[] row : d) Arrays.fill(row, -1);
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (g.get(r).get(c) == 1) { d[r][c] = 0; q.add(new int[] {r, c}); }
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            for (int[] dir : D) {
                int nr = cur[0] + dir[0], nc = cur[1] + dir[1];
                if (nr >= 0 && nc >= 0 && nr < n && nc < n && d[nr][nc] < 0) { d[nr][nc] = d[cur[0]][cur[1]] + 1; q.add(new int[] {nr, nc}); }
            }
        }
        return d;
    }

    // APPROACH 1: brute distances + binary search on s with BFS feasibility.
    // Time O(n^4 + n^2 log n)   Space O(n^2)
    static int bruteDistBinarySearch(List<List<Integer>> g) { return binarySearch(distBrute(g)); }

    // APPROACH 2: BFS distances + binary search on the answer with BFS reachability.
    // Time O(n^2 log n)   Space O(n^2)
    static int bfsBinarySearch(List<List<Integer>> g) { return binarySearch(distBfs(g)); }

    private static int binarySearch(int[][] d) {
        int n = d.length;
        int lo = 0, hi = Math.min(d[0][0], d[n - 1][n - 1]);
        while (lo < hi) {
            int mid = lo + (hi - lo + 1) / 2;                 // upper mid: we search for the LAST feasible s
            if (reachable(d, mid)) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    private static boolean reachable(int[][] d, int s) {
        int n = d.length;
        if (d[0][0] < s) return false;
        boolean[][] seen = new boolean[n][n];
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[] {0, 0});
        seen[0][0] = true;
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            if (cur[0] == n - 1 && cur[1] == n - 1) return true;
            for (int[] dir : D) {
                int nr = cur[0] + dir[0], nc = cur[1] + dir[1];
                if (nr >= 0 && nc >= 0 && nr < n && nc < n && !seen[nr][nc] && d[nr][nc] >= s) { seen[nr][nc] = true; q.add(new int[] {nr, nc}); }
            }
        }
        return false;
    }

    // APPROACH 3 (OPTIMAL-ish): BFS distances + max-heap Dijkstra on the bottleneck value.
    // Time O(n^2 log n)   Space O(n^2)
    static int dijkstraMaxHeap(List<List<Integer>> g) {
        int[][] d = distBfs(g);
        int n = d.length;
        int[][] best = new int[n][n];
        for (int[] row : best) Arrays.fill(row, -1);
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> b[0] - a[0]);   // {safeness so far, r, c}
        best[0][0] = d[0][0];
        pq.add(new int[] {d[0][0], 0, 0});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            if (cur[0] < best[cur[1]][cur[2]]) continue;
            if (cur[1] == n - 1 && cur[2] == n - 1) return cur[0];
            for (int[] dir : D) {
                int nr = cur[1] + dir[0], nc = cur[2] + dir[1];
                if (nr < 0 || nc < 0 || nr >= n || nc >= n) continue;
                int s = Math.min(cur[0], d[nr][nc]);
                if (s > best[nr][nc]) { best[nr][nc] = s; pq.add(new int[] {s, nr, nc}); }
            }
        }
        return 0;
    }

    /*
     * TIPS & TRICKS
     *  - "distance to NEAREST X for every cell" => MULTI-SOURCE BFS (enqueue all sources at once).
     *  - "maximise the MIN edge/cell on a path" (bottleneck) => binary search + reachability,
     *    or Dijkstra variant where the relaxation is min() and the heap is a MAX-heap, or DSU.
     *  - Binary search for the LAST true: use upper mid  (lo + hi + 1) / 2  to avoid infinite loops.
     *  - Related: 1631 Path With Minimum Effort, 778 Swim in Rising Water, 1970, 994, 542, 1102.
     */

    private static List<List<Integer>> grid(int[][] a) {
        List<List<Integer>> g = new ArrayList<>();
        for (int[] row : a) { List<Integer> r = new ArrayList<>(); for (int x : row) r.add(x); g.add(r); }
        return g;
    }

    public static void main(String[] args) {
        int[][][] t = {
            {{1, 0, 0}, {0, 0, 0}, {0, 0, 1}}, {{0, 0, 1}, {0, 0, 0}, {0, 0, 0}},
            {{0, 0, 0, 1}, {0, 0, 0, 0}, {0, 0, 0, 0}, {1, 0, 0, 0}}, {{1}}, {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}
        };
        int[] e = {0, 2, 2, 0, 1};
        for (int i = 0; i < t.length; i++) {
            ck("bruteDist", e[i], bruteDistBinarySearch(grid(t[i])));
            ck("bfsBinary", e[i], bfsBinarySearch(grid(t[i])));
            ck("dijkstra", e[i], dijkstraMaxHeap(grid(t[i])));
        }
        System.out.println("LC 2812: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
