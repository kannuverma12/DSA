package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q152 | LeetCode 310 - Minimum Height Trees   [Medium]
 * Topics: DFS, BFS, Graph, Topological Sort (leaf trimming), Tree centers
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 310 - Minimum Height Trees)
 *   https://leetcode.com/problems/minimum-height-trees/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A tree is an undirected graph in which any two vertices are connected by exactly one path. In other words, any
 *   connected graph without simple cycles is a tree.
 *
 *   Given a tree of n nodes labelled from 0 to n - 1, and an array of n - 1 edges where edges[i] = [a_i, b_i] indicates
 *   that there is an undirected edge between the two nodes a_i and b_i in the tree, you can choose any node of the tree as
 *   the root. When you select a node x as the root, the result tree has height h. Among all possible rooted trees, those
 *   with minimum height (i.e. min(h))  are called minimum height trees (MHTs).
 *
 *   Return a list of all MHTs' root labels. You can return the answer in any order.
 *
 *   The height of a rooted tree is the number of edges on the longest downward path between the root and a leaf.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 4, edges = [[1,0],[1,2],[1,3]]
 *   Output: [1]
 *   Explanation: As shown, the height of the tree is 1 when the root is the node with label 1 which is the only MHT.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 6, edges = [[3,0],[3,1],[3,2],[3,4],[5,4]]
 *   Output: [3,4]
 *
 *   Constraints:
 *
 *   - 1 <= n <= 2 * 10^4
 *   - edges.length == n - 1
 *   - 0 <= a_i, b_i < n
 *   - a_i != b_i
 *   - All the pairs (a_i, b_i) are distinct.
 *   - The given input is guaranteed to be a tree and there will be no repeated edges.
 *
 * PROBLEM
 *   An undirected tree with n nodes (0..n-1) and n-1 edges. Any node can be the ROOT; the height is the
 *   longest downward path. Return ALL roots that give the MINIMUM height.
 *   n=4, [[1,0],[1,2],[1,3]] -> [1]      n=6, [[3,0],[3,1],[3,2],[3,4],[5,4]] -> [3,4]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the CENTER(S) of the tree
 *   The root minimising the height is the middle of the LONGEST PATH (the diameter): a tree has either ONE
 *   center (diameter with an even number of edges) or TWO adjacent centers (odd number of edges) - never more.
 *   Find them by peeling LEAVES layer by layer (topological-sort style): repeatedly remove all current leaves
 *   (degree 1); when <= 2 nodes remain, those are the answer. Each layer reduces the diameter by 2.
 *   Alternatives: BFS from every node (brute force) ; two BFS to find the diameter path and take its middle.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> [0] ; n = 2 -> [0, 1] (both are centers)
 *   - a path graph (diameter = n - 1) ; a star (single center) ; two centers
 *   - trim until remaining <= 2, not until 0 ; use a degree array, not repeated list removal
 */
public class Q152_LC0310_MinimumHeightTrees {

    @SuppressWarnings("unchecked")
    private static List<Integer>[] graph(int n, int[][] edges) {
        List<Integer>[] g = new List[n];
        for (int i = 0; i < n; i++) g[i] = new ArrayList<>();
        for (int[] e : edges) { g[e[0]].add(e[1]); g[e[1]].add(e[0]); }
        return g;
    }

    // APPROACH 1: Brute force - BFS from every node to get its height, keep the minima.
    // Time O(n^2)   Space O(n)
    static List<Integer> bruteForce(int n, int[][] edges) {
        List<Integer>[] g = graph(n, edges);
        int best = Integer.MAX_VALUE;
        List<Integer> roots = new ArrayList<>();
        for (int s = 0; s < n; s++) {
            int h = height(g, s, n);
            if (h < best) { best = h; roots.clear(); }
            if (h == best) roots.add(s);
        }
        return roots;
    }

    private static int height(List<Integer>[] g, int root, int n) {
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        Deque<Integer> q = new ArrayDeque<>();
        q.add(root);
        dist[root] = 0;
        int far = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            far = dist[u];
            for (int v : g[u]) if (dist[v] < 0) { dist[v] = dist[u] + 1; q.add(v); }
        }
        return far;
    }

    // APPROACH 2 (OPTIMAL): Peel the leaves layer by layer until <= 2 nodes remain.
    // Time O(n)   Space O(n)
    static List<Integer> leafTrimming(int n, int[][] edges) {
        if (n <= 2) { List<Integer> r = new ArrayList<>(); for (int i = 0; i < n; i++) r.add(i); return r; }
        List<Integer>[] g = graph(n, edges);
        int[] degree = new int[n];
        Deque<Integer> leaves = new ArrayDeque<>();
        for (int i = 0; i < n; i++) { degree[i] = g[i].size(); if (degree[i] == 1) leaves.add(i); }
        int remaining = n;
        while (remaining > 2) {
            int count = leaves.size();
            remaining -= count;
            for (int i = 0; i < count; i++) {
                int leaf = leaves.poll();
                for (int nb : g[leaf]) if (--degree[nb] == 1) leaves.add(nb);        // neighbour just became a leaf
            }
        }
        return new ArrayList<>(leaves);
    }

    // APPROACH 3: Diameter via two BFS, then take the middle one or two nodes of that path.
    // Time O(n)   Space O(n)
    static List<Integer> diameterMiddle(int n, int[][] edges) {
        List<Integer>[] g = graph(n, edges);
        int a = farthest(g, 0, n, null);
        int[] parent = new int[n];
        int b = farthest(g, a, n, parent);
        List<Integer> path = new ArrayList<>();
        for (int v = b; v != -1; v = parent[v]) path.add(v);                          // path from b back to a
        int len = path.size();
        List<Integer> res = new ArrayList<>();
        res.add(path.get((len - 1) / 2));
        if (len % 2 == 0) res.add(path.get(len / 2));
        return res;
    }

    private static int farthest(List<Integer>[] g, int src, int n, int[] parentOut) {
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        int[] parent = parentOut != null ? parentOut : new int[n];
        Deque<Integer> q = new ArrayDeque<>();
        q.add(src);
        dist[src] = 0;
        parent[src] = -1;
        int last = src;
        while (!q.isEmpty()) {
            int u = q.poll();
            last = u;
            for (int v : g[u]) if (dist[v] < 0) { dist[v] = dist[u] + 1; parent[v] = u; q.add(v); }
        }
        return last;
    }

    /*
     * TIPS & TRICKS
     *  - "Best root of a tree for minimum height / eccentricity" => the CENTER(S) of the tree: at most two.
     *  - Leaf trimming = Kahn's topological sort on an UNDIRECTED tree (degree 1 plays the role of indegree 0).
     *    Stop when <= 2 nodes remain.
     *  - Diameter = BFS from any node to the farthest node A, BFS from A to the farthest B; A..B is the diameter.
     *  - Related: 543 Diameter of Binary Tree, 1245 Tree Diameter, 834 Sum of Distances in Tree (rerooting),
     *    207/210 (topological sort), 802, 2246.
     */

    public static void main(String[] args) {
        int[] ns = {4, 6, 1, 2, 7, 5, 3};
        int[][][] es = {{{1, 0}, {1, 2}, {1, 3}}, {{3, 0}, {3, 1}, {3, 2}, {3, 4}, {5, 4}}, {}, {{0, 1}}, {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 6}}, {{0, 1}, {1, 2}, {2, 3}, {3, 4}}, {{0, 1}, {0, 2}}};
        String[] e = {"[1]", "[3, 4]", "[0]", "[0, 1]", "[3]", "[2]", "[0]"};
        for (int i = 0; i < ns.length; i++) {
            ck("bruteForce", e[i], bruteForce(ns[i], es[i]));
            ck("leafTrimming", e[i], leafTrimming(ns[i], es[i]));
            if (ns[i] > 1) ck("diameterMiddle", e[i], diameterMiddle(ns[i], es[i]));
        }
        System.out.println("LC 310: all approaches passed");
    }

    private static void ck(String n, String e, List<Integer> g) {
        List<Integer> sorted = new ArrayList<>(g);
        Collections.sort(sorted);
        if (!e.equals(sorted.toString())) throw new AssertionError(n + " expected " + e + " got " + sorted);
    }
}
