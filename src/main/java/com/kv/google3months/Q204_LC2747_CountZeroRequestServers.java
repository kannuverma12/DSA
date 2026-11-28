package com.kv.google3months;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q204 | LeetCode 2747 - Count Zero Request Servers   [Medium]
 * Topics: Array, Hash Table, Sliding Window, Sorting, Offline Queries
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2747 - Count Zero Request Servers)
 *   https://leetcode.com/problems/count-zero-request-servers/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer n denoting the total number of servers and a 2D 0-indexed integer array logs, where logs[i] =
 *   [server_id, time] denotes that the server with id server_id received a request at time time.
 *
 *   You are also given an integer x and a 0-indexed integer array queries.
 *
 *   Return a 0-indexed integer array arr of length queries.length where arr[i] represents the number of servers that did
 *   not receive any requests during the time interval [queries[i] - x, queries[i]].
 *
 *   Note that the time intervals are inclusive.
 *
 *   Example 1:
 *
 *   Input: n = 3, logs = [[1,3],[2,6],[1,5]], x = 5, queries = [10,11]
 *   Output: [1,2]
 *   Explanation:
 *   For queries[0]: The servers with ids 1 and 2 get requests in the duration of [5, 10]. Hence, only server 3 gets zero
 *   requests.
 *   For queries[1]: Only the server with id 2 gets a request in duration of [6,11]. Hence, the servers with ids 1 and 3
 *   are the only servers that do not receive any requests during that time period.
 *
 *   Example 2:
 *
 *   Input: n = 3, logs = [[2,4],[2,1],[1,2],[3,1]], x = 2, queries = [3,4]
 *   Output: [0,1]
 *   Explanation:
 *   For queries[0]: All servers get at least one request in the duration of [1, 3].
 *   For queries[1]: Only server with id 3 gets no request in the duration [2,4].
 *
 *   Constraints:
 *
 *   - 1 <= n <= 10^5
 *   - 1 <= logs.length <= 10^5
 *   - 1 <= queries.length <= 10^5
 *   - logs[i].length == 2
 *   - 1 <= logs[i][0] <= n
 *   - 1 <= logs[i][1] <= 10^6
 *   - 1 <= x <= 10^5
 *   - x < queries[i] <= 10^6
 *
 * PROBLEM
 *   n servers (1..n), logs[i] = [serverId, time] (a request received at `time`), an integer x, and queries[]. For each
 *   queries[i] return the number of servers that received NO requests in the time interval [queries[i] - x, queries[i]]
 *   (inclusive).   n=3, logs=[[1,3],[2,6],[1,5]], x=5, queries=[10,11] -> [1,2]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- OFFLINE queries + a SLIDING WINDOW over time
 *   Each query is a window [q - x, q] of fixed LENGTH x. If we answer the queries in INCREASING order of q, both window
 *   ends move monotonically to the right, so a classic two-pointer sliding window over the logs SORTED BY TIME works:
 *     - add logs with time <= q (their server's count++ ; when it goes 0 -> 1 the number of ACTIVE servers grows)
 *     - remove logs with time < q - x (count-- ; when it returns to 0 the number of active servers shrinks)
 *     - answer = n - activeServers
 *   Queries arrive in any order, so sort them while remembering their original indices ("offline" processing).
 *
 * STEP 2: EDGE CASES
 *   - several logs of the same server inside the window (count per server, not a boolean)
 *   - duplicate query values ; queries smaller than every log time (answer n)
 *   - window start q - x may be negative ; both ends are INCLUSIVE
 *   - answer for each query is independent of the others - restore the original order at the end
 */
public class Q204_LC2747_CountZeroRequestServers {

    // APPROACH 1: Brute force - for each query scan all logs, collect the servers seen in the window.
    // Time O(q * L)   Space O(n)
    static int[] bruteForce(int n, int[][] logs, int x, int[] queries) {
        int[] ans = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            Set<Integer> active = new HashSet<>();
            for (int[] log : logs) if (log[1] >= queries[i] - x && log[1] <= queries[i]) active.add(log[0]);
            ans[i] = n - active.size();
        }
        return ans;
    }

    // APPROACH 2 (OPTIMAL): Sort logs by time, sort queries (keep indices), slide a window with per-server counters.
    // Time O(L log L + q log q)   Space O(n + L)
    static int[] offlineSlidingWindow(int n, int[][] logs, int x, int[] queries) {
        int[][] ls = logs.clone();
        Arrays.sort(ls, (a, b) -> a[1] - b[1]);
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> queries[a] - queries[b]);
        Map<Integer, Integer> count = new HashMap<>();
        int add = 0, remove = 0;                                            // pointers into the sorted logs
        int[] ans = new int[queries.length];
        for (int idx : order) {
            int q = queries[idx];
            while (add < ls.length && ls[add][1] <= q) count.merge(ls[add++][0], 1, Integer::sum);      // enter the window
            while (remove < ls.length && ls[remove][1] < q - x) {                                         // leave the window
                if (count.merge(ls[remove][0], -1, Integer::sum) == 0) count.remove(ls[remove][0]);
                remove++;
            }
            ans[idx] = n - count.size();
        }
        return ans;
    }

    /*
     * TIPS & TRICKS
     *  - Many range/window queries with MONOTONE ends => process them OFFLINE: sort queries (remember indices) and
     *    sweep with two pointers. Typical for "for each query count X in [q - x, q]".
     *  - Count per key with a HashMap; the NUMBER OF KEYS with a positive count is map.size() (remove keys at 0).
     *  - Remember the answer array is indexed by the ORIGINAL query position.
     *  - Related: 1851 Minimum Interval to Include Each Query (offline + heap), 2251 Number of Flowers in Full Bloom, 220
     *    (Q112), 3 (Q001), 1438, 1488, 2402 (Q044), 1353 (Q126).
     */

    public static void main(String[] args) {
        int[] ns = {3, 3, 5, 2};
        int[][][] logs = {{{1, 3}, {2, 6}, {1, 5}}, {{2, 4}, {2, 1}, {1, 2}, {3, 1}}, {}, {{1, 1}, {1, 1}, {2, 100}}};
        int[] xs = {5, 2, 3, 0};
        int[][] queries = {{10, 11}, {3, 4}, {5, 6}, {1, 100, 50}};
        int[][] e = {{1, 2}, {0, 1}, {5, 5}, {1, 1, 2}};
        for (int i = 0; i < ns.length; i++) {
            ck("bruteForce", e[i], bruteForce(ns[i], logs[i], xs[i], queries[i]));
            ck("offlineSlidingWindow", e[i], offlineSlidingWindow(ns[i], logs[i], xs[i], queries[i]));
        }
        Random rnd = new Random(4);
        for (int it = 0; it < 1000; it++) {
            int n = 1 + rnd.nextInt(6);
            int[][] lg = new int[rnd.nextInt(15)][];
            for (int i = 0; i < lg.length; i++) lg[i] = new int[] {1 + rnd.nextInt(n), rnd.nextInt(30)};
            int[] qs = new int[1 + rnd.nextInt(8)];
            for (int i = 0; i < qs.length; i++) qs[i] = rnd.nextInt(35);
            int x = rnd.nextInt(10);
            ck("random", bruteForce(n, lg, x, qs), offlineSlidingWindow(n, lg, x, qs));
        }
        System.out.println("LC 2747: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
