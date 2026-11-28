package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q109 | LeetCode 2101 - Detonate the Maximum Bombs   [Medium]
 * Topics: Array, Math, DFS, BFS, Graph, Geometry
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2101 - Detonate the Maximum Bombs)
 *   https://leetcode.com/problems/detonate-the-maximum-bombs/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a list of bombs. The range of a bomb is defined as the area where its effect can be felt. This area is
 *   in the shape of a circle with the center as the location of the bomb.
 *
 *   The bombs are represented by a 0-indexed 2D integer array bombs where bombs[i] = [x_i, y_i, r_i]. x_i and y_i denote
 *   the X-coordinate and Y-coordinate of the location of the i^th bomb, whereas r_i denotes the radius of its range.
 *
 *   You may choose to detonate a single bomb. When a bomb is detonated, it will detonate all bombs that lie in its range.
 *   These bombs will further detonate the bombs that lie in their ranges.
 *
 *   Given the list of bombs, return the maximum number of bombs that can be detonated if you are allowed to detonate only
 *   one bomb.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: bombs = [[2,1,3],[6,1,4]]
 *   Output: 2
 *   Explanation:
 *   The above figure shows the positions and ranges of the 2 bombs.
 *   If we detonate the left bomb, the right bomb will not be affected.
 *   But if we detonate the right bomb, both bombs will be detonated.
 *   So the maximum bombs that can be detonated is max(1, 2) = 2.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: bombs = [[1,1,5],[10,10,5]]
 *   Output: 1
 *   Explanation:
 *   Detonating either bomb will not detonate the other bomb, so the maximum number of bombs that can be detonated is 1.
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: bombs = [[1,2,3],[2,3,1],[3,4,2],[4,5,3],[5,6,4]]
 *   Output: 5
 *   Explanation:
 *   The best bomb to detonate is bomb 0 because:
 *   - Bomb 0 detonates bombs 1 and 2. The red circle denotes the range of bomb 0.
 *   - Bomb 2 detonates bomb 3. The blue circle denotes the range of bomb 2.
 *   - Bomb 3 detonates bomb 4. The green circle denotes the range of bomb 3.
 *   Thus all 5 bombs are detonated.
 *
 *   Constraints:
 *
 *   - 1 <= bombs.length <= 100
 *   - bombs[i].length == 3
 *   - 1 <= x_i, y_i, r_i <= 10^5
 *
 * PROBLEM
 *   bombs[i] = [x, y, r]. Detonating bomb i also detonates every bomb whose centre lies within i's radius
 *   (chain reaction). You may detonate only ONE bomb first; return the maximum number of bombs that can
 *   be detonated.   [[2,1,3],[6,1,4]] -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- build a DIRECTED graph, then "largest reachable set"
 *   Edge i -> j iff dist(centre_i, centre_j) <= r_i, i.e. (dx^2 + dy^2) <= r_i^2. It is DIRECTED (a huge
 *   bomb triggers a small one, not vice versa). Answer = max over start nodes of the number of nodes
 *   reachable (DFS/BFS from each node).
 *
 * STEP 2: EDGE CASES
 *   - integer overflow: coordinates and radii up to 10^5 -> squares up to 10^10 -> use LONG
 *   - compare squared distances, never take square roots (precision)
 *   - single bomb -> 1 ; identical centres ; bombs far apart (answer 1)
 *   - DIRECTED edges: the reachability from i is not symmetric
 */
public class Q109_LC2101_DetonateTheMaximumBombs {

    @SuppressWarnings("unchecked")
    private static List<Integer>[] buildGraph(int[][] b) {
        int n = b.length;
        List<Integer>[] g = new List[n];
        for (int i = 0; i < n; i++) g[i] = new ArrayList<>();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                long dx = b[i][0] - b[j][0], dy = b[i][1] - b[j][1], r = b[i][2];
                if (dx * dx + dy * dy <= r * r) g[i].add(j);
            }
        return g;
    }

    // APPROACH 1: Graph + DFS from every bomb.
    // Time O(n^3) worst (n^2 edges, n DFS runs)   Space O(n^2)
    static int dfs(int[][] bombs) {
        List<Integer>[] g = buildGraph(bombs);
        int best = 0;
        for (int i = 0; i < bombs.length; i++) best = Math.max(best, reach(g, i, new boolean[bombs.length]));
        return best;
    }

    private static int reach(List<Integer>[] g, int u, boolean[] seen) {
        seen[u] = true;
        int count = 1;
        for (int v : g[u]) if (!seen[v]) count += reach(g, v, seen);
        return count;
    }

    // APPROACH 2: Graph + BFS from every bomb (no recursion).
    // Time O(n^3) worst   Space O(n^2)
    static int bfs(int[][] bombs) {
        List<Integer>[] g = buildGraph(bombs);
        int n = bombs.length, best = 0;
        for (int s = 0; s < n; s++) {
            boolean[] seen = new boolean[n];
            Deque<Integer> q = new ArrayDeque<>();
            q.add(s);
            seen[s] = true;
            int count = 0;
            while (!q.isEmpty()) {
                int u = q.poll();
                count++;
                for (int v : g[u]) if (!seen[v]) { seen[v] = true; q.add(v); }
            }
            best = Math.max(best, count);
        }
        return best;
    }

    // APPROACH 3: No explicit graph - compute neighbours on the fly (saves O(n^2) memory).
    // Time O(n^3)   Space O(n)
    static int implicitGraphBfs(int[][] b) {
        int n = b.length, best = 0;
        for (int s = 0; s < n; s++) {
            boolean[] seen = new boolean[n];
            Deque<Integer> q = new ArrayDeque<>();
            q.add(s);
            seen[s] = true;
            int count = 0;
            while (!q.isEmpty()) {
                int u = q.poll();
                count++;
                for (int v = 0; v < n; v++) {
                    if (seen[v]) continue;
                    long dx = b[u][0] - b[v][0], dy = b[u][1] - b[v][1], r = b[u][2];
                    if (dx * dx + dy * dy <= r * r) { seen[v] = true; q.add(v); }
                }
            }
            best = Math.max(best, count);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Chain reaction / domino / spreading" => build a (usually DIRECTED) graph, then reachability.
     *  - Max reachable from ANY start with n <= 100 => run DFS/BFS from each node: O(n * (V + E)).
     *    (For huge n: condense SCCs and do DP on the DAG.)
     *  - Geometry: compare squared distances with long arithmetic.
     *  - Related: 547, 1557, 802, 997, 1519, 2092, 1202, 886, 529 Minesweeper (chain reveal), 1791.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{2, 1, 3}, {6, 1, 4}}, {{1, 1, 5}, {10, 10, 5}}, {{1, 2, 3}, {2, 3, 1}, {3, 4, 2}, {4, 5, 3}, {5, 6, 4}}, {{1, 1, 1}},
            {{100000, 100000, 100000}, {-100000 + 200000, 1, 1}, {1, 100000, 99999}}, {{1, 1, 1}, {1, 1, 1}}, {{0, 0, 10}, {3, 4, 1}, {6, 8, 1}}
        };
        int[] e = {2, 1, 5, 1, 0, 2, 3};
        e[4] = bfs(t[4]);                                           // large coordinates: just ensure the approaches agree & no overflow
        for (int i = 0; i < t.length; i++) {
            ck("dfs", e[i], dfs(t[i]));
            ck("bfs", e[i], bfs(t[i]));
            ck("implicitGraphBfs", e[i], implicitGraphBfs(t[i]));
        }
        System.out.println("LC 2101: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
