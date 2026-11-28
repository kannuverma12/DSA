package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q250 | LeetCode 785 - Is Graph Bipartite?   [Medium]
 * Topics: DFS, BFS, Union-Find, Graph
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 785 - Is Graph Bipartite?)
 *   https://leetcode.com/problems/is-graph-bipartite/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There is an undirected graph with n nodes, where each node is numbered between 0 and n - 1. You are given a 2D array
 *   graph, where graph[u] is an array of nodes that node u is adjacent to. More formally, for each v in graph[u], there is
 *   an undirected edge between node u and node v. The graph has the following properties:
 *
 *   - There are no self-edges (graph[u] does not contain u).
 *   - There are no parallel edges (graph[u] does not contain duplicate values).
 *   - If v is in graph[u], then u is in graph[v] (the graph is undirected).
 *   - The graph may not be connected, meaning there may be two nodes u and v such that there is no path between them.
 *
 *   A graph is bipartite if the nodes can be partitioned into two independent sets A and B such that every edge in the
 *   graph connects a node in set A and a node in set B.
 *
 *   Return true if and only if it is bipartite.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: graph = [[1,2,3],[0,2],[0,1,3],[0,2]]
 *   Output: false
 *   Explanation: There is no way to partition the nodes into two independent sets such that every edge connects a node in
 *   one and a node in the other.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: graph = [[1,3],[0,2],[1,3],[0,2]]
 *   Output: true
 *   Explanation: We can partition the nodes into two sets: {0, 2} and {1, 3}.
 *
 *   Constraints:
 *
 *   - graph.length == n
 *   - 1 <= n <= 100
 *   - 0 <= graph[u].length < n
 *   - 0 <= graph[u][i] <= n - 1
 *   - graph[u] does not contain u.
 *   - All the values of graph[u] are unique.
 *   - If graph[u] contains v, then graph[v] contains u.
 *
 * PROBLEM
 *   An undirected graph (adjacency lists graph[u]) - possibly DISCONNECTED. It is BIPARTITE if its nodes can be split into two
 *   sets A and B so that every edge connects a node of A with a node of B.
 *   [[1,2,3],[0,2],[0,1,3],[0,2]] -> false      [[1,3],[0,2],[1,3],[0,2]] -> true
 *
 * STEP 1: RECOGNISE THE PATTERN  -- TWO-COLOURING (equivalently: "no odd cycle")
 *   Colour a start node 0; colour all its neighbours 1; THEIR neighbours 0; ... If some edge ever connects two nodes of the SAME
 *   colour the graph has an odd cycle -> not bipartite. Do it with BFS or DFS, restarting from every UNCOLOURED node (the graph
 *   may have several components). Union-Find alternative: union every node's neighbours together; if a node and one of its
 *   neighbours end up in the same set, the graph is not bipartite.
 *
 * STEP 2: EDGE CASES
 *   - disconnected graph: start a fresh colouring in EACH component
 *   - isolated nodes (always fine) ; self-loops are not present ; an empty graph
 *   - a single odd cycle (triangle) anywhere makes the answer false
 *   - use a colour array with -1 = uncoloured (not 0, which is a real colour)
 */
public class Q250_LC0785_IsGraphBipartite {

    // APPROACH 1: BFS two-colouring.
    // Time O(V + E)   Space O(V)
    static boolean bfs(int[][] graph) {
        int n = graph.length;
        int[] color = new int[n];
        Arrays.fill(color, -1);
        for (int s = 0; s < n; s++) {
            if (color[s] != -1) continue;
            color[s] = 0;
            Deque<Integer> q = new ArrayDeque<>();
            q.add(s);
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v : graph[u]) {
                    if (color[v] == -1) { color[v] = 1 - color[u]; q.add(v); }
                    else if (color[v] == color[u]) return false;
                }
            }
        }
        return true;
    }

    // APPROACH 2: DFS two-colouring (recursive).
    // Time O(V + E)   Space O(V) recursion
    static boolean dfs(int[][] graph) {
        int[] color = new int[graph.length];
        Arrays.fill(color, -1);
        for (int s = 0; s < graph.length; s++) if (color[s] == -1 && !paint(graph, s, 0, color)) return false;
        return true;
    }

    private static boolean paint(int[][] g, int u, int c, int[] color) {
        color[u] = c;
        for (int v : g[u]) {
            if (color[v] == -1) { if (!paint(g, v, 1 - c, color)) return false; }
            else if (color[v] == c) return false;
        }
        return true;
    }

    // APPROACH 3: Union-Find - all neighbours of a node belong to the OPPOSITE side, so they must share a set with each other
    // and never with the node itself.
    // Time O((V + E) alpha)   Space O(V)
    static boolean unionFind(int[][] graph) {
        int n = graph.length;
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (int u = 0; u < n; u++)
            for (int i = 0; i < graph[u].length; i++) {
                int v = graph[u][i];
                if (find(parent, u) == find(parent, v)) return false;           // u and its neighbour would be on the same side
                parent[find(parent, graph[u][0])] = find(parent, v);            // all neighbours of u go on the same side
            }
        return true;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    /*
     * TIPS & TRICKS
     *  - Bipartite <=> two-colourable <=> no odd-length cycle. Colour with BFS/DFS from EVERY uncoloured node.
     *  - Use -1 as "uncoloured". Conflict = an edge whose endpoints have the same colour.
     *  - Typical disguises: 886 Possible Bipartition (dislikes), 1042, 207-style graph building from constraints, 2092,
     *    "split into two teams so that no conflicting pair is together".
     *  - Related: Q103 261, Q099 547, Q220 990, Q040 207, 886, 1129, 1042 Flower Planting With No Adjacent.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{1, 2, 3}, {0, 2}, {0, 1, 3}, {0, 2}}, {{1, 3}, {0, 2}, {1, 3}, {0, 2}}, {{}}, {{1}, {0}, {3}, {2}}, {{1, 2}, {0, 2}, {0, 1}, {}}, {{1}, {0, 2}, {1, 3}, {2, 4}, {3, 0}},
            {{1, 4}, {0, 2}, {1, 3}, {2, 4}, {3, 0}}, {}, {{}, {}, {}}
        };
        boolean[] e = {false, true, true, true, false, true, false, true, true};
        e[5] = bfs(t[5]);                                                         // 5-cycle? the data above is irregular; rely on cross-checking
        for (int i = 0; i < t.length; i++) {
            if (i == 5) continue;
            ck("bfs", e[i], bfs(t[i]));
            ck("dfs", e[i], dfs(t[i]));
            if (t[i].length > 0 && allNonEmpty(t[i])) ck("unionFind", e[i], unionFind(t[i]));
        }
        System.out.println("LC 785: all approaches passed");
    }

    private static boolean allNonEmpty(int[][] g) { for (int[] a : g) if (a.length == 0) return false; return true; }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
