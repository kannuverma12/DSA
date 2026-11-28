package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q200 | LeetCode 1192 - Critical Connections in a Network   [Hard]
 * Topics: DFS, Graph, Biconnected Component, Bridges (Tarjan)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1192 - Critical Connections in a Network)
 *   https://leetcode.com/problems/critical-connections-in-a-network/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There are n servers numbered from 0 to n - 1 connected by undirected server-to-server connections forming a network
 *   where connections[i] = [a_i, b_i] represents a connection between servers a_i and b_i. Any server can reach other
 *   servers directly or indirectly through the network.
 *
 *   A critical connection is a connection that, if removed, will make some servers unable to reach some other server.
 *
 *   Return all critical connections in the network in any order.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 4, connections = [[0,1],[1,2],[2,0],[1,3]]
 *   Output: [[1,3]]
 *   Explanation: [[3,1]] is also accepted.
 *
 *   Example 2:
 *
 *   Input: n = 2, connections = [[0,1]]
 *   Output: [[0,1]]
 *
 *   Constraints:
 *
 *   - 2 <= n <= 10^5
 *   - n - 1 <= connections.length <= 10^5
 *   - 0 <= a_i, b_i <= n - 1
 *   - a_i != b_i
 *   - There are no repeated connections.
 *
 * PROBLEM
 *   n servers (0..n-1) with undirected connections (the network is connected). A CRITICAL connection (a BRIDGE) is an
 *   edge whose removal disconnects the network. Return all critical connections.
 *   n=4, [[0,1],[1,2],[2,0],[1,3]] -> [[1,3]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- BRIDGE FINDING (Tarjan's low-link) in one DFS
 *   An edge (u, v) is a bridge iff it is NOT on any cycle. In a DFS tree compute for every node
 *       disc[u] = discovery time        low[u] = the smallest discovery time reachable from u's subtree using ONE back edge
 *   For a tree edge u -> v (v a child): after exploring v, if  low[v] > disc[u]  then v's subtree cannot reach u or any
 *   ancestor except through this edge => (u, v) is a bridge. Back edges (to already-visited nodes other than the parent)
 *   update low[u] = min(low[u], disc[v]).
 *
 * STEP 2: EDGE CASES
 *   - a tree (every edge is a bridge) ; one big cycle (no bridges) ; a single edge ; parallel edges (a duplicated edge is NOT
 *     a bridge - skip the parent edge by EDGE ID, not by vertex)
 *   - deep graphs (n up to 10^5) -> iterative DFS or run on a big-stack thread to avoid StackOverflowError
 *   - ignore the edge you came from (not the parent vertex when multi-edges exist)
 */
public class Q200_LC1192_CriticalConnectionsInANetwork {

    @SuppressWarnings("unchecked")
    private static List<int[]>[] graph(int n, int[][] edges) {                    // adjacency of {neighbour, edgeId}
        List<int[]>[] g = new List[n];
        for (int i = 0; i < n; i++) g[i] = new ArrayList<>();
        for (int id = 0; id < edges.length; id++) { g[edges[id][0]].add(new int[] {edges[id][1], id}); g[edges[id][1]].add(new int[] {edges[id][0], id}); }
        return g;
    }

    // APPROACH 1: Brute force - remove each edge in turn and test connectivity with a BFS.
    // Time O(E * (V + E))   Space O(V + E)
    static List<List<Integer>> bruteForce(int n, int[][] edges) {
        List<List<Integer>> res = new ArrayList<>();
        for (int skip = 0; skip < edges.length; skip++) {
            @SuppressWarnings("unchecked")
            List<Integer>[] g = new List[n];
            for (int i = 0; i < n; i++) 
                g[i] = new ArrayList<>();
            
            for (int id = 0; id < edges.length; id++) {
                if (id != skip) { 
                    g[edges[id][0]].add(edges[id][1]); 
                    g[edges[id][1]].add(edges[id][0]); 
                }
            }
            boolean[] seen = new boolean[n];
            Deque<Integer> q = new ArrayDeque<>();
            q.add(0);
            seen[0] = true;
            int count = 1;
            while (!q.isEmpty()) { int u = q.poll(); for (int v : g[u]) if (!seen[v]) { seen[v] = true; count++; q.add(v); } }
            if (count < n) res.add(Arrays.asList(edges[skip][0], edges[skip][1]));
        }
        return res;
    }

    // APPROACH 2 (OPTIMAL): Tarjan's bridge-finding DFS (recursive).
    // Time O(V + E)   Space O(V + E)
    static List<List<Integer>> tarjanRecursive(int n, int[][] edges) {
        List<int[]>[] g = graph(n, edges);
        int[] disc = new int[n], low = new int[n];
        Arrays.fill(disc, -1);
        List<List<Integer>> res = new ArrayList<>();
        dfs(0, -1, g, disc, low, new int[] {0}, res);
        return res;
    }

    private static void dfs(int u, int parentEdge, List<int[]>[] g, int[] disc, int[] low, int[] timer, List<List<Integer>> res) {
        disc[u] = low[u] = timer[0]++;
        for (int[] e : g[u]) {
            int v = e[0], id = e[1];
            if (id == parentEdge) continue;                                      // do not walk back over the same edge
            if (disc[v] == -1) {
                dfs(v, id, g, disc, low, timer, res);
                low[u] = Math.min(low[u], low[v]);
                if (low[v] > disc[u]) res.add(Arrays.asList(u, v));              // v's subtree cannot reach u or above: bridge
            } else low[u] = Math.min(low[u], disc[v]);                           // back edge
        }
    }

    // APPROACH 3: The same algorithm with an explicit stack (safe for 10^5 nodes on a path-shaped graph).
    // Time O(V + E)   Space O(V + E)
    static List<List<Integer>> tarjanIterative(int n, int[][] edges) {
        List<int[]>[] g = graph(n, edges);
        int[] disc = new int[n], low = new int[n], next = new int[n], parentEdge = new int[n], parentNode = new int[n];
        Arrays.fill(disc, -1);
        List<List<Integer>> res = new ArrayList<>();
        int timer = 0;
        Deque<Integer> st = new ArrayDeque<>();
        disc[0] = low[0] = timer++;
        parentEdge[0] = -1;
        parentNode[0] = -1;
        st.push(0);
        while (!st.isEmpty()) {
            int u = st.peek();
            if (next[u] < g[u].size()) {
                int[] e = g[u].get(next[u]++);
                int v = e[0], id = e[1];
                if (id == parentEdge[u]) continue;
                if (disc[v] == -1) { disc[v] = low[v] = timer++; parentEdge[v] = id; parentNode[v] = u; st.push(v); }
                else low[u] = Math.min(low[u], disc[v]);
            } else {                                                              // u is finished: report to its parent
                st.pop();
                int p = parentNode[u];
                if (p != -1) {
                    low[p] = Math.min(low[p], low[u]);
                    if (low[u] > disc[p]) res.add(Arrays.asList(p, u));
                }
            }
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - Bridges / articulation points / biconnected components => ONE DFS with disc[] and low[]. Bridge test for a tree
     *    edge parent -> child: low[child] > disc[parent]. (Articulation point test uses >= and a special root rule.)
     *  - Skip the PARENT EDGE (by id), not the parent vertex, to handle parallel edges correctly.
     *  - Very deep graphs: iterative DFS (as in Approach 3) or a thread with a large stack.
     *  - Related: 1568 Minimum Number of Days to Disconnect Island (articulation points), 802, 1489 Critical and
     *    Pseudo-Critical Edges in MST, 685/684 (DSU alternative), Q103 261, Q152 310.
     */

    private static List<String> normalise(List<List<Integer>> l) {
        List<String> s = new ArrayList<>();
        for (List<Integer> e : l) s.add(Math.min(e.get(0), e.get(1)) + "-" + Math.max(e.get(0), e.get(1)));
        Collections.sort(s);
        return s;
    }

    public static void main(String[] args) {
        int[] ns = {4, 2, 5, 3, 6, 4, 5};
        int[][][] es = {{{0, 1}, {1, 2}, {2, 0}, {1, 3}}, {{0, 1}}, {{0, 1}, {1, 2}, {2, 3}, {3, 4}}, {{0, 1}, {1, 2}, {2, 0}}, {{0, 1}, {1, 2}, {2, 0}, {1, 3}, {3, 4}, {4, 5}, {5, 3}},
            {{0, 1}, {0, 1}, {1, 2}, {2, 3}}, {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 0}, {1, 3}}};
        String[] e = {"[1-3]", "[0-1]", "[0-1, 1-2, 2-3, 3-4]", "[]", "[1-3]", "[1-2, 2-3]", "[]"};
        for (int i = 0; i < ns.length; i++) {
            ck("bruteForce", e[i], normalise(bruteForce(ns[i], es[i])));
            ck("tarjanRecursive", e[i], normalise(tarjanRecursive(ns[i], es[i])));
            ck("tarjanIterative", e[i], normalise(tarjanIterative(ns[i], es[i])));
        }
        int big = 100000;                                                         // a path graph: every edge is a bridge
        int[][] path = new int[big - 1][];
        for (int i = 0; i < big - 1; i++) path[i] = new int[] {i, i + 1};
        if (tarjanIterative(big, path).size() != big - 1) throw new AssertionError("long path");
        System.out.println("LC 1192: all approaches passed");
    }

    private static void ck(String n, String e, List<String> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
