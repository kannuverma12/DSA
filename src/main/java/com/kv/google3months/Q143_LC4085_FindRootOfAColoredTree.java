package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * =====================================================================================
 * Q143 | LeetCode 4085 - Find Root of a Colored Tree   [Medium]
 * Topics: Tree, Graph, Degree counting, BFS
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 4085 - Find Root of a Colored Tree)
 *   https://leetcode.com/problems/find-root-of-a-colored-tree/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an undirected tree of n nodes labeled from 0 to n - 1, represented by a 2D integer array edges of length
 *   n - 1, where edges[i] = [u_i, v_i] indicates that there is an undirected edge between nodes u_i and v_i.
 *
 *   You are also given a string colors of length n, where colors[i] is one of 'R', 'B', or 'W', and denotes the color of
 *   node i.
 *
 *   A node chosen as root must satisfy both of the following conditions once the tree is oriented away from it:
 *
 *   - Binary-tree property: Every node has at most two children.
 *   - Layered color pattern: All nodes at the same depth have the same color. Starting at depth 0, these colors follow one
 *     of the three repeating sequences:
 *
 *   - R → B → W → R → B → W → ...
 *   - B → W → R → B → W → R → ...
 *   - W → R → B → W → R → B → ...
 *
 *   Return the index of any root that satisfies both conditions, or -1 if no such root exists.
 *
 *   A tree is a connected undirected graph with no cycles.
 *
 *   The depth of a node is the number of edges on the path from the root to that node. The root has depth 0. A child of a
 *   node is an adjacent node whose depth is one greater.
 *
 *   The degree of a node is the number of edges incident to it.
 *
 *   Example 1:
 *
 *   Input: edges = [[3,1],[3,2],[1,4],[2,0]], colors = "BRRWB"
 *
 *   Output: 3
 *
 *   Explanation:
 *
 *   [image on LeetCode]
 *
 *   Rooting at node 3 gives each node at most two children and every edge advances to the next color in the cycle (W → R →
 *   B), so return 3.
 *
 *   Example 2:
 *
 *   Input: edges = [[0,1],[1,2],[2,3]], colors = "RBRB"
 *
 *   Output: -1
 *
 *   Explanation:
 *
 *   [image on LeetCode]
 *
 *   No root satisfies the required color step on every edge, so return -1.
 *
 *   Constraints:
 *
 *   - 2 <= n <= 10^5
 *   - edges.length == n - 1
 *   - edges[i] = [u_i, v_i]
 *   - 0 <= u_i, v_i < n
 *   - colors.length == n
 *   - colors[i] is one of 'R', 'B', 'W'.
 *   - The input graph is a tree and every node has degree at most three.
 *
 * PROBLEM
 *   Undirected tree (every node has degree <= 3), node colours R / B / W. A root is valid if, orienting the tree away from it,
 *   (1) every node has at most two children and (2) all nodes at one depth share a colour and the colours advance
 *   R -> B -> W -> R ... (any of the three rotations may start at depth 0). Return any valid root, or -1.
 *   edges=[[3,1],[3,2],[1,4],[2,0]], colors="BRRWB" -> 3        edges=[[0,1],[1,2],[2,3]], colors="RBRB" -> -1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the colours ORIENT every edge, so the root is the node nobody points to
 *   Map R,B,W to 0,1,2. A parent at depth d has colour c, its child at depth d+1 has colour (c + 1) % 3. So for an edge (u, v):
 *       colour[v] == colour[u] + 1 (mod 3)  ->  u must be the PARENT of v           (and symmetrically)
 *       colour[u] == colour[v]               ->  impossible, answer -1
 *   Every edge now has a forced direction. A valid rooted tree has exactly ONE node with in-degree 0 (the root) and every other node
 *   with in-degree exactly 1 (its parent). The "at most two children" rule is out-degree = degree - in-degree <= 2 for every node.
 *   Colours at one depth are then equal automatically (colour = rootColour + depth). One pass over the edges: O(n).
 *
 * STEP 2: EDGE CASES
 *   - an edge between two equal colours -> -1 ; two nodes with in-degree 0 (colours cannot connect them) -> -1
 *   - a node with in-degree 2 (two parents) -> -1 ; the root may have degree 3 -> 3 children -> -1 (root needs degree <= 2)
 *   - n = 2 ; the answer is unique because the orientation is forced, so any-root checkers see exactly one candidate
 */
public class Q143_LC4085_FindRootOfAColoredTree {

    // APPROACH 1: Brute force - try every node as the root, BFS, check children <= 2 and colour = rootColour + depth.
    // Time O(n^2)   Space O(n)
    static int bruteForce(int n, int[][] edges, String colors) {
        List<Integer>[] g = adj(n, edges);
        for (int root = 0; root < n; root++) {
            int[] depth = new int[n];
            java.util.Arrays.fill(depth, -1);
            depth[root] = 0;
            Deque<Integer> q = new ArrayDeque<>();
            q.add(root);
            boolean ok = true;
            while (!q.isEmpty() && ok) {
                int u = q.poll(), children = 0;
                if (code(colors.charAt(u)) != (code(colors.charAt(root)) + depth[u]) % 3) { ok = false; break; }
                for (int v : g[u]) {
                    if (depth[v] != -1) continue;
                    depth[v] = depth[u] + 1;
                    children++;
                    q.add(v);
                }
                if (children > 2) ok = false;
            }
            if (ok) return root;
        }
        return -1;
    }

    // APPROACH 2 (OPTIMAL): orient every edge by colour, then find the unique in-degree-0 node.
    // Time O(n)   Space O(n)
    static int orientByColour(int n, int[][] edges, String colors) {
        int[] in = new int[n], deg = new int[n];
        for (int[] e : edges) {
            int u = e[0], v = e[1], cu = code(colors.charAt(u)), cv = code(colors.charAt(v));
            deg[u]++;
            deg[v]++;
            if ((cu + 1) % 3 == cv) in[v]++;                                    // u -> v
            else if ((cv + 1) % 3 == cu) in[u]++;                               // v -> u
            else return -1;                                                     // equal colours: no legal orientation
        }
        int root = -1;
        for (int i = 0; i < n; i++) {
            if (in[i] == 0) { if (root != -1) return -1; root = i; }            // two possible roots
            else if (in[i] > 1) return -1;                                      // two parents
            if (deg[i] - in[i] > 2) return -1;                                  // more than two children
        }
        return root;
    }

    @SuppressWarnings("unchecked")
    private static List<Integer>[] adj(int n, int[][] edges) {
        List<Integer>[] g = new List[n];
        for (int i = 0; i < n; i++) g[i] = new ArrayList<>();
        for (int[] e : edges) { g[e[0]].add(e[1]); g[e[1]].add(e[0]); }
        return g;
    }

    private static int code(char c) { return c == 'R' ? 0 : c == 'B' ? 1 : 2; }

    /*
     * TIPS & TRICKS
     *  - "Which node can be the root?" with local rules on every edge => let the rules ORIENT the edges, then the root is the source
     *    (in-degree 0). Same idea as topological sort sources and "find the judge" (997).
     *  - A rooted tree <=> exactly one in-degree-0 node and all others in-degree 1 (n - 1 edges already guaranteed).
     *  - Cyclic colour order = (c + 1) % 3 ; compare with (c + 1) % 3 and (c - 1 + 3) % 3 to decide the direction.
     *  - Children count = degree - in-degree; do not forget the root's own limit of two children.
     *  - Related: 1361 Validate Binary Tree Nodes, 310 Minimum Height Trees, 2368, 997 Find the Town Judge.
     */

    public static void main(String[] args) {
        int[][] e1 = {{3, 1}, {3, 2}, {1, 4}, {2, 0}};
        ck("ex1", 3, orientByColour(5, e1, "BRRWB"));
        ck("bf ex1", 3, bruteForce(5, e1, "BRRWB"));
        int[][] e2 = {{0, 1}, {1, 2}, {2, 3}};
        ck("ex2", -1, orientByColour(4, e2, "RBRB"));
        ck("bf ex2", -1, bruteForce(4, e2, "RBRB"));
        ck("two nodes", 0, orientByColour(2, new int[][]{{0, 1}}, "RB"));
        ck("two nodes rev", 1, orientByColour(2, new int[][]{{0, 1}}, "RW"));                // W -> R, so node 1 is the root
        ck("same colour", -1, orientByColour(2, new int[][]{{0, 1}}, "RR"));
        ck("root degree 3", -1, orientByColour(4, new int[][]{{0, 1}, {0, 2}, {0, 3}}, "RBBB"));
        Random rnd = new Random(143);
        String cols = "RBW";
        int found = 0;
        for (int it = 0; it < 8000; it++) {
            int n = 2 + rnd.nextInt(9);
            int[] deg = new int[n];
            int[][] edges = new int[n - 1][];
            for (int i = 1; i < n; i++) {
                int p;
                do p = rnd.nextInt(i); while (deg[p] >= 3);
                edges[i - 1] = new int[]{p, i};
                deg[p]++;
                deg[i]++;
            }
            char[] c = new char[n];
            if (rnd.nextInt(3) > 0) {                                           // build a valid colouring from a random root, then maybe break it
                int root = rnd.nextInt(n);
                List<Integer>[] g = adj(n, edges);
                int[] col = new int[n];
                java.util.Arrays.fill(col, -1);
                col[root] = rnd.nextInt(3);
                Deque<Integer> q = new ArrayDeque<>();
                q.add(root);
                while (!q.isEmpty()) {
                    int u = q.poll();
                    for (int v : g[u]) if (col[v] == -1) { col[v] = (col[u] + 1) % 3; q.add(v); }
                }
                for (int i = 0; i < n; i++) c[i] = cols.charAt(col[i]);
                if (rnd.nextInt(3) == 0) c[rnd.nextInt(n)] = cols.charAt(rnd.nextInt(3));
            } else for (int i = 0; i < n; i++) c[i] = cols.charAt(rnd.nextInt(3));
            String s = new String(c);
            int b = bruteForce(n, edges, s);
            if (b != -1) found++;
            ck("random", b, orientByColour(n, edges, s));
        }
        if (found < 500) throw new AssertionError("test generator produced too few valid roots: " + found);
        System.out.println("LC 4085: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
