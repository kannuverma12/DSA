package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q174 | LeetCode 3532 - Path Existence Queries in a Graph I   [Medium]
 * Topics: Array, Hash Table, Binary Search, Union-Find, Graph
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3532 - Path Existence Queries in a Graph I)
 *   https://leetcode.com/problems/path-existence-queries-in-a-graph-i/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer n representing the number of nodes in a graph, labeled from 0 to n - 1.
 *
 *   You are also given an integer array nums of length n sorted in non-decreasing order, and an integer maxDiff.
 *
 *   An undirected edge exists between nodes i and j if the absolute difference between nums[i] and nums[j] is at most
 *   maxDiff (i.e., |nums[i] - nums[j]| <= maxDiff).
 *
 *   You are also given a 2D integer array queries. For each queries[i] = [u_i, v_i], determine whether there exists a path
 *   between nodes u_i and v_i.
 *
 *   Return a boolean array answer, where answer[i] is true if there exists a path between u_i and v_i in the i^th query
 *   and false otherwise.
 *
 *   Example 1:
 *
 *   Input: n = 2, nums = [1,3], maxDiff = 1, queries = [[0,0],[0,1]]
 *
 *   Output: [true,false]
 *
 *   Explanation:
 *
 *   - Query [0,0]: Node 0 has a trivial path to itself.
 *   - Query [0,1]: There is no edge between Node 0 and Node 1 because |nums[0] - nums[1]| = |1 - 3| = 2, which is greater
 *     than maxDiff.
 *
 *   - Thus, the final answer after processing all the queries is [true, false].
 *
 *   Example 2:
 *
 *   Input: n = 4, nums = [2,5,6,8], maxDiff = 2, queries = [[0,1],[0,2],[1,3],[2,3]]
 *
 *   Output: [false,false,true,true]
 *
 *   Explanation:
 *
 *   The resulting graph is:
 *
 *   [image on LeetCode]
 *
 *   - Query [0,1]: There is no edge between Node 0 and Node 1 because |nums[0] - nums[1]| = |2 - 5| = 3, which is greater
 *     than maxDiff.
 *
 *   - Query [0,2]: There is no edge between Node 0 and Node 2 because |nums[0] - nums[2]| = |2 - 6| = 4, which is greater
 *     than maxDiff.
 *
 *   - Query [1,3]: There is a path between Node 1 and Node 3 through Node 2 since |nums[1] - nums[2]| = |5 - 6| = 1 and
 *     |nums[2] - nums[3]| = |6 - 8| = 2, both of which are within maxDiff.
 *
 *   - Query [2,3]: There is an edge between Node 2 and Node 3 because |nums[2] - nums[3]| = |6 - 8| = 2, which is equal to
 *     maxDiff.
 *
 *   - Thus, the final answer after processing all the queries is [false, false, true, true].
 *
 *   Constraints:
 *
 *   - 1 <= n == nums.length <= 10^5
 *   - 0 <= nums[i] <= 10^5
 *   - nums is sorted in non-decreasing order.
 *   - 0 <= maxDiff <= 10^5
 *   - 1 <= queries.length <= 10^5
 *   - queries[i] == [u_i, v_i]
 *   - 0 <= u_i, v_i < n
 *
 * PROBLEM  (checked against the official statement above)
 *   n nodes 0..n-1 with values nums[] sorted in NON-DECREASING order and an integer maxDiff. There is an
 *   undirected edge between i and j iff |nums[i] - nums[j]| <= maxDiff. For each query [u, v] return whether a PATH
 *   exists between u and v.
 *   n=4, nums=[2,5,6,8], maxDiff=2, queries=[[0,1],[0,2],[1,3],[2,3]] -> [false,false,true,true]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the sortedness makes components CONTIGUOUS segments
 *   Because nums is sorted, if i and j (i < j) are connected then so is every pair of consecutive indices between
 *   them: any chain a - ... - b must "step over" each gap, and a gap nums[k+1] - nums[k] > maxDiff cannot be
 *   bridged by ANY edge (an edge spanning it would have difference >= that gap). So the graph is just
 *   "adjacent indices are linked iff nums[k+1] - nums[k] <= maxDiff": components are runs of consecutive indices.
 *   Assign a component id by scanning once; a query is `id[u] == id[v]`. O(n + q).
 *   (A general-graph DSU over all O(n^2) edges is the unnecessary alternative.)
 *
 * STEP 2: EDGE CASES
 *   - u == v -> true ; a single node ; maxDiff = 0 with duplicate values (equal values connect)
 *   - queries may list u > v ; a huge maxDiff -> one component
 *   - values may be large (compare differences, avoid overflow with long)
 */
public class Q174_LC3532_PathExistenceQueriesInAGraphI {

    // APPROACH 1: Brute force - build the full graph (all pairs) and BFS per query.
    // Time O(n^2 + q * (n^2))   Space O(n^2)
    static boolean[] bfsPerQuery(int n, int[] nums, int maxDiff, int[][] queries) {
        boolean[] ans = new boolean[queries.length];
        for (int qi = 0; qi < queries.length; qi++) {
            boolean[] seen = new boolean[n];
            Deque<Integer> q = new ArrayDeque<>();
            q.add(queries[qi][0]);
            seen[queries[qi][0]] = true;
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v = 0; v < n; v++) if (!seen[v] && Math.abs((long) nums[u] - nums[v]) <= maxDiff) { seen[v] = true; q.add(v); }
            }
            ans[qi] = seen[queries[qi][1]];
        }
        return ans;
    }

    // APPROACH 2: Union-Find over ADJACENT indices only (valid because nums is sorted).
    // Time O(n alpha + q)   Space O(n)
    static boolean[] unionFindAdjacent(int n, int[] nums, int maxDiff, int[][] queries) {
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (int i = 0; i + 1 < n; i++) if ((long) nums[i + 1] - nums[i] <= maxDiff) parent[find(parent, i)] = find(parent, i + 1);
        boolean[] ans = new boolean[queries.length];
        for (int i = 0; i < queries.length; i++) ans[i] = find(parent, queries[i][0]) == find(parent, queries[i][1]);
        return ans;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    // APPROACH 3 (OPTIMAL): One left-to-right scan assigns a component id; queries compare ids in O(1).
    // Time O(n + q)   Space O(n)
    static boolean[] componentIds(int n, int[] nums, int maxDiff, int[][] queries) {
        int[] id = new int[n];
        for (int i = 1; i < n; i++) id[i] = id[i - 1] + ((long) nums[i] - nums[i - 1] > maxDiff ? 1 : 0);
        boolean[] ans = new boolean[queries.length];
        for (int i = 0; i < queries.length; i++) ans[i] = id[queries[i][0]] == id[queries[i][1]];
        return ans;
    }

    /*
     * TIPS & TRICKS
     *  - Edges defined by a DISTANCE threshold on SORTED values => connectivity is decided by ADJACENT gaps only;
     *    components are contiguous ranges. Look for this "sorted + threshold" structure before building a graph.
     *  - Component labelling by a linear scan + O(1) query compare beats DSU here.
     *  - Part II of this contest series adds shortest-path queries (binary search over jumps / greedy hopping).
     *  - Related: 2055 Plates Between Candles (prefix structure), 1101 (Q229 DSU by time), 128 (Q006), 1202,
     *    2092, 547 (Q099).
     */

    public static void main(String[] args) {
        int[] ns = {2, 4, 1, 5, 3};
        int[][] nums = {{1, 3}, {2, 5, 6, 8}, {7}, {1, 1, 1, 2, 10}, {1, 4, 7}};
        int[] maxDiff = {1, 2, 0, 0, 3};
        int[][][] queries = {{{0, 0}, {0, 1}}, {{0, 1}, {0, 2}, {1, 3}, {2, 3}}, {{0, 0}}, {{0, 2}, {2, 3}, {3, 4}, {1, 0}}, {{0, 1}, {1, 2}, {0, 2}}};
        boolean[][] e = {{true, false}, {false, false, true, true}, {true}, {true, false, false, true}, {true, true, true}};
        for (int i = 0; i < ns.length; i++) {
            ck("bfsPerQuery", e[i], bfsPerQuery(ns[i], nums[i], maxDiff[i], queries[i]));
            ck("unionFindAdjacent", e[i], unionFindAdjacent(ns[i], nums[i], maxDiff[i], queries[i]));
            ck("componentIds", e[i], componentIds(ns[i], nums[i], maxDiff[i], queries[i]));
        }
        System.out.println("LC 3532: all approaches passed");
    }

    private static void ck(String n, boolean[] e, boolean[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
