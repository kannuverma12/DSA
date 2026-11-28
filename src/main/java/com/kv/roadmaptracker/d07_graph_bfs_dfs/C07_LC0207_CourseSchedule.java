package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Core 7 of 9

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q040 | LeetCode 207 - Course Schedule   [Medium]
 * Topics: DFS, BFS, Graph, Topological Sort, Cycle Detection
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 207 - Course Schedule)
 *   https://leetcode.com/problems/course-schedule/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There are a total of numCourses courses you have to take, labeled from 0 to numCourses - 1. You are given an array
 *   prerequisites where prerequisites[i] = [a_i, b_i] indicates that you must take course b_i first if you want to take
 *   course a_i.
 *
 *   - For example, the pair [0, 1], indicates that to take course 0 you have to first take course 1.
 *
 *   Return true if you can finish all courses. Otherwise, return false.
 *
 *   Example 1:
 *
 *   Input: numCourses = 2, prerequisites = [[1,0]]
 *   Output: true
 *   Explanation: There are a total of 2 courses to take.
 *   To take course 1 you should have finished course 0. So it is possible.
 *
 *   Example 2:
 *
 *   Input: numCourses = 2, prerequisites = [[1,0],[0,1]]
 *   Output: false
 *   Explanation: There are a total of 2 courses to take.
 *   To take course 1 you should have finished course 0, and to take course 0 you should also have finished course 1. So it
 *   is impossible.
 *
 *   Constraints:
 *
 *   - 1 <= numCourses <= 2000
 *   - 0 <= prerequisites.length <= 5000
 *   - prerequisites[i].length == 2
 *   - 0 <= a_i, b_i < numCourses
 *   - All the pairs prerequisites[i] are unique.
 *
 * PROBLEM
 *   numCourses and prerequisites[i] = [a, b] (take b before a). Can you finish all courses?
 *   <=> Is the directed graph b -> a ACYCLIC?
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Can all tasks be completed given dependencies" = "does the directed graph have a cycle?".
 *   (This is the feasibility half of LC 210; see Q037 for returning the order.)
 *   Three ways to detect a cycle in a directed graph:
 *     (a) Kahn: peel indegree-0 nodes; if some remain -> cycle
 *     (b) DFS 3-colour (white/grey/black): reaching a GREY node = back edge = cycle
 *     (c) DFS with a "recursion stack" boolean array (same as grey) + visited memo
 *
 * STEP 2: EDGE CASES
 *   - no edges ; self loop [0,0] ; 2-cycle ; long chain (deep recursion) ; duplicate edges
 *   - disconnected graph: start DFS from EVERY node
 *   - undirected cycle detection is different (parent check / union-find) - this is DIRECTED
 */
public class C07_LC0207_CourseSchedule {

    private static List<Integer>[] graph(int n, int[][] pre) {
        @SuppressWarnings("unchecked")
        List<Integer>[] g = new List[n];
        for (int i = 0; i < n; i++) g[i] = new ArrayList<>();
        for (int[] p : pre) g[p[1]].add(p[0]);
        return g;
    }

    // APPROACH 1: Kahn's algorithm (BFS on indegrees).
    // Time O(V + E)   Space O(V + E)
    static boolean kahn(int n, int[][] pre) {
        List<Integer>[] g = graph(n, pre);
        int[] indeg = new int[n];
        for (int[] p : pre) indeg[p[0]]++;
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);
        int done = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            done++;
            for (int v : g[u]) if (--indeg[v] == 0) q.add(v);
        }
        return done == n;
    }

    // APPROACH 2: DFS with colours (0 white, 1 grey = on current path, 2 black = fully explored).
    // Time O(V + E)   Space O(V + E)
    static boolean dfsColors(int n, int[][] pre) {
        List<Integer>[] g = graph(n, pre);
        int[] color = new int[n];
        for (int i = 0; i < n; i++) if (color[i] == 0 && hasCycle(i, g, color)) return false;
        return true;
    }

    private static boolean hasCycle(int u, List<Integer>[] g, int[] color) {
        color[u] = 1;
        for (int v : g[u]) {
            if (color[v] == 1) return true;
            if (color[v] == 0 && hasCycle(v, g, color)) return true;
        }
        color[u] = 2;
        return false;
    }

    // APPROACH 3: Iterative DFS (explicit stack) - avoids StackOverflow on 1e5-long chains.
    // Time O(V + E)   Space O(V + E)
    static boolean dfsIterative(int n, int[][] pre) {
        List<Integer>[] g = graph(n, pre);
        int[] color = new int[n];
        int[] next = new int[n];                      // next neighbour index to explore per node
        for (int s = 0; s < n; s++) {
            if (color[s] != 0) continue;
            Deque<Integer> st = new ArrayDeque<>();
            st.push(s);
            color[s] = 1;
            while (!st.isEmpty()) {
                int u = st.peek();
                if (next[u] < g[u].size()) {
                    int v = g[u].get(next[u]++);
                    if (color[v] == 1) return false;
                    if (color[v] == 0) { color[v] = 1; st.push(v); }
                } else { color[u] = 2; st.pop(); }
            }
        }
        return true;
    }

    /*
     * TIPS & TRICKS
     *  - Directed cycle detection => colours/Kahn. Undirected => union-find or parent-tracking DFS.
     *  - "grey" means ON THE CURRENT RECURSION PATH; "black" is finished - reaching black is fine.
     *  - Kahn gives you the order as a bonus (210); DFS is shorter to write for feasibility only.
     *  - Related: 210, 802 Find Eventual Safe States, 269, 310, 1462, 1557, 2050 Parallel Courses III.
     */

    public static void main(String[] args) {
        int[] ns = {2, 2, 1, 1, 4, 3, 5};
        int[][][] pres = {{{1, 0}}, {{1, 0}, {0, 1}}, {}, {{0, 0}}, {{1, 0}, {2, 1}, {3, 2}, {1, 3}}, {{0, 1}, {1, 2}}, {{1, 0}, {2, 0}, {3, 1}, {3, 2}, {4, 3}}};
        boolean[] e = {true, false, true, false, false, true, true};
        for (int i = 0; i < ns.length; i++) {
            ck("kahn", e[i], kahn(ns[i], pres[i]));
            ck("dfsColors", e[i], dfsColors(ns[i], pres[i]));
            ck("dfsIterative", e[i], dfsIterative(ns[i], pres[i]));
        }
        System.out.println("LC 207: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
