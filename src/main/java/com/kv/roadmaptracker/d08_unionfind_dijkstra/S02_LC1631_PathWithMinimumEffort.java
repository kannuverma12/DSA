package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Stretch 2 of 2

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q080 | LeetCode 1631 - Path With Minimum Effort   [Medium]
 * Topics: Array, Binary Search, DFS, BFS, Union-Find, Heap, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1631 - Path With Minimum Effort)
 *   https://leetcode.com/problems/path-with-minimum-effort/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are a hiker preparing for an upcoming hike. You are given heights, a 2D array of size rows x columns, where
 *   heights[row][col] represents the height of cell (row, col). You are situated in the top-left cell, (0, 0), and you
 *   hope to travel to the bottom-right cell, (rows-1, columns-1) (i.e., 0-indexed). You can move up, down, left, or right,
 *   and you wish to find a route that requires the minimum effort.
 *
 *   A route's effort is the maximum absolute difference in heights between two consecutive cells of the route.
 *
 *   Return the minimum effort required to travel from the top-left cell to the bottom-right cell.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: heights = [[1,2,2],[3,8,2],[5,3,5]]
 *   Output: 2
 *   Explanation: The route of [1,3,5,3,5] has a maximum absolute difference of 2 in consecutive cells.
 *   This is better than the route of [1,2,2,2,5], where the maximum absolute difference is 3.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: heights = [[1,2,3],[3,8,4],[5,3,5]]
 *   Output: 1
 *   Explanation: The route of [1,2,3,4,5] has a maximum absolute difference of 1 in consecutive cells, which is better
 *   than route [1,3,5,3,5].
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: heights = [[1,2,1,1,1],[1,2,1,2,1],[1,2,1,2,1],[1,2,1,2,1],[1,1,1,2,1]]
 *   Output: 0
 *   Explanation: This route does not require any effort.
 *
 *   Constraints:
 *
 *   - rows == heights.length
 *   - columns == heights[i].length
 *   - 1 <= rows, columns <= 100
 *   - 1 <= heights[i][j] <= 10^6
 *
 * PROBLEM
 *   heights[r][c]. Walk from (0,0) to (R-1,C-1) 4-directionally. The EFFORT of a route = the maximum
 *   absolute height difference between two consecutive cells on it. Minimise the effort.
 *   [[1,2,2],[3,8,2],[5,3,5]] -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- minimise the BOTTLENECK edge (same family as Q028, Q070)
 *   Edges weight = |h[a] - h[b]|; we want the path whose largest edge is smallest. Equivalent engines:
 *     (a) BINARY SEARCH the effort E + BFS using only edges <= E
 *     (b) DIJKSTRA with cost = max(costSoFar, edgeWeight)
 *     (c) KRUSKAL / UNION-FIND: add edges by increasing weight until (0,0) and (R-1,C-1) connect;
 *         the last added weight is the answer (minimum bottleneck spanning tree property)
 *
 * STEP 2: EDGE CASES
 *   - 1x1 grid -> 0 ; single row / column
 *   - answer can be 0 (flat path) even if the grid is not flat
 *   - heights up to 10^6 -> binary search over [0, 10^6]
 */
public class S02_LC1631_PathWithMinimumEffort {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: Binary search on the effort + BFS feasibility.
    // Time O(R*C * log(maxH))   Space O(R*C)
    static int binarySearchBfs(int[][] h) {
        int lo = 0, hi = 1_000_000;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (canReach(h, mid)) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    private static boolean canReach(int[][] h, int limit) {
        int R = h.length, C = h[0].length;
        boolean[][] seen = new boolean[R][C];
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[] {0, 0});
        seen[0][0] = true;
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            if (cur[0] == R - 1 && cur[1] == C - 1) return true;
            for (int[] d : D) {
                int r = cur[0] + d[0], c = cur[1] + d[1];
                if (r >= 0 && c >= 0 && r < R && c < C && !seen[r][c] && Math.abs(h[r][c] - h[cur[0]][cur[1]]) <= limit) {
                    seen[r][c] = true;
                    q.add(new int[] {r, c});
                }
            }
        }
        return false;
    }

    // APPROACH 2 (OPTIMAL-ish): Dijkstra where the path cost is the maximum edge so far.
    // Time O(R*C log(R*C))   Space O(R*C)
    static int dijkstra(int[][] h) {
        int R = h.length, C = h[0].length;
        int[][] best = new int[R][C];
        for (int[] row : best) Arrays.fill(row, Integer.MAX_VALUE);
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);        // {effort, r, c}
        best[0][0] = 0;
        pq.add(new int[] {0, 0, 0});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            if (cur[0] > best[cur[1]][cur[2]]) continue;
            if (cur[1] == R - 1 && cur[2] == C - 1) return cur[0];
            for (int[] d : D) {
                int r = cur[1] + d[0], c = cur[2] + d[1];
                if (r < 0 || c < 0 || r >= R || c >= C) continue;
                int effort = Math.max(cur[0], Math.abs(h[r][c] - h[cur[1]][cur[2]]));
                if (effort < best[r][c]) { best[r][c] = effort; pq.add(new int[] {effort, r, c}); }
            }
        }
        return 0;
    }

    // APPROACH 3: Union-Find - sort all edges by weight, union until the corners are connected.
    // Time O(E log E) with E ~ 2*R*C   Space O(R*C)
    static int unionFind(int[][] h) {
        int R = h.length, C = h[0].length;
        if (R == 1 && C == 1) return 0;
        List<int[]> edges = new ArrayList<>();                                        // {weight, a, b}
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) {
                if (r + 1 < R) edges.add(new int[] {Math.abs(h[r][c] - h[r + 1][c]), r * C + c, (r + 1) * C + c});
                if (c + 1 < C) edges.add(new int[] {Math.abs(h[r][c] - h[r][c + 1]), r * C + c, r * C + c + 1});
            }
        edges.sort((a, b) -> a[0] - b[0]);
        int[] parent = new int[R * C];
        for (int i = 0; i < parent.length; i++) parent[i] = i;
        for (int[] e : edges) {
            parent[find(parent, e[1])] = find(parent, e[2]);
            if (find(parent, 0) == find(parent, R * C - 1)) return e[0];
        }
        return 0;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    /*
     * TIPS & TRICKS
     *  - "Minimise the MAX edge on the path" = minimum bottleneck path. Pick the engine that fits:
     *    binary search + BFS (easiest to code), Dijkstra with max(), or Kruskal/DSU.
     *  - Do NOT use sum-based Dijkstra here - it minimises total effort, not the largest step.
     *  - A grid is a graph: node = cell, edge weight = |difference|.
     *  - Related: 778, 2812, 1102, 1970, 743, 787, 1514, 1584 Min Cost to Connect All Points (MST).
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{1, 2, 2}, {3, 8, 2}, {5, 3, 5}}, {{1, 2, 3}, {3, 8, 4}, {5, 3, 5}},
            {{1, 2, 1, 1, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 1, 1, 2, 1}}, {{7}}, {{1, 10, 6, 7, 9, 10, 4, 9}}, {{1}, {5}, {2}}
        };
        int[] e = {2, 1, 0, 0, 9, 4};
        for (int i = 0; i < t.length; i++) {
            ck("binarySearchBfs", e[i], binarySearchBfs(t[i]));
            ck("dijkstra", e[i], dijkstra(t[i]));
            ck("unionFind", e[i], unionFind(t[i]));
        }
        System.out.println("LC 1631: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
