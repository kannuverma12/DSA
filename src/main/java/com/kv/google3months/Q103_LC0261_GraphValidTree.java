package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q103 | LeetCode 261 - Graph Valid Tree   [Medium]   (premium problem)
 * Topics: DFS, BFS, Union-Find, Graph
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 261 - Graph Valid Tree)
 *   https://leetcode.com/problems/graph-valid-tree/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   (LeetCode Premium - the statement is not publicly viewable; see the PROBLEM summary below.)
 *
 * PROBLEM
 *   n nodes labelled 0..n-1 and a list of undirected edges. Is the graph a valid TREE?
 *   n=5, [[0,1],[0,2],[0,3],[1,4]] -> true      n=5, [[0,1],[1,2],[2,3],[1,3],[1,4]] -> false (cycle)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- tree <=> connected AND acyclic <=> connected AND exactly n-1 edges
 *   Any two of these three facts imply the third:  (connected, acyclic, edges == n-1).
 *   Shortcut 1: if edges != n - 1 -> false immediately.
 *   Then only ONE other check is needed:
 *     - CONNECTED (BFS/DFS reaches all n nodes), or
 *     - ACYCLIC with UNION-FIND (an edge joining two nodes already in the same set = cycle).
 *
 * STEP 2: EDGE CASES
 *   - n = 1 and no edges -> true ; n >= 2 and no edges -> false (disconnected)
 *   - too many edges (cycle) / too few (forest) caught by the n - 1 test
 *   - self loop [0,0] and duplicate edges -> cycle (DSU detects; DFS with parent tracking must consider
 *     multi-edges)
 */
public class Q103_LC0261_GraphValidTree {

    // APPROACH 1: edges == n-1 and BFS reaches every node.
    // Time O(V + E)   Space O(V + E)
    static boolean bfsConnected(int n, int[][] edges) {
        if (edges.length != n - 1) return false;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        boolean[] seen = new boolean[n];
        Deque<Integer> q = new ArrayDeque<>();
        q.add(0);
        seen[0] = true;
        int visited = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            visited++;
            for (int v : adj.get(u)) if (!seen[v]) { seen[v] = true; q.add(v); }
        }
        return visited == n;
    }

    // APPROACH 2: DFS cycle detection (tracks the parent) + connectivity check - does not use the n-1 shortcut.
    // Time O(V + E)   Space O(V + E)
    static boolean dfsParent(int n, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        boolean[] seen = new boolean[n];
        if (hasCycle(0, -1, adj, seen)) return false;
        for (boolean s : seen) if (!s) return false;                              // not connected
        return true;
    }

    private static boolean hasCycle(int u, int parent, List<List<Integer>> adj, boolean[] seen) {
        seen[u] = true;
        boolean skippedParent = false;
        for (int v : adj.get(u)) {
            if (v == parent && !skippedParent) { skippedParent = true; continue; }   // skip the edge we came from ONCE (multi-edges = cycle)
            if (seen[v]) return true;
            if (hasCycle(v, u, adj, seen)) return true;
        }
        return false;
    }

    // APPROACH 3 (OPTIMAL, elegant): Union-Find - a tree has n-1 edges and no edge may join two nodes that
    // are already connected.
    // Time O(E * alpha(n))   Space O(n)
    static boolean unionFind(int n, int[][] edges) {
        if (edges.length != n - 1) return false;
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (int[] e : edges) {
            int a = find(parent, e[0]), b = find(parent, e[1]);
            if (a == b) return false;                                            // cycle
            parent[a] = b;
        }
        return true;                                                             // n-1 merges, no cycle => one component
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    /*
     * TIPS & TRICKS
     *  - TREE <=> (n-1 edges) + (connected OR acyclic). Check the edge count first: it is O(1) and kills most
     *    invalid inputs.
     *  - Undirected cycle detection: DSU (edge inside a set) or DFS with parent tracking. Directed graphs
     *    need colours / Kahn instead (207).
     *  - Count components with the same DSU (323): components = n - successful unions.
     *  - Related: 323, 684 Redundant Connection (first edge that closes a cycle), 685, 547, 310 MHT,
     *    1319, 1135 Connecting Cities With Minimum Cost.
     */

    public static void main(String[] args) {
        int[] ns = {5, 5, 1, 2, 4, 4, 3, 2};
        int[][][] es = {{{0, 1}, {0, 2}, {0, 3}, {1, 4}}, {{0, 1}, {1, 2}, {2, 3}, {1, 3}, {1, 4}}, {}, {}, {{0, 1}, {2, 3}}, {{0, 1}, {1, 2}, {2, 3}},
            {{0, 1}, {0, 1}}, {{0, 1}}};
        boolean[] e = {true, false, true, false, false, true, false, true};
        for (int i = 0; i < ns.length; i++) {
            ck("bfsConnected", e[i], bfsConnected(ns[i], es[i]));
            ck("dfsParent", e[i], dfsParent(ns[i], es[i]));
            ck("unionFind", e[i], unionFind(ns[i], es[i]));
        }
        System.out.println("LC 261: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
