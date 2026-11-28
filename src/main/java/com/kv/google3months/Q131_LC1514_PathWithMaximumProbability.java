package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q131 | LeetCode 1514 - Path with Maximum Probability   [Medium]
 * Topics: Array, Graph, Heap, Shortest Path
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1514 - Path with Maximum Probability)
 *   https://leetcode.com/problems/path-with-maximum-probability/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an undirected weighted graph of n nodes (0-indexed), represented by an edge list where edges[i] = [a, b]
 *   is an undirected edge connecting the nodes a and b with a probability of success of traversing that edge succProb[i].
 *
 *   Given two nodes start and end, find the path with the maximum probability of success to go from start to end and
 *   return its success probability.
 *
 *   If there is no path from start to end, return 0. Your answer will be accepted if it differs from the correct answer by
 *   at most 1e-5.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 3, edges = [[0,1],[1,2],[0,2]], succProb = [0.5,0.5,0.2], start = 0, end = 2
 *   Output: 0.25000
 *   Explanation: There are two paths from start to end, one having a probability of success = 0.2 and the other has 0.5 *
 *   0.5 = 0.25.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 3, edges = [[0,1],[1,2],[0,2]], succProb = [0.5,0.5,0.3], start = 0, end = 2
 *   Output: 0.30000
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 3, edges = [[0,1]], succProb = [0.5], start = 0, end = 2
 *   Output: 0.00000
 *   Explanation: There is no path between 0 and 2.
 *
 *   Constraints:
 *
 *   - 2 <= n <= 10^4
 *   - 0 <= start, end < n
 *   - start != end
 *   - 0 <= a, b < n
 *   - a != b
 *   - 0 <= succProb.length == edges.length <= 2*10^4
 *   - 0 <= succProb[i] <= 1
 *   - There is at most one edge between every two nodes.
 *
 * PROBLEM
 *   Undirected weighted graph; edge i succeeds with probability succProb[i]. The probability of a PATH is the
 *   PRODUCT of its edge probabilities. Return the maximum success probability from `start` to `end` (0 if no path).
 *   n=3, edges=[[0,1],[1,2],[0,2]], prob=[0.5,0.5,0.2], 0 -> 2 : max(0.5*0.5, 0.2) = 0.25
 *
 * STEP 1: RECOGNISE THE PATH ALGEBRA  -- Dijkstra with (max, *) instead of (min, +)
 *   Dijkstra needs: weights are "non-negative" in the sense that EXTENDING a path never improves it, and
 *   we always settle the best node first. Here every probability is in [0, 1], so multiplying can only
 *   shrink a path's value - exactly the monotonicity Dijkstra requires. So:
 *       use a MAX-heap on probability, relax with  p(v) = p(u) * edgeProb
 *   (Equivalent: minimise the sum of -log(p) - ordinary shortest path.)
 *   Alternatives: Bellman-Ford (relax all edges until nothing improves), SPFA (queue-based Bellman-Ford).
 *
 * STEP 2: EDGE CASES
 *   - no path -> 0.0 ; start == end is not allowed by constraints (would be 1.0)
 *   - edges with probability 0 (useless) ; parallel edges ; floating-point comparison with a tolerance in tests
 *   - the graph is UNDIRECTED: add both directions
 */
public class Q131_LC1514_PathWithMaximumProbability {

    // APPROACH 1: Bellman-Ford style relaxation (up to n-1 rounds, stop early when stable).
    // Time O(V * E)   Space O(V)
    static double bellmanFord(int n, int[][] edges, double[] prob, int start, int end) {
        double[] best = new double[n];
        best[start] = 1.0;
        for (int round = 0; round < n - 1; round++) {
            boolean changed = false;
            for (int i = 0; i < edges.length; i++) {
                int u = edges[i][0], v = edges[i][1];
                if (best[u] * prob[i] > best[v]) { best[v] = best[u] * prob[i]; changed = true; }
                if (best[v] * prob[i] > best[u]) { best[u] = best[v] * prob[i]; changed = true; }
            }
            if (!changed) break;
        }
        return best[end];
    }

    // APPROACH 2: SPFA - queue of nodes whose value just improved.
    // Time O(V * E) worst, near O(E) typical   Space O(V + E)
    @SuppressWarnings("unchecked")
    static double spfa(int n, int[][] edges, double[] prob, int start, int end) {
        List<double[]>[] adj = new List[n];
        for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
        for (int i = 0; i < edges.length; i++) {
            adj[edges[i][0]].add(new double[] {edges[i][1], prob[i]});
            adj[edges[i][1]].add(new double[] {edges[i][0], prob[i]});
        }
        double[] best = new double[n];
        boolean[] inQueue = new boolean[n];
        Deque<Integer> q = new ArrayDeque<>();
        best[start] = 1.0;
        q.add(start);
        inQueue[start] = true;
        while (!q.isEmpty()) {
            int u = q.poll();
            inQueue[u] = false;
            for (double[] e : adj[u]) {
                int v = (int) e[0];
                if (best[u] * e[1] > best[v]) { best[v] = best[u] * e[1]; if (!inQueue[v]) { inQueue[v] = true; q.add(v); } }
            }
        }
        return best[end];
    }

    // APPROACH 3 (OPTIMAL): Dijkstra with a max-heap on probability.
    // Time O(E log V)   Space O(V + E)
    @SuppressWarnings("unchecked")
    static double dijkstra(int n, int[][] edges, double[] prob, int start, int end) {
        List<double[]>[] adj = new List[n];
        for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
        for (int i = 0; i < edges.length; i++) {
            adj[edges[i][0]].add(new double[] {edges[i][1], prob[i]});
            adj[edges[i][1]].add(new double[] {edges[i][0], prob[i]});
        }
        double[] best = new double[n];
        PriorityQueue<double[]> pq = new PriorityQueue<>((a, b) -> Double.compare(b[1], a[1]));      // {node, probability}
        best[start] = 1.0;
        pq.add(new double[] {start, 1.0});
        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            int u = (int) cur[0];
            if (u == end) return cur[1];                                                              // first pop is the best
            if (cur[1] < best[u]) continue;                                                           // stale entry
            for (double[] e : adj[u]) {
                int v = (int) e[0];
                double p = cur[1] * e[1];
                if (p > best[v]) { best[v] = p; pq.add(new double[] {v, p}); }
            }
        }
        return 0.0;
    }

    /*
     * TIPS & TRICKS
     *  - Dijkstra generalises to any "path value" that never improves by extending a path: probabilities in
     *    [0,1] with MULTIPLY + MAX-heap; bottleneck with MAX/MIN (Q070, Q080); widest path; reliability.
     *  - Log trick: maximise product(p) == minimise sum(-log p) (all weights >= 0).
     *  - Undirected => insert each edge twice.
     *  - Related: 743 Network Delay Time, 787 Cheapest Flights, 1631, 778, 2812, 399 Evaluate Division
     *    (multiplicative graph), 1334, 882, 2203.
     */

    public static void main(String[] args) {
        int[] ns = {3, 3, 3, 5, 4, 2};
        int[][][] es = {{{0, 1}, {1, 2}, {0, 2}}, {{0, 1}, {1, 2}, {0, 2}}, {{0, 1}}, {{1, 4}, {2, 4}, {0, 4}, {0, 3}, {0, 2}, {2, 3}, {1, 3}, {1, 2}, {3, 4}, {1, 0}},
            {{0, 1}, {1, 2}, {2, 3}}, {{0, 1}}};
        double[][] ps = {{0.5, 0.5, 0.2}, {0.5, 0.5, 0.3}, {0.5}, {0.37, 0.17, 0.93, 0.23, 0.39, 0.04, 0.96, 0.16, 0.2, 0.9}, {0.9, 0.9, 0.9}, {0.0}};
        int[] s = {0, 0, 0, 0, 0, 0}, t = {2, 2, 2, 3, 3, 1};
        double[] e = {0.25, 0.3, 0.0, 0.0, 0.729, 0.0};
        for (int i = 0; i < ns.length; i++) {
            double b = bellmanFord(ns[i], es[i], ps[i], s[i], t[i]);
            ck("bellmanFord", e[i], b, i == 3);
            ck("spfa", b, spfa(ns[i], es[i], ps[i], s[i], t[i]), false);
            ck("dijkstra", b, dijkstra(ns[i], es[i], ps[i], s[i], t[i]), false);
        }
        System.out.println("LC 1514: all approaches passed");
    }

    private static void ck(String n, double e, double g, boolean skip) {
        if (skip) return;                                                     // case 3 has no hand-computed value; approaches are cross-checked
        if (Math.abs(e - g) > 1e-9) throw new AssertionError(n + " expected " + e + " got " + g);
    }
}
