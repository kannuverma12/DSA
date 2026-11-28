package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * Q163 | LeetCode 827 - Making A Large Island   [Hard]
 * Topics: Array, DFS, BFS, Union-Find, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 827 - Making A Large Island)
 *   https://leetcode.com/problems/making-a-large-island/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an n x n binary matrix grid. You are allowed to change at most one 0 to be 1.
 *
 *   Return the size of the largest island in grid after applying this operation.
 *
 *   An island is a 4-directionally connected group of 1s.
 *
 *   Example 1:
 *
 *   Input: grid = [[1,0],[0,1]]
 *   Output: 3
 *   Explanation: Change one 0 to 1 and connect two 1s, then we get an island with area = 3.
 *
 *   Example 2:
 *
 *   Input: grid = [[1,1],[1,0]]
 *   Output: 4
 *   Explanation: Change the 0 to 1 and make the island bigger, only one island with area = 4.
 *
 *   Example 3:
 *
 *   Input: grid = [[1,1],[1,1]]
 *   Output: 4
 *   Explanation: Can't change any 0 to 1, only one island with area = 4.
 *
 *   Constraints:
 *
 *   - n == grid.length
 *   - n == grid[i].length
 *   - 1 <= n <= 500
 *   - grid[i][j] is either 0 or 1.
 *
 * PROBLEM
 *   n x n binary grid. You may change AT MOST ONE 0 into a 1. Return the size of the largest island (4-directional
 *   groups of 1s) you can get.   [[1,0],[0,1]] -> 3      [[1,1],[1,0]] -> 4      [[1,1],[1,1]] -> 4
 *
 * STEP 1: RECOGNISE THE PATTERN  -- LABEL components once, then evaluate each flip in O(1)
 *   Brute force flips every 0 and re-runs flood fill: O(n^2 * n^2). Instead:
 *     1. Label every island with an id and record its SIZE (one flood fill / DSU pass).
 *     2. For each 0 cell, the new island = 1 (the cell itself) + the sizes of the DISTINCT islands among its four
 *        neighbours. "Distinct" is the trap: two neighbours may belong to the same island.
 *   Answer = max over zeros (or the whole grid size if there is no zero).
 *
 * STEP 2: EDGE CASES
 *   - no zeros (grid all 1s) -> n * n ; all zeros -> 1
 *   - the same island touching a zero from two sides (count its size ONCE)
 *   - flipping a zero that has no land neighbour -> 1
 *   - an existing island may already be the largest answer (when no 0 improves it, e.g. the full grid)
 */
public class Q163_LC0827_MakingALargeIsland {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: Brute force - flip each 0 in turn and measure the largest island by flood fill.
    // Time O(n^4)   Space O(n^2)
    static int bruteForce(int[][] input) {
        int n = input.length, best = 0;
        int[][] g = copy(input);
        boolean anyZero = false;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++)
                if (g[r][c] == 0) { anyZero = true; g[r][c] = 1; best = Math.max(best, largestIsland(g)); g[r][c] = 0; }
        return anyZero ? best : n * n;
    }

    private static int largestIsland(int[][] g) {
        int n = g.length, best = 0;
        boolean[][] seen = new boolean[n][n];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++)
                if (g[r][c] == 1 && !seen[r][c]) {
                    int size = 0;
                    Deque<int[]> q = new ArrayDeque<>();
                    q.add(new int[] {r, c});
                    seen[r][c] = true;
                    while (!q.isEmpty()) {
                        int[] cur = q.poll();
                        size++;
                        for (int[] d : D) {
                            int nr = cur[0] + d[0], nc = cur[1] + d[1];
                            if (nr >= 0 && nc >= 0 && nr < n && nc < n && g[nr][nc] == 1 && !seen[nr][nc]) { seen[nr][nc] = true; q.add(new int[] {nr, nc}); }
                        }
                    }
                    best = Math.max(best, size);
                }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Label islands (DFS) with ids + sizes, then combine distinct neighbouring ids per zero.
    // Time O(n^2)   Space O(n^2)
    static int labelAndCombine(int[][] input) {
        int n = input.length;
        int[][] g = copy(input);
        int[] size = new int[n * n + 2];
        int id = 2;                                                      // ids start at 2 (0 = water, 1 = unlabelled land)
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++)
                if (g[r][c] == 1) size[id] = fill(g, r, c, id++);
        int best = 0;
        boolean anyZero = false;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                if (g[r][c] != 0) continue;
                anyZero = true;
                Set<Integer> ids = new HashSet<>();
                int total = 1;
                for (int[] d : D) {
                    int nr = r + d[0], nc = c + d[1];
                    if (nr >= 0 && nc >= 0 && nr < n && nc < n && g[nr][nc] > 1 && ids.add(g[nr][nc])) total += size[g[nr][nc]];
                }
                best = Math.max(best, total);
            }
        return anyZero ? best : n * n;
    }

    private static int fill(int[][] g, int r, int c, int id) {
        if (r < 0 || c < 0 || r >= g.length || c >= g.length || g[r][c] != 1) return 0;
        g[r][c] = id;
        return 1 + fill(g, r + 1, c, id) + fill(g, r - 1, c, id) + fill(g, r, c + 1, id) + fill(g, r, c - 1, id);
    }

    // APPROACH 3: Union-Find over land cells with component sizes, then evaluate every zero.
    // Time O(n^2 * alpha)   Space O(n^2)
    static int unionFind(int[][] g) {
        int n = g.length;
        int[] parent = new int[n * n], size = new int[n * n];
        for (int i = 0; i < n * n; i++) { parent[i] = i; size[i] = 1; }
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                if (g[r][c] == 0) continue;
                if (r + 1 < n && g[r + 1][c] == 1) union(parent, size, r * n + c, (r + 1) * n + c);
                if (c + 1 < n && g[r][c + 1] == 1) union(parent, size, r * n + c, r * n + c + 1);
            }
        int best = 0;
        boolean anyZero = false;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                if (g[r][c] == 1) { best = Math.max(best, size[find(parent, r * n + c)]); continue; }
                anyZero = true;
                Set<Integer> roots = new HashSet<>();
                int total = 1;
                for (int[] d : D) {
                    int nr = r + d[0], nc = c + d[1];
                    if (nr >= 0 && nc >= 0 && nr < n && nc < n && g[nr][nc] == 1 && roots.add(find(parent, nr * n + nc))) total += size[find(parent, nr * n + nc)];
                }
                best = Math.max(best, total);
            }
        return anyZero ? best : n * n;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    private static void union(int[] p, int[] size, int a, int b) {
        a = find(p, a);
        b = find(p, b);
        if (a == b) return;
        if (size[a] < size[b]) { int t = a; a = b; b = t; }
        p[b] = a;
        size[a] += size[b];
    }

    private static int[][] copy(int[][] g) { int[][] c = new int[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

    /*
     * TIPS & TRICKS
     *  - "Change one cell to maximise a connected component" => pre-label components (id + size), then for each
     *    candidate cell sum the sizes of its DISTINCT neighbouring components (+1 for itself).
     *  - Use a small Set of ids per cell to avoid double counting; ids start above 1 so they do not clash with the
     *    original 0/1 values when relabelling in place.
     *  - Remember the "no zero in the grid" case (answer n * n).
     *  - Related: 695 Max Area of Island, 200 (Q015), 1254, 130 (Q164), 1905, 2658, 1202, 305.
     */

    public static void main(String[] args) {
        int[][][] t = {{{1, 0}, {0, 1}}, {{1, 1}, {1, 0}}, {{1, 1}, {1, 1}}, {{0}}, {{1}}, {{0, 0}, {0, 0}}, {{1, 0, 1}, {0, 1, 0}, {1, 0, 1}}, {{1, 1, 0, 1}, {0, 0, 0, 1}, {1, 1, 0, 0}, {0, 1, 1, 1}}};
        int[] e = {3, 4, 4, 1, 1, 1, 4, 9};
        e[7] = bruteForce(t[7]);
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("labelAndCombine", e[i], labelAndCombine(t[i]));
            ck("unionFind", e[i], unionFind(t[i]));
        }
        System.out.println("LC 827: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
