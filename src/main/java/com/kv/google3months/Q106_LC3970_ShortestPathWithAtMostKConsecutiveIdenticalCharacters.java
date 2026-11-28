package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * =====================================================================================
 * Q106 | LeetCode 3970 - Shortest Path With At Most K Consecutive Identical Characters   [Medium]
 * Topics: Graph, Shortest Path, Dijkstra, State-space search
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3970 - Shortest Path With At Most K Consecutive Identical Characters)
 *   https://leetcode.com/problems/shortest-path-with-at-most-k-consecutive-identical-characters/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer n representing the number of nodes in a directed weighted graph, numbered from 0 to n - 1.
 *   This is represented by a 2D integer array edges, where edges[i] = [u_i, v_i, w_i] represents a directed edge from node
 *   u_i to node v_i with weight w_i.
 *
 *   You are also given a string labels of length n, where labels[i] is the character assigned to node i, and an integer k.
 *
 *   Return the minimum total edge weight of a path from node 0 to node n - 1 such that the concatenation of the labels of
 *   the nodes along the path contains at most k consecutive identical characters. If no valid path exists, return -1.
 *
 *   Note: Nodes and edges may be revisited.
 *
 *   Example 1:
 *
 *   Input: n = 3, edges = [[0,1,1],[1,2,1],[0,2,3]], labels = "aab", k = 1
 *
 *   Output: 3
 *
 *   Explanation:
 *
 *   The optimal valid path from node 0 to node 2 is as follows:
 *
 *   - Use edges[2] = [0, 2, 3] to reach node 2 with a weight w_i = 3.
 *
 *   The corresponding concatenation of labels is "ab", which satisfies at most k = 1 consecutive identical characters.
 *   Thus, the answer is 3.
 *
 *   Example 2:
 *
 *   Input: n = 3, edges = [[0,1,1],[1,2,1],[0,2,3]], labels = "aab", k = 2
 *
 *   Output: 2
 *
 *   Explanation:
 *
 *   The optimal valid path from node 0 to node 2 is as follows:
 *
 *   - Use edges[0] = [0, 1, 1] to reach node 1 with weight w_i = 1.
 *   - Use edges[1] = [1, 2, 1] to reach node 2 with weight w_i = 1.
 *
 *   The corresponding concatenation of labels is "aab", which satisfies at most k = 2 consecutive identical characters.
 *   Thus, the answer is 2.
 *
 *   Example 3:
 *
 *   Input: n = 3, edges = [[0,1,1],[1,2,1]], labels = "aaa", k = 2
 *
 *   Output: -1
 *
 *   Explanation:
 *
 *   There is no valid path from node 0 to node 2 that satisfies at most k = 2 consecutive identical characters. Thus, the
 *   answer is -1.
 *
 *   Constraints:
 *
 *   - 1 <= n == labels.length <= 5 * 10^4
 *   - 0 <= edges.length <= 5 * 10^4
 *   - edges[i] == [u_i, v_i, w_i]
 *   - 0 <= u_i, v_i <= n - 1
 *   - u_i != v_i
 *   - 1 <= w_i <= 10^4
 *   - labels consists of lowercase English letters
 *   - 1 <= k <= 50
 *
 * PROBLEM
 *   Directed weighted graph, node i has a letter labels[i]. Find the minimum total weight of a path 0 -> n-1 such that the string of
 *   labels along the path never has MORE than k equal letters in a row. Nodes/edges may be revisited. -1 if impossible.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "shortest path with a CONSTRAINT" => add the constraint to the STATE
 *   Plain Dijkstra's state is the node. Here the legality of the next step depends on how long the current run of equal letters is, so
 *   the state becomes (node, run) with run in 1..k (labels of the nodes visited so far, run = length of the trailing equal block).
 *       move u -> v :  run' = (labels[v] == labels[u]) ? run + 1 : 1      illegal if run' > k
 *   Weights are positive, so Dijkstra over the n*k states works: n*k <= 2.5*10^6 states, edges <= 5*10^4 * k transitions.
 *   Start (0, 1) with cost 0 (node 0's own label is the first letter). Answer = min over run of dist[n-1][run].
 *   Same recipe as: K stops (787), keys & doors, at most K obstacles removed (1293), alternating colours (1129).
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> 0 (the single node is both ends) ; no edges ; target unreachable under the run limit -> -1
 *   - revisiting nodes is allowed: a longer detour may be required to "break" a run (state graph handles it naturally)
 *   - run counts letters, so an edge between nodes with the SAME letter extends the run, a different letter resets it to 1
 */
public class Q106_LC3970_ShortestPathWithAtMostKConsecutiveIdenticalCharacters {

    // APPROACH 1: Bellman-Ford style relaxation over the (node, run) states - easy to trust, slow.
    // Time O(k * E * rounds) with up to n*k rounds   Space O(n*k)
    static int bellmanFord(int n, int[][] edges, String labels, int k) {
        final long INF = Long.MAX_VALUE / 4;
        long[][] dist = new long[n][k + 1];
        for (long[] d : dist) Arrays.fill(d, INF);
        dist[0][1] = 0;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int[] e : edges)
                for (int run = 1; run <= k; run++) {
                    if (dist[e[0]][run] == INF) continue;
                    int nr = labels.charAt(e[0]) == labels.charAt(e[1]) ? run + 1 : 1;
                    if (nr > k) continue;
                    if (dist[e[0]][run] + e[2] < dist[e[1]][nr]) { dist[e[1]][nr] = dist[e[0]][run] + e[2]; changed = true; }
                }
        }
        long best = INF;
        for (int run = 1; run <= k; run++) best = Math.min(best, dist[n - 1][run]);
        return best == INF ? -1 : (int) best;
    }

    // APPROACH 2 (OPTIMAL): Dijkstra on the state graph (node, run).
    // Time O((n*k + E*k) log(n*k))   Space O(n*k + E)
    @SuppressWarnings("unchecked")
    static int dijkstra(int n, int[][] edges, String labels, int k) {
        List<int[]>[] g = new List[n];
        for (int i = 0; i < n; i++) g[i] = new ArrayList<>();
        for (int[] e : edges) g[e[0]].add(new int[]{e[1], e[2]});
        int[] dist = new int[n * (k + 1)];
        Arrays.fill(dist, Integer.MAX_VALUE);
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));   // {cost, node, run}
        dist[1] = 0;                                                                              // node 0, run 1
        pq.add(new int[]{0, 0, 1});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int d = cur[0], u = cur[1], run = cur[2];
            if (d > dist[u * (k + 1) + run]) continue;                                             // stale entry
            if (u == n - 1) return d;                                                              // first pop of the target is optimal
            for (int[] nb : g[u]) {
                int v = nb[0], nr = labels.charAt(u) == labels.charAt(v) ? run + 1 : 1;
                if (nr > k) continue;
                int nd = d + nb[1];
                if (nd < dist[v * (k + 1) + nr]) { dist[v * (k + 1) + nr] = nd; pq.add(new int[]{nd, v, nr}); }
            }
        }
        return -1;
    }

    /*
     * TIPS & TRICKS
     *  - "Shortest path, but you may use at most K of something / a limited streak" => Dijkstra / BFS on (node, counter).
     *  - Positive weights => Dijkstra; the first time the TARGET node is popped (any run value) is the answer.
     *  - The counter here is the length of the trailing identical-letter block: extend it on equal letters, reset to 1 otherwise.
     *  - Skip stale heap entries with `if (d > dist[state]) continue;` instead of a decrease-key.
     *  - Related: 787 Cheapest Flights Within K Stops, 1293 Shortest Path in Grid with Obstacles Elimination, 743 Network Delay Time.
     */

    public static void main(String[] args) {
        int[][] ed = {{0, 1, 1}, {1, 2, 1}, {0, 2, 3}};
        ck("ex1", 3, dijkstra(3, ed, "aab", 1));
        ck("ex2", 2, dijkstra(3, ed, "aab", 2));
        ck("ex3", -1, dijkstra(3, new int[][]{{0, 1, 1}, {1, 2, 1}}, "aaa", 2));
        ck("single", 0, dijkstra(1, new int[0][], "a", 1));
        ck("bf ex1", 3, bellmanFord(3, ed, "aab", 1));
        ck("bf ex2", 2, bellmanFord(3, ed, "aab", 2));
        ck("bf ex3", -1, bellmanFord(3, new int[][]{{0, 1, 1}, {1, 2, 1}}, "aaa", 2));
        Random rnd = new Random(106);
        for (int it = 0; it < 4000; it++) {
            int n = 1 + rnd.nextInt(7), m = rnd.nextInt(14), k = 1 + rnd.nextInt(3);
            List<int[]> es = new ArrayList<>();
            for (int i = 0; i < m && n > 1; i++) {
                int u = rnd.nextInt(n), v = rnd.nextInt(n);
                if (u != v) es.add(new int[]{u, v, 1 + rnd.nextInt(6)});
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append((char) ('a' + rnd.nextInt(2)));
            int[][] edges = es.toArray(new int[0][]);
            ck("random", bellmanFord(n, edges, sb.toString(), k), dijkstra(n, edges, sb.toString(), k));
        }
        System.out.println("LC 3970: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
