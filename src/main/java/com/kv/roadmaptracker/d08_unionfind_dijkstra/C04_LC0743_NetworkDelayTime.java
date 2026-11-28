package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Core 4 of 8

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q045 | LeetCode 743 - Network Delay Time   [Medium]
 * Topics: DFS, BFS, Graph, Heap, Shortest Path (Dijkstra / Bellman-Ford / Floyd-Warshall)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 743 - Network Delay Time)
 *   https://leetcode.com/problems/network-delay-time/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a network of n nodes, labeled from 1 to n. You are also given times, a list of travel times as directed
 *   edges times[i] = (u_i, v_i, w_i), where u_i is the source node, v_i is the target node, and w_i is the time it takes
 *   for a signal to travel from source to target.
 *
 *   We will send a signal from a given node k. Return the minimum time it takes for all the n nodes to receive the signal.
 *   If it is impossible for all the n nodes to receive the signal, return -1.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: times = [[2,1,1],[2,3,1],[3,4,1]], n = 4, k = 2
 *   Output: 2
 *
 *   Example 2:
 *
 *   Input: times = [[1,2,1]], n = 2, k = 1
 *   Output: 1
 *
 *   Example 3:
 *
 *   Input: times = [[1,2,1]], n = 2, k = 2
 *   Output: -1
 *
 *   Constraints:
 *
 *   - 1 <= k <= n <= 100
 *   - 1 <= times.length <= 6000
 *   - times[i].length == 3
 *   - 1 <= u_i, v_i <= n
 *   - u_i != v_i
 *   - 0 <= w_i <= 100
 *   - All the pairs (u_i, v_i) are unique. (i.e., no multiple edges.)
 *
 * PROBLEM
 *   Directed weighted graph, nodes 1..n, times[i] = [u, v, w]. A signal is sent from node k. Return
 *   the time for ALL nodes to receive it, or -1 if some node is unreachable.
 *   times=[[2,1,1],[2,3,1],[3,4,1]], n=4, k=2 -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- SINGLE-SOURCE SHORTEST PATH
 *   Answer = max over all nodes of dist(k, node), or -1 if any dist is infinite.
 *   Choose the algorithm by the edge weights / size:
 *     non-negative weights, sparse          -> DIJKSTRA with a min-heap  O(E log V)  <- default
 *     negative weights possible             -> BELLMAN-FORD O(V*E)
 *     tiny V, need all pairs                -> FLOYD-WARSHALL O(V^3)
 *     unit weights                          -> plain BFS
 *
 * STEP 2: EDGE CASES
 *   - unreachable node -> -1 ; n = 1 -> 0 ; parallel edges (keep the min) ; self loops
 *   - use a large INF that will not overflow when adding (not Integer.MAX_VALUE + w)
 *   - 1-indexed nodes
 *   - skip stale heap entries (dist popped > best known)
 */
public class C04_LC0743_NetworkDelayTime {

    private static final int INF = 1_000_000_000;

    // APPROACH 1: Bellman-Ford - relax all edges n-1 times (early exit when stable).
    // Time O(V * E)   Space O(V)
    static int bellmanFord(int[][] times, int n, int k) {
        int[] dist = new int[n + 1];
        Arrays.fill(dist, INF);
        dist[k] = 0;
        for (int i = 1; i < n; i++) {
            boolean changed = false;
            for (int[] e : times)
                if (dist[e[0]] != INF && dist[e[0]] + e[2] < dist[e[1]]) { dist[e[1]] = dist[e[0]] + e[2]; changed = true; }
            if (!changed) break;
        }
        return result(dist, n);
    }

    // APPROACH 2: Floyd-Warshall (all pairs) - only sensible for tiny n.
    // Time O(V^3)   Space O(V^2)
    static int floydWarshall(int[][] times, int n, int k) {
        int[][] d = new int[n + 1][n + 1];
        for (int[] row : d) Arrays.fill(row, INF);
        for (int i = 1; i <= n; i++) d[i][i] = 0;
        for (int[] e : times) d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]);
        for (int m = 1; m <= n; m++)
            for (int i = 1; i <= n; i++)
                for (int j = 1; j <= n; j++)
                    if (d[i][m] + d[m][j] < d[i][j]) d[i][j] = d[i][m] + d[m][j];
        return result(d[k], n);
    }

    // APPROACH 3 (OPTIMAL): Dijkstra with a min-heap on an adjacency list.
    // Time O(E log V)   Space O(V + E)
    static int dijkstra(int[][] times, int n, int k) {
        @SuppressWarnings("unchecked")
        List<int[]>[] g = new List[n + 1];
        for (int i = 0; i <= n; i++) g[i] = new ArrayList<>();
        for (int[] e : times) g[e[0]].add(new int[] {e[1], e[2]});
        int[] dist = new int[n + 1];
        Arrays.fill(dist, INF);
        dist[k] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[1] - b[1]);     // {node, dist}
        pq.add(new int[] {k, 0});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            if (cur[1] > dist[cur[0]]) continue;                                   // stale entry
            for (int[] nb : g[cur[0]]) {
                int nd = cur[1] + nb[1];
                if (nd < dist[nb[0]]) { dist[nb[0]] = nd; pq.add(new int[] {nb[0], nd}); }
            }
        }
        return result(dist, n);
    }

    private static int result(int[] dist, int n) {
        int max = 0;
        for (int i = 1; i <= n; i++) { if (dist[i] >= INF) return -1; max = Math.max(max, dist[i]); }
        return max;
    }

    /*
     * TIPS & TRICKS
     *  - "Time for everyone to receive / farthest node" => shortest paths, then take the MAX.
     *  - Dijkstra checklist: min-heap of {node, dist}; skip stale pops; relax neighbours; never use
     *    with negative edges.
     *  - Bellman-Ford with a k-round limit gives "at most k edges" (787 Cheapest Flights Within K Stops).
     *  - Related: 787, 1514 Path with Maximum Probability (max-heap / multiply), 1631, 778, 2812,
     *    1334 City with Smallest Number of Neighbours (Floyd), 505, 882, 3970 (this list).
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, {{1, 2, 1}}, {{1, 2, 1}}, {{1, 2, 1}, {2, 3, 2}, {1, 3, 4}}, {{1, 2, 5}, {1, 2, 1}}, {}
        };
        int[] n = {4, 2, 2, 3, 2, 1};
        int[] k = {2, 1, 2, 1, 1, 1};
        int[] e = {2, 1, -1, 3, 1, 0};
        for (int i = 0; i < t.length; i++) {
            ck("bellmanFord", e[i], bellmanFord(t[i], n[i], k[i]));
            ck("floydWarshall", e[i], floydWarshall(t[i], n[i], k[i]));
            ck("dijkstra", e[i], dijkstra(t[i], n[i], k[i]));
        }
        System.out.println("LC 743: all approaches passed");
    }

    private static void ck(String nm, int e, int g) { if (e != g) throw new AssertionError(nm + " expected " + e + " got " + g); }
}
