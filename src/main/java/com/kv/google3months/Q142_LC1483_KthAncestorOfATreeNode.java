package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q142 | LeetCode 1483 - Kth Ancestor of a Tree Node   [Hard]
 * Topics: Binary Search, Dynamic Programming, Bit Manipulation, Tree, Binary Lifting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1483 - Kth Ancestor of a Tree Node)
 *   https://leetcode.com/problems/kth-ancestor-of-a-tree-node/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a tree with n nodes numbered from 0 to n - 1 in the form of a parent array parent where parent[i] is the
 *   parent of i^th node. The root of the tree is node 0. Find the k^th ancestor of a given node.
 *
 *   The k^th ancestor of a tree node is the k^th node in the path from that node to the root node.
 *
 *   Implement the TreeAncestor class:
 *
 *   - TreeAncestor(int n, int[] parent) Initializes the object with the number of nodes in the tree and the parent array.
 *   - int getKthAncestor(int node, int k) return the k^th ancestor of the given node node. If there is no such ancestor,
 *     return -1.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input
 *   ["TreeAncestor", "getKthAncestor", "getKthAncestor", "getKthAncestor"]
 *   [[7, [-1, 0, 0, 1, 1, 2, 2]], [3, 1], [5, 2], [6, 3]]
 *   Output
 *   [null, 1, 0, -1]
 *
 *   Explanation
 *   TreeAncestor treeAncestor = new TreeAncestor(7, [-1, 0, 0, 1, 1, 2, 2]);
 *   treeAncestor.getKthAncestor(3, 1); // returns 1 which is the parent of 3
 *   treeAncestor.getKthAncestor(5, 2); // returns 0 which is the grandparent of 5
 *   treeAncestor.getKthAncestor(6, 3); // returns -1 because there is no such ancestor
 *
 *   Constraints:
 *
 *   - 1 <= k <= n <= 5 * 10^4
 *   - parent.length == n
 *   - parent[0] == -1
 *   - 0 <= parent[i] < n for all 0 < i < n
 *   - 0 <= node < n
 *   - There will be at most 5 * 10^4 queries.
 *
 * PROBLEM
 *   A tree of n nodes (0..n-1) is given as parent[] (parent[0] = -1 is the root). Support
 *   getKthAncestor(node, k): the k-th ancestor of `node`, or -1 if it does not exist.
 *   up to 5 * 10^4 nodes and 5 * 10^4 queries, k up to n.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- BINARY LIFTING (jump pointers)
 *   Walking up k parents is O(k) per query. Precompute up[j][v] = the 2^j-th ancestor of v:
 *        up[0][v] = parent[v]                    up[j][v] = up[j-1][ up[j-1][v] ]      (if it exists)
 *   Write k in binary and jump once per set bit: the k-th ancestor in O(log k) per query, O(n log n)
 *   preprocessing. The same table answers LCA queries (Q041 generalised to any tree) and "kth ancestor with a
 *   property" by binary searching on the jumps.
 *
 * STEP 2: EDGE CASES
 *   - k larger than the depth of the node -> -1 (also after passing the root: once a jump hits -1 stop)
 *   - the root itself (k >= 1 -> -1) ; k = 0 is not asked but should return the node
 *   - a chain tree (depth n) - the naive walk is O(n) per query
 *   - table height: ceil(log2(n)) + 1 levels
 */
public class Q142_LC1483_KthAncestorOfATreeNode {

    // APPROACH 1: Naive - follow parent pointers k times.
    // Constructor O(n)   Query O(k)   Space O(n)
    static class NaiveTreeAncestor {
        private final int[] parent;
        NaiveTreeAncestor(int n, int[] parent) { this.parent = parent; }
        int getKthAncestor(int node, int k) {
            while (k-- > 0 && node != -1) node = parent[node];
            return node;
        }
    }

    // APPROACH 2 (OPTIMAL): Binary lifting table.
    // Constructor O(n log n)   Query O(log k)   Space O(n log n)
    static class TreeAncestor {
        private final int[][] up;
        private final int LOG;

        TreeAncestor(int n, int[] parent) {
            int log = 1;
            while ((1 << log) <= n) log++;
            LOG = log;
            up = new int[LOG][n];
            up[0] = parent.clone();
            for (int j = 1; j < LOG; j++)
                for (int v = 0; v < n; v++) {
                    int mid = up[j - 1][v];
                    up[j][v] = mid == -1 ? -1 : up[j - 1][mid];
                }
        }

        int getKthAncestor(int node, int k) {
            for (int j = 0; j < LOG && node != -1; j++) if ((k >> j & 1) == 1) node = up[j][node];
            return (k >> LOG) != 0 ? -1 : node;                          // k needing more than LOG bits exceeds any depth
        }
    }

    // APPROACH 3: Offline-friendly alternative - Euler/depth + ancestor path array via DFS is overkill here;
    // instead, a memoised "jump to the highest power-of-two ancestor" using ONE int[] per node is the same
    // table stored node-major (better cache behaviour for many queries on one node).
    // Constructor O(n log n)   Query O(log k)
    static class NodeMajorTreeAncestor {
        private final int[][] jump;                                       // jump[v][j] = 2^j-th ancestor of v
        private final int LOG;

        NodeMajorTreeAncestor(int n, int[] parent) {
            int log = 1;
            while ((1 << log) <= n) log++;
            LOG = log;
            jump = new int[n][LOG];
            for (int v = 0; v < n; v++) jump[v][0] = parent[v];
            for (int j = 1; j < LOG; j++)
                for (int v = 0; v < n; v++) {
                    int mid = jump[v][j - 1];
                    jump[v][j] = mid == -1 ? -1 : jump[mid][j - 1];
                }
        }

        int getKthAncestor(int node, int k) {
            if ((k >> LOG) != 0) return -1;
            for (int j = 0; j < LOG && node != -1; j++) if ((k >> j & 1) == 1) node = jump[node][j];
            return node;
        }
    }

    /*
     * TIPS & TRICKS
     *  - "k-th ancestor / jump k steps along a functional graph, many queries" => BINARY LIFTING:
     *    up[j][v] = up[j-1][ up[j-1][v] ]. Query = jump once per set bit of k.
     *  - Table dimensions: LOG = floor(log2(n)) + 1 levels; reject k >= 2^LOG up front (>= n anyway).
     *  - The same table gives LCA (lift the deeper node, then lift both while ancestors differ), distance
     *    queries, and "first ancestor satisfying a monotone predicate" with a descending bit loop.
     *  - Related: 235/236 LCA, 1123, 2096 Step-By-Step Directions, 1938 Maximum Genetic Difference Query,
     *    2003 Smallest Missing Genetic Value, 2836, 1627.
     */

    public static void main(String[] args) {
        int[] parent = {-1, 0, 0, 1, 1, 2, 2};                              // the LeetCode example (7 nodes)
        TreeAncestor ta = new TreeAncestor(7, parent);
        ck(1, ta.getKthAncestor(3, 1));
        ck(0, ta.getKthAncestor(5, 2));
        ck(-1, ta.getKthAncestor(6, 3));

        Random rnd = new Random(10);
        for (int it = 0; it < 300; it++) {
            int n = 1 + rnd.nextInt(200);
            int[] p = new int[n];
            p[0] = -1;
            for (int v = 1; v < n; v++) p[v] = rnd.nextInt(3) == 0 ? rnd.nextInt(v) : v - 1;   // mix of chains and bushy parts
            NaiveTreeAncestor a = new NaiveTreeAncestor(n, p);
            TreeAncestor b = new TreeAncestor(n, p);
            NodeMajorTreeAncestor c = new NodeMajorTreeAncestor(n, p);
            for (int q = 0; q < 200; q++) {
                int node = rnd.nextInt(n), k = rnd.nextInt(n + 5);
                int e = a.getKthAncestor(node, k);
                ck(e, b.getKthAncestor(node, k));
                ck(e, c.getKthAncestor(node, k));
            }
        }
        int big = 50000;                                                    // a chain: the worst case for the naive walk
        int[] chain = new int[big];
        chain[0] = -1;
        for (int i = 1; i < big; i++) chain[i] = i - 1;
        TreeAncestor bigTree = new TreeAncestor(big, chain);
        ck(0, bigTree.getKthAncestor(big - 1, big - 1));
        ck(-1, bigTree.getKthAncestor(big - 1, big));
        System.out.println("LC 1483: all approaches passed");
    }

    private static void ck(int e, int g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }
}
