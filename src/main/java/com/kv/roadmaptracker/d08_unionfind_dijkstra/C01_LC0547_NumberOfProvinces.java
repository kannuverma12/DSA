package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Core 1 of 8

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q099 | LeetCode 547 - Number of Provinces   [Medium]
 * Topics: DFS, BFS, Union-Find, Graph
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 547 - Number of Provinces)
 *   https://leetcode.com/problems/number-of-provinces/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There are n cities. Some of them are connected, while some are not. If city a is connected directly with city b, and
 *   city b is connected directly with city c, then city a is connected indirectly with city c.
 *
 *   A province is a group of directly or indirectly connected cities and no other cities outside of the group.
 *
 *   You are given an n x n matrix isConnected where isConnected[i][j] = 1 if the i^th city and the j^th city are directly
 *   connected, and isConnected[i][j] = 0 otherwise.
 *
 *   Return the total number of provinces.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: isConnected = [[1,1,0],[1,1,0],[0,0,1]]
 *   Output: 2
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: isConnected = [[1,0,0],[0,1,0],[0,0,1]]
 *   Output: 3
 *
 *   Constraints:
 *
 *   - 1 <= n <= 200
 *   - n == isConnected.length
 *   - n == isConnected[i].length
 *   - isConnected[i][j] is 1 or 0.
 *   - isConnected[i][i] == 1
 *   - isConnected[i][j] == isConnected[j][i]
 *
 * PROBLEM
 *   isConnected[i][j] = 1 if cities i and j are directly connected. A province is a group of directly or
 *   indirectly connected cities. Return the number of provinces (connected components).
 *
 * STEP 1: RECOGNISE THE PATTERN  -- COUNT CONNECTED COMPONENTS
 *   The input is an ADJACENCY MATRIX (n x n). Count components with any of: DFS, BFS (each unvisited node
 *   starts a new component), or UNION-FIND (start with n components; every successful union merges two).
 *   Compare with Q015 (islands on a grid): same idea, but neighbours come from a matrix row, not 4 directions.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> 1 ; no edges (identity matrix) -> n ; fully connected -> 1
 *   - the matrix is symmetric with 1s on the diagonal (self connection is irrelevant)
 *   - deep recursion on a path graph (n up to 200 is OK; use iterative for larger)
 */
public class C01_LC0547_NumberOfProvinces {

    // APPROACH 1: DFS over the adjacency matrix.
    // Time O(n^2)   Space O(n)
    static int dfs(int[][] g) {
        int n = g.length, count = 0;
        boolean[] seen = new boolean[n];
        for (int i = 0; i < n; i++) if (!seen[i]) { count++; visit(g, i, seen); }
        return count;
    }

    private static void visit(int[][] g, int u, boolean[] seen) {
        seen[u] = true;
        for (int v = 0; v < g.length; v++) if (g[u][v] == 1 && !seen[v]) visit(g, v, seen);
    }

    // APPROACH 2: BFS (no recursion).
    // Time O(n^2)   Space O(n)
    static int bfs(int[][] g) {
        int n = g.length, count = 0;
        boolean[] seen = new boolean[n];
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (seen[i]) continue;
            count++;
            seen[i] = true;
            q.add(i);
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v = 0; v < n; v++) if (g[u][v] == 1 && !seen[v]) { seen[v] = true; q.add(v); }
            }
        }
        return count;
    }

    // APPROACH 3: Union-Find with path compression + union by size. Components = n - successful unions.
    // Time O(n^2 * alpha(n))   Space O(n)
    static int unionFind(int[][] g) {
        int n = g.length, components = n;
        int[] parent = new int[n], size = new int[n];
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                if (g[i][j] == 1) {
                    int a = find(parent, i), b = find(parent, j);
                    if (a == b) continue;
                    if (size[a] < size[b]) { int t = a; a = b; b = t; }
                    parent[b] = a;
                    size[a] += size[b];
                    components--;
                }
        return components;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    /*
     * TIPS & TRICKS
     *  - "Number of groups / components" => DFS/BFS with a visited array, or DSU with a counter.
     *  - DSU counting: start at n, decrement on every union that actually merges two different roots.
     *  - Adjacency MATRIX -> O(n^2) scan; adjacency LIST (edges given) -> O(V + E).
     *  - DSU wins when edges ARRIVE ONLINE or you need dynamic connectivity queries.
     *  - Related: 200, 323 Connected Components in Undirected Graph, 261 Graph Valid Tree, 684/685,
     *    721, 990, 1319 Number of Operations to Make Network Connected, 1101, 305.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{1, 1, 0}, {1, 1, 0}, {0, 0, 1}}, {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}, {{1}}, {{1, 1}, {1, 1}},
            {{1, 0, 0, 1}, {0, 1, 1, 0}, {0, 1, 1, 1}, {1, 0, 1, 1}}, {{1, 1, 0, 0}, {1, 1, 0, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}}, {{1, 0, 1}, {0, 1, 0}, {1, 0, 1}}
        };
        int[] e = {2, 3, 1, 1, 1, 2, 2};
        for (int i = 0; i < t.length; i++) {
            ck("dfs", e[i], dfs(t[i]));
            ck("bfs", e[i], bfs(t[i]));
            ck("unionFind", e[i], unionFind(t[i]));
        }
        System.out.println("LC 547: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
