package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Core 3 of 8

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q168 | LeetCode 1584 - Min Cost to Connect All Points   [Medium]
 * Topics: Array, Union-Find, Graph, Minimum Spanning Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1584 - Min Cost to Connect All Points)
 *   https://leetcode.com/problems/min-cost-to-connect-all-points/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array points representing integer coordinates of some points on a 2D-plane, where points[i] = [x_i,
 *   y_i].
 *
 *   The cost of connecting two points [x_i, y_i] and [x_j, y_j] is the manhattan distance between them: |x_i - x_j| + |y_i
 *   - y_j|, where |val| denotes the absolute value of val.
 *
 *   Return the minimum cost to make all points connected. All points are connected if there is exactly one simple path
 *   between any two points.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: points = [[0,0],[2,2],[3,10],[5,2],[7,0]]
 *   Output: 20
 *   Explanation:
 *
 *   We can connect the points as shown above to get the minimum cost of 20.
 *   Notice that there is a unique path between every pair of points.
 *
 *   Example 2:
 *
 *   Input: points = [[3,12],[-2,5],[-4,1]]
 *   Output: 18
 *
 *   Constraints:
 *
 *   - 1 <= points.length <= 1000
 *   - -10^6 <= x_i, y_i <= 10^6
 *   - All pairs (x_i, y_i) are distinct.
 *
 * PROBLEM
 *   points[i] = [x, y]. The cost of connecting two points is their MANHATTAN distance |dx| + |dy|. Return the
 *   minimum total cost so that every pair of points is connected by exactly one simple path (i.e. a spanning tree).
 *   [[0,0],[2,2],[3,10],[5,2],[7,0]] -> 20
 *
 * STEP 1: RECOGNISE THE PATTERN  -- MINIMUM SPANNING TREE on a COMPLETE graph
 *   "Connect everything with minimum total edge weight, no cycles" = MST. The graph is complete (n(n-1)/2 edges),
 *   with n <= 1000: two good algorithms:
 *     KRUSKAL : sort all edges, add the cheapest edge that joins two different components (Union-Find). O(E log E)
 *     PRIM    : grow a tree from any node, always adding the cheapest edge leaving it. With a DENSE graph the simple
 *               O(n^2) array version (no heap) is the best fit - the graph has no explicit edge list at all.
 *
 * STEP 2: EDGE CASES
 *   - one point -> 0 ; two points -> their distance ; duplicate points (distance 0)
 *   - negative coordinates (Manhattan distance is still non-negative)
 *   - Kruskal stores ~n^2/2 edges (5*10^5 for n = 1000) - fine, but memory-heavy ; Prim O(n^2) needs only O(n)
 *   - stop Kruskal once n - 1 edges are used
 */
public class C03_LC1584_MinCostToConnectAllPoints {

    private static int dist(int[] a, int[] b) { return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]); }

    // APPROACH 1: Kruskal - sort every edge, Union-Find to skip cycle-forming edges.
    // Time O(n^2 log n)   Space O(n^2)
    static int kruskal(int[][] p) {
        int n = p.length;
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) edges.add(new int[] {dist(p[i], p[j]), i, j});
        edges.sort((a, b) -> a[0] - b[0]);
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        int total = 0, used = 0;
        for (int[] e : edges) {
            int a = find(parent, e[1]), b = find(parent, e[2]);
            if (a == b) continue;
            parent[a] = b;
            total += e[0];
            if (++used == n - 1) break;
        }
        return total;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    // APPROACH 2: Prim with a priority queue of (cost, node) - generic for sparse graphs.
    // Time O(n^2 log n) on this complete graph   Space O(n^2)
    static int primHeap(int[][] p) {
        int n = p.length;
        boolean[] inTree = new boolean[n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[] {0, 0});
        int total = 0, used = 0;
        while (!pq.isEmpty() && used < n) {
            int[] cur = pq.poll();
            if (inTree[cur[1]]) continue;
            inTree[cur[1]] = true;
            total += cur[0];
            used++;
            for (int v = 0; v < n; v++) if (!inTree[v]) pq.add(new int[] {dist(p[cur[1]], p[v]), v});
        }
        return total;
    }

    // APPROACH 3 (OPTIMAL for dense graphs): Prim O(n^2) with a best-edge array and no heap.
    // minEdge[v] = cheapest connection of v to the current tree.
    // Time O(n^2)   Space O(n)
    static int primDense(int[][] p) {
        int n = p.length;
        int[] minEdge = new int[n];
        boolean[] inTree = new boolean[n];
        Arrays.fill(minEdge, Integer.MAX_VALUE);
        minEdge[0] = 0;
        int total = 0;
        for (int step = 0; step < n; step++) {
            int u = -1;
            for (int v = 0; v < n; v++) if (!inTree[v] && (u == -1 || minEdge[v] < minEdge[u])) u = v;
            inTree[u] = true;
            total += minEdge[u];
            for (int v = 0; v < n; v++) if (!inTree[v]) minEdge[v] = Math.min(minEdge[v], dist(p[u], p[v]));
        }
        return total;
    }

    /*
     * TIPS & TRICKS
     *  - "Connect all nodes with minimum total cost" => MST. Sparse graph (E ~ V): Kruskal (sort edges + DSU) or
     *    Prim with a heap. DENSE / implicit complete graph (n <= ~3000): array-based Prim O(n^2).
     *  - Cut property: the cheapest edge crossing ANY cut belongs to some MST - the reason both greedy algorithms
     *    work.
     *  - Kruskal's early exit: stop at n - 1 accepted edges.
     *  - Related: 1135 Connecting Cities With Minimum Cost, 1489 Critical and Pseudo-Critical Edges, 1631 (Q080
     *    bottleneck path via DSU), 261 (Q103 tree check), 684, 778, 1168.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}}, {{3, 12}, {-2, 5}, {-4, 1}}, {{0, 0}}, {{0, 0}, {3, 4}}, {{0, 0}, {0, 0}, {0, 0}}, {{0, 0}, {1, 1}, {1, 0}, {-1, 1}},
            {{-1000000, -1000000}, {1000000, 1000000}}, {{2, -3}, {-17, -8}, {13, 8}, {-17, -15}}
        };
        int[] e = {20, 18, 0, 7, 0, 4, 4000000, 53};
        for (int i = 0; i < t.length; i++) {
            ck("kruskal", e[i], kruskal(t[i]));
            ck("primHeap", e[i], primHeap(t[i]));
            ck("primDense", e[i], primDense(t[i]));
        }
        System.out.println("LC 1584: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
