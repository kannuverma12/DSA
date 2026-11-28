package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q070 | LeetCode 778 - Swim in Rising Water   [Hard]
 * Topics: Array, Binary Search, DFS, BFS, Union-Find, Heap, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 778 - Swim in Rising Water)
 *   https://leetcode.com/problems/swim-in-rising-water/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an n x n integer matrix grid where each value grid[i][j] represents the elevation at that point (i, j).
 *
 *   It starts raining, and water gradually rises over time. At time t, the water level is t, meaning any cell with
 *   elevation less than equal to t is submerged or reachable.
 *
 *   You can swim from a square to another 4-directionally adjacent square if and only if the elevation of both squares
 *   individually are at most t. You can swim infinite distances in zero time. Of course, you must stay within the
 *   boundaries of the grid during your swim.
 *
 *   Return the minimum time until you can reach the bottom right square (n - 1, n - 1) if you start at the top left square
 *   (0, 0).
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[0,2],[1,3]]
 *   Output: 3
 *   Explanation:
 *   At time 0, you are in grid location (0, 0).
 *   You cannot go anywhere else because 4-directionally adjacent neighbors have a higher elevation than t = 0.
 *   You cannot reach point (1, 1) until time 3.
 *   When the depth of water is 3, we can swim anywhere inside the grid.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: grid = [[0,1,2,3,4],[24,23,22,21,5],[12,13,14,15,16],[11,17,18,19,20],[10,9,8,7,6]]
 *   Output: 16
 *   Explanation: The final route is shown.
 *   We need to wait until time 16 so that (0, 0) and (4, 4) are connected.
 *
 *   Constraints:
 *
 *   - n == grid.length
 *   - n == grid[i].length
 *   - 1 <= n <= 50
 *   - 0 <= grid[i][j] < n^2
 *   - Each value grid[i][j] is unique.
 *
 * PROBLEM
 *   grid[r][c] = elevation (a permutation of 0..n^2-1). At time t the water depth is t; you may stand
 *   on a cell only if its elevation <= t. Start (0,0), reach (n-1,n-1), moving 4-directionally.
 *   Return the least time t. = the path whose MAXIMUM cell value is minimal ("minimise the bottleneck").
 *
 * STEP 1: RECOGNISE THE PATTERN  -- MINIMISE THE MAXIMUM ALONG A PATH
 *   Same family as Q028 (2812), Q082 (1631). Four equivalent engines:
 *     (a) BINARY SEARCH on t + BFS/DFS reachability using only cells <= t
 *     (b) DIJKSTRA with min-heap where the "distance" = max elevation seen on the path
 *     (c) UNION-FIND: add cells in increasing elevation; the first time start and end connect, the
 *         current elevation is the answer
 *   The value range being a permutation makes (c) trivially easy (position lookup by elevation).
 *
 * STEP 2: EDGE CASES
 *   - 1x1 -> grid[0][0] ; the answer is at least max(grid[0][0], grid[n-1][n-1])
 *   - start has a high elevation (you have to wait at time 0 until t >= grid[0][0])
 *   - detours around a tall cell are better than going straight through it
 */
public class Q070_LC0778_SwimInRisingWater {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: Binary search on the time + BFS feasibility.
    // Time O(n^2 log n)   Space O(n^2)
    static int binarySearchBfs(int[][] g) {
        int n = g.length;
        int lo = Math.max(g[0][0], g[n - 1][n - 1]), hi = n * n - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (reachable(g, mid)) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    private static boolean reachable(int[][] g, int t) {
        int n = g.length;
        if (g[0][0] > t) return false;
        boolean[][] seen = new boolean[n][n];
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[] {0, 0});
        seen[0][0] = true;
        while (!q.isEmpty()) {
            int[] c = q.poll();
            if (c[0] == n - 1 && c[1] == n - 1) return true;
            for (int[] d : D) {
                int r = c[0] + d[0], cc = c[1] + d[1];
                if (r >= 0 && cc >= 0 && r < n && cc < n && !seen[r][cc] && g[r][cc] <= t) { seen[r][cc] = true; q.add(new int[] {r, cc}); }
            }
        }
        return false;
    }

    // APPROACH 2 (OPTIMAL-ish, most general): Dijkstra / "best-first search" on max-so-far.
    // Time O(n^2 log n)   Space O(n^2)
    static int dijkstra(int[][] g) {
        int n = g.length;
        boolean[][] seen = new boolean[n][n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);   // {time needed so far, r, c}
        pq.add(new int[] {g[0][0], 0, 0});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int t = cur[0], r = cur[1], c = cur[2];
            if (seen[r][c]) continue;
            seen[r][c] = true;
            if (r == n - 1 && c == n - 1) return t;
            for (int[] d : D) {
                int nr = r + d[0], nc = c + d[1];
                if (nr >= 0 && nc >= 0 && nr < n && nc < n && !seen[nr][nc]) pq.add(new int[] {Math.max(t, g[nr][nc]), nr, nc});
            }
        }
        return -1;
    }

    // APPROACH 3: Union-Find - "flood" cells in increasing elevation order and stop once start ~ end.
    // Time O(n^2 * alpha)   Space O(n^2)
    static int unionFind(int[][] g) {
        int n = g.length;
        int[] pos = new int[n * n];                                        // elevation -> flat index (permutation)
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) pos[g[r][c]] = r * n + c;
        int[] parent = new int[n * n];
        for (int i = 0; i < parent.length; i++) parent[i] = i;
        boolean[] open = new boolean[n * n];
        for (int t = 0; t < n * n; t++) {
            int idx = pos[t], r = idx / n, c = idx % n;
            open[idx] = true;
            for (int[] d : D) {
                int nr = r + d[0], nc = c + d[1];
                if (nr >= 0 && nc >= 0 && nr < n && nc < n && open[nr * n + nc]) parent[find(parent, idx)] = find(parent, nr * n + nc);
            }
            if (open[0] && open[n * n - 1] && find(parent, 0) == find(parent, n * n - 1)) return t;
        }
        return -1;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    /*
     * TIPS & TRICKS
     *  - "Minimise the maximum edge/cell on a path" => binary search + reachability, OR Dijkstra with
     *    max() instead of +, OR Kruskal-style union-find over increasing weights.
     *  - Dijkstra relaxation rule changes with the cost algebra: sum -> `d + w`; bottleneck -> `max(d, w)`;
     *    probability -> multiply (1514).
     *  - Related: 1631 Path With Minimum Effort, 2812, 1102 Path With Maximum Minimum Value, 1970, 787, 743.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{0, 2}, {1, 3}}, {{0, 1, 2, 3, 4}, {24, 23, 22, 21, 5}, {12, 13, 14, 15, 16}, {11, 17, 18, 19, 20}, {10, 9, 8, 7, 6}},
            {{0}}, {{3, 2}, {0, 1}}, {{0, 1, 2}, {5, 4, 3}, {6, 7, 8}}, {{7, 2, 3}, {4, 5, 0}, {6, 1, 8}}
        };
        int[] e = {3, 16, 0, 3, 8, 8};
        for (int i = 0; i < t.length; i++) {
            ck("binarySearchBfs", e[i], binarySearchBfs(t[i]));
            ck("dijkstra", e[i], dijkstra(t[i]));
            ck("unionFind", e[i], unionFind(t[i]));
        }
        System.out.println("LC 778: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
