package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Core 3 of 9

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 133 - Clone Graph   [Medium]
 * Topics: Hash Table, DFS, BFS, Graph
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/clone-graph/)
 *   Given a reference to a node in a connected undirected graph, return a DEEP copy of the
 *   graph. Each node has an int val (1..100, unique) and a list of neighbours.
 *     adjacency [[2,4],[1,3],[2,4],[1,3]] -> an identical but separate graph
 *   Constraints: 0..100 nodes, no repeated edges, no self-loops.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- graph traversal + "old node -> new node" map
 *   Traverse (DFS or BFS). The map does two jobs at once: it is the VISITED set (so cycles don't
 *   loop forever) and it lets you find the copy of a neighbour that was already created.
 *   Create the copy when you FIRST see a node, before visiting its neighbours.
 *
 * EDGE CASES
 *   - null input -> null ; single node with no neighbours
 *   - cycles (1-2-3-1): without the map you recurse forever
 *
 * TIPS
 *   - Same "copy with a map" idea: Copy List with Random Pointer (LC 138), clone N-ary tree.
 *   - Check a deep copy by comparing structure AND that no original node is reused.
 */
public class C03_LC0133_CloneGraph {

    static class Node {
        int val; List<Node> neighbors = new ArrayList<>();
        Node(int v) { val = v; }
    }

    /** Approach 1 - DFS with a map. Time O(V + E), Space O(V). */
    static Node dfs(Node n) { return dfs(n, new HashMap<>()); }
    private static Node dfs(Node n, Map<Node, Node> copies) {
        if (n == null) return null;
        Node c = copies.get(n);
        if (c != null) return c;
        c = new Node(n.val);
        copies.put(n, c);                                   // register BEFORE recursing (cycles)
        for (Node nb : n.neighbors) c.neighbors.add(dfs(nb, copies));
        return c;
    }

    /** Approach 2 - BFS with a map. Time O(V + E), Space O(V). */
    static Node bfs(Node start) {
        if (start == null) return null;
        Map<Node, Node> copies = new HashMap<>();
        copies.put(start, new Node(start.val));
        Deque<Node> q = new ArrayDeque<>();
        q.add(start);
        while (!q.isEmpty()) {
            Node cur = q.poll();
            for (Node nb : cur.neighbors) {
                if (!copies.containsKey(nb)) { copies.put(nb, new Node(nb.val)); q.add(nb); }
                copies.get(cur).neighbors.add(copies.get(nb));
            }
        }
        return copies.get(start);
    }

    public static void main(String[] args) {
        if (dfs(null) != null || bfs(null) != null) throw new AssertionError("null");
        Random rnd = new Random(14);
        for (int t = 0; t < 500; t++) {
            Node g = randomConnected(rnd, 1 + rnd.nextInt(10));
            check(g, dfs(g));
            check(g, bfs(g));
        }
        System.out.println("LC 133: all approaches passed");
    }

    static Node randomConnected(Random rnd, int n) {
        Node[] v = new Node[n];
        for (int i = 0; i < n; i++) v[i] = new Node(i + 1);
        boolean[][] e = new boolean[n][n];
        for (int i = 1; i < n; i++) e[i][rnd.nextInt(i)] = true;          // spanning tree
        for (int k = 0; k < n; k++) { int a = rnd.nextInt(n), b = rnd.nextInt(n); if (a != b) e[a][b] = true; }
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
            if (e[i][j] && !v[i].neighbors.contains(v[j])) { v[i].neighbors.add(v[j]); v[j].neighbors.add(v[i]); }
        return v[0];
    }

    /** Same values and neighbour order everywhere, and no node shared with the original. */
    static void check(Node a, Node b) {
        Map<Node, Node> pair = new IdentityHashMap<>();
        Map<Node, Boolean> originals = new IdentityHashMap<>();
        Deque<Node[]> q = new ArrayDeque<>();
        q.add(new Node[]{a, b}); pair.put(a, b);
        while (!q.isEmpty()) {
            Node[] p = q.poll();
            originals.put(p[0], true);
            if (p[0].val != p[1].val || p[0].neighbors.size() != p[1].neighbors.size()) throw new AssertionError("shape");
            for (int i = 0; i < p[0].neighbors.size(); i++) {
                Node x = p[0].neighbors.get(i), y = p[1].neighbors.get(i);
                if (pair.containsKey(x)) { if (pair.get(x) != y) throw new AssertionError("wiring"); }
                else { pair.put(x, y); q.add(new Node[]{x, y}); }
            }
        }
        for (Node copy : pair.values()) if (originals.containsKey(copy)) throw new AssertionError("not a deep copy");
    }
}
