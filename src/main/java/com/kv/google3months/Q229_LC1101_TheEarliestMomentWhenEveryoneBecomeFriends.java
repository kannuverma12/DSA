package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q229 | LeetCode 1101 - The Earliest Moment When Everyone Become Friends   [Medium]   (premium problem)
 * Topics: Array, Union-Find, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1101 - The Earliest Moment When Everyone Become Friends)
 *   https://leetcode.com/problems/the-earliest-moment-when-everyone-become-friends/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   (LeetCode Premium - the statement is not publicly viewable; see the PROBLEM summary below.)
 *
 * PROBLEM
 *   n people labelled 0..n-1 and logs[i] = [timestamp, x, y]: at `timestamp` x and y become friends (friendship is
 *   symmetric and TRANSITIVE - a friend of a friend is a friend). Return the EARLIEST timestamp at which everyone is
 *   acquainted with everyone (all in one group), or -1.
 *   n=6, logs=[[20190101,0,1],[20190104,3,4],[20190107,2,3],[20190211,1,5],[20190224,2,4],[20190301,0,3],[20190312,1,2],[20190322,4,5]] -> 20190301
 *
 * STEP 1: RECOGNISE THE PATTERN  -- UNION-FIND over time-ordered edges (Kruskal's idea: connect until ONE component)
 *   Logs may be UNSORTED, so SORT by timestamp first. Process edges in time order with a DSU and a component counter that
 *   starts at n and decreases on every union that merges two different components. The moment the counter reaches 1 is the
 *   answer. (Equivalent: the weight of the last edge of a minimum spanning tree = the bottleneck.)
 *   Brute force: for every prefix of the sorted logs run a BFS to test connectivity - O(L * (n + L)).
 *
 * STEP 2: EDGE CASES
 *   - never all connected -> -1 ; n = 1 -> 0 conventionally (already everyone knows everyone; LeetCode constraints n >= 2)
 *   - duplicate edges and edges inside an existing group (no merge -> counter unchanged)
 *   - unsorted logs ; several logs at the same timestamp (the answer is that timestamp)
 */
public class Q229_LC1101_TheEarliestMomentWhenEveryoneBecomeFriends {

    // APPROACH 1: Brute force - after each log (in time order) BFS the graph built so far.
    // Time O(L * (n + L))   Space O(n + L)
    static int bruteForce(int[][] logs, int n) {
        int[][] ls = logs.clone();
        Arrays.sort(ls, (a, b) -> Integer.compare(a[0], b[0]));
        for (int upto = 1; upto <= ls.length; upto++) {
            @SuppressWarnings("unchecked")
            java.util.List<Integer>[] g = new java.util.List[n];
            for (int i = 0; i < n; i++) g[i] = new java.util.ArrayList<>();
            for (int i = 0; i < upto; i++) { g[ls[i][1]].add(ls[i][2]); g[ls[i][2]].add(ls[i][1]); }
            boolean[] seen = new boolean[n];
            Deque<Integer> q = new ArrayDeque<>();
            q.add(0);
            seen[0] = true;
            int count = 1;
            while (!q.isEmpty()) { int u = q.poll(); for (int v : g[u]) if (!seen[v]) { seen[v] = true; count++; q.add(v); } }
            if (count == n) return ls[upto - 1][0];
        }
        return -1;
    }

    // APPROACH 2 (OPTIMAL): Sort by time + Union-Find with a component counter.
    // Time O(L log L + L alpha(n))   Space O(n)
    static int unionFind(int[][] logs, int n) {
        int[][] ls = logs.clone();
        Arrays.sort(ls, (a, b) -> Integer.compare(a[0], b[0]));
        int[] parent = new int[n], size = new int[n];
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
        int components = n;
        if (components == 1) return 0;
        for (int[] log : ls) {
            int a = find(parent, log[1]), b = find(parent, log[2]);
            if (a == b) continue;
            if (size[a] < size[b]) { int t = a; a = b; b = t; }
            parent[b] = a;
            size[a] += size[b];
            if (--components == 1) return log[0];
        }
        return -1;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    /*
     * TIPS & TRICKS
     *  - "Earliest time when everything becomes connected" => sort events by time, union, stop when components == 1.
     *    This is Kruskal with early exit. Same family: 1631 (Q080, bottleneck DSA), 778 (Q070), 1584 (Q168), 1202.
     *  - Component counting with DSU: start at n, decrement per successful union.
     *  - Do not assume the logs are sorted. Union by size + path compression keeps it near-linear.
     *  - Related: Q099 547, Q103 261, Q050 721, Q220 990, 684 Redundant Connection, 1319, 2092 Find All People With Secret.
     */

    public static void main(String[] args) {
        int[][] logs1 = {{20190101, 0, 1}, {20190104, 3, 4}, {20190107, 2, 3}, {20190211, 1, 5}, {20190224, 2, 4}, {20190301, 0, 3}, {20190312, 1, 2}, {20190322, 4, 5}};
        int[][] logs2 = {{0, 2, 0}, {1, 0, 1}, {3, 0, 3}, {4, 1, 2}, {7, 3, 1}};
        int[][] logs3 = {{1, 0, 1}, {2, 2, 3}};
        int[][] logs4 = {{5, 0, 1}, {5, 1, 2}, {5, 2, 3}};
        int[][] logs5 = {{9, 1, 2}, {2, 0, 1}, {4, 0, 2}};
        int[][][] logs = {logs1, logs2, logs3, logs4, logs5};
        int[] ns = {6, 4, 4, 4, 3};
        int[] e = {20190301, 3, -1, 5, 4};
        for (int i = 0; i < logs.length; i++) {
            ck("bruteForce", e[i], bruteForce(logs[i], ns[i]));
            ck("unionFind", e[i], unionFind(logs[i], ns[i]));
        }
        System.out.println("LC 1101: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
