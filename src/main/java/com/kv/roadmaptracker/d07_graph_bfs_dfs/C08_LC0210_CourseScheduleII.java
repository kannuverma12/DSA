package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Core 8 of 9

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q037 | LeetCode 210 - Course Schedule II   [Medium]
 * Topics: DFS, BFS, Graph, Topological Sort
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 210 - Course Schedule II)
 *   https://leetcode.com/problems/course-schedule-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There are a total of numCourses courses you have to take, labeled from 0 to numCourses - 1. You are given an array
 *   prerequisites where prerequisites[i] = [a_i, b_i] indicates that you must take course b_i first if you want to take
 *   course a_i.
 *
 *   - For example, the pair [0, 1], indicates that to take course 0 you have to first take course 1.
 *
 *   Return the ordering of courses you should take to finish all courses. If there are many valid answers, return any of
 *   them. If it is impossible to finish all courses, return an empty array.
 *
 *   Example 1:
 *
 *   Input: numCourses = 2, prerequisites = [[1,0]]
 *   Output: [0,1]
 *   Explanation: There are a total of 2 courses to take. To take course 1 you should have finished course 0. So the
 *   correct course order is [0,1].
 *
 *   Example 2:
 *
 *   Input: numCourses = 4, prerequisites = [[1,0],[2,0],[3,1],[3,2]]
 *   Output: [0,2,1,3]
 *   Explanation: There are a total of 4 courses to take. To take course 3 you should have finished both courses 1 and 2.
 *   Both courses 1 and 2 should be taken after you finished course 0.
 *   So one correct course order is [0,1,2,3]. Another correct ordering is [0,2,1,3].
 *
 *   Example 3:
 *
 *   Input: numCourses = 1, prerequisites = []
 *   Output: [0]
 *
 *   Constraints:
 *
 *   - 1 <= numCourses <= 2000
 *   - 0 <= prerequisites.length <= numCourses * (numCourses - 1)
 *   - prerequisites[i].length == 2
 *   - 0 <= a_i, b_i < numCourses
 *   - a_i != b_i
 *   - All the pairs [a_i, b_i] are distinct.
 *
 * PROBLEM
 *   numCourses labelled 0..n-1; prerequisites[i] = [a, b] means take b BEFORE a (edge b -> a).
 *   Return ANY valid order to finish all courses, or an empty array if there is a cycle.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- TOPOLOGICAL SORT
 *   "Order tasks with dependencies" / "is there a cycle in a directed graph" => topological sort.
 *   Two standard engines:
 *     (a) KAHN'S (BFS): repeatedly take nodes with indegree 0; reduce neighbours' indegree.
 *         If we output fewer than n nodes -> cycle.
 *     (b) DFS with 3 colours (0 = unvisited, 1 = on current path, 2 = done): meeting a node with
 *         colour 1 means a back edge = cycle. Append a node AFTER its descendants; reverse at the end.
 *
 * STEP 2: EDGE CASES
 *   - no prerequisites -> any order (0..n-1)
 *   - cycle (including self loop [1,1]) -> []
 *   - disconnected components ; duplicate edges (indegree counts them, stays consistent)
 *   - n = 1
 */
public class C08_LC0210_CourseScheduleII {

    private static List<Integer>[] build(int n, int[][] pre) {
        @SuppressWarnings("unchecked")
        List<Integer>[] g = new List[n];
        for (int i = 0; i < n; i++) g[i] = new ArrayList<>();
        for (int[] p : pre) g[p[1]].add(p[0]);
        return g;
    }

    // APPROACH 1 (OPTIMAL, iterative): Kahn's algorithm.
    // Time O(V + E)   Space O(V + E)
    static int[] kahn(int n, int[][] pre) {
        List<Integer>[] g = build(n, pre);
        int[] indeg = new int[n];
        for (int[] p : pre) indeg[p[0]]++;
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);
        int[] order = new int[n];
        int idx = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            order[idx++] = u;
            for (int v : g[u]) if (--indeg[v] == 0) q.add(v);
        }
        return idx == n ? order : new int[0];
    }

    // APPROACH 2 (OPTIMAL, recursive): DFS with three colours; post-order reversed.
    // Time O(V + E)   Space O(V + E) incl. recursion depth
    static int[] dfs(int n, int[][] pre) {
        List<Integer>[] g = build(n, pre);
        int[] color = new int[n];
        int[] order = new int[n];
        int[] pos = {n - 1};                      // fill from the back: post-order reversed
        for (int i = 0; i < n; i++) if (color[i] == 0 && !visit(i, g, color, order, pos)) return new int[0];
        return order;
    }

    private static boolean visit(int u, List<Integer>[] g, int[] color, int[] order, int[] pos) {
        color[u] = 1;
        for (int v : g[u]) {
            if (color[v] == 1) return false;                              // back edge -> cycle
            if (color[v] == 0 && !visit(v, g, color, order, pos)) return false;
        }
        color[u] = 2;
        order[pos[0]--] = u;
        return true;
    }

    /*
     * TIPS & TRICKS
     *  - Edge direction: [a, b] "b before a" => edge b -> a. Draw one example to avoid flipping it.
     *  - Kahn = easy to explain, detects cycles via count; DFS = needs 3 states (2 states miss cycles
     *    vs. cross edges).
     *  - Need the LEXICOGRAPHICALLY smallest order? Replace the queue with a min-heap (269, 1203).
     *  - Related: 207 (just feasibility), 269 Alien Dictionary, 310 Min Height Trees (peel leaves,
     *    Kahn on an undirected graph), 802, 1136, 2115, 444 Sequence Reconstruction.
     */

    static boolean valid(int n, int[][] pre, int[] order) {
        if (order.length != n) return false;
        int[] pos = new int[n];
        boolean[] seen = new boolean[n];
        for (int i = 0; i < n; i++) { if (order[i] < 0 || order[i] >= n || seen[order[i]]) return false; seen[order[i]] = true; pos[order[i]] = i; }
        for (int[] p : pre) if (pos[p[1]] > pos[p[0]]) return false;
        return true;
    }

    public static void main(String[] args) {
        int[] ns = {2, 4, 1, 2, 3, 3, 5};
        int[][][] pres = {{{1, 0}}, {{1, 0}, {2, 0}, {3, 1}, {3, 2}}, {}, {{1, 0}, {0, 1}}, {{1, 1}, {1, 2}}, {{0, 1}, {0, 1}, {1, 2}}, {{1, 0}, {2, 1}, {3, 2}, {4, 3}}};
        boolean[] ok = {true, true, true, false, false, true, true};
        for (int i = 0; i < ns.length; i++) {
            int[] a = kahn(ns[i], pres[i]), b = dfs(ns[i], pres[i]);
            if (ok[i]) {
                if (!valid(ns[i], pres[i], a)) throw new AssertionError("kahn invalid " + Arrays.toString(a));
                if (!valid(ns[i], pres[i], b)) throw new AssertionError("dfs invalid " + Arrays.toString(b));
            } else if (a.length != 0 || b.length != 0) throw new AssertionError("cycle should give empty");
        }
        System.out.println("LC 210: all approaches passed");
    }
}
