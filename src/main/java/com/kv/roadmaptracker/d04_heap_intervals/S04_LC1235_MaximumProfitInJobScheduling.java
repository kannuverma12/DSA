package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Stretch 4 of 4

import java.util.Arrays;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q079 | LeetCode 1235 - Maximum Profit in Job Scheduling   [Hard]
 * Topics: Array, Binary Search, Dynamic Programming, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1235 - Maximum Profit in Job Scheduling)
 *   https://leetcode.com/problems/maximum-profit-in-job-scheduling/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   We have n jobs, where every job is scheduled to be done from startTime[i] to endTime[i], obtaining a profit of
 *   profit[i].
 *
 *   You're given the startTime, endTime and profit arrays, return the maximum profit you can take such that there are no
 *   two jobs in the subset with overlapping time range.
 *
 *   If you choose a job that ends at time X you will be able to start another job that starts at time X.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: startTime = [1,2,3,3], endTime = [3,4,5,6], profit = [50,10,40,70]
 *   Output: 120
 *   Explanation: The subset chosen is the first and fourth job.
 *   Time range [1-3]+[3-6] , we get profit of 120 = 50 + 70.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: startTime = [1,2,3,4,6], endTime = [3,5,10,6,9], profit = [20,20,100,70,60]
 *   Output: 150
 *   Explanation: The subset chosen is the first, fourth and fifth job.
 *   Profit obtained 150 = 20 + 70 + 60.
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: startTime = [1,1,1], endTime = [2,3,4], profit = [5,6,4]
 *   Output: 6
 *
 *   Constraints:
 *
 *   - 1 <= startTime.length == endTime.length == profit.length <= 5 * 10^4
 *   - 1 <= startTime[i] < endTime[i] <= 10^9
 *   - 1 <= profit[i] <= 10^4
 *
 * PROBLEM
 *   Jobs with startTime[i], endTime[i], profit[i]. Pick NON-OVERLAPPING jobs (a job may start exactly
 *   when another ends) to maximise total profit.
 *   start=[1,2,3,3], end=[3,4,5,6], profit=[50,10,40,70] -> 120 (jobs 0 and 3)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- WEIGHTED INTERVAL SCHEDULING (take / skip DP)
 *   Sort jobs by END time. dp[i] = best profit using the first i jobs:
 *        dp[i] = max( dp[i-1]                           (skip job i)
 *                   , profit[i] + dp[p(i)] )            (take job i; p(i) = last job ending <= start[i])
 *   p(i) is found with BINARY SEARCH over the sorted end times. (Unweighted version = plain greedy.)
 *   Top-down view: sort by START, f(i) = max(f(i+1), profit[i] + f(next job starting >= end[i])).
 *
 * STEP 2: EDGE CASES
 *   - single job ; all overlapping (answer = max profit) ; none overlapping (sum)
 *   - job ending EXACTLY when another starts is compatible (<=)
 *   - ties in end time ; long totals (profit up to 5*10^4 * 5*10^4 -> int overflows at 2.5e9)
 */
public class S04_LC1235_MaximumProfitInJobScheduling {

    // APPROACH 1: Plain recursion on jobs sorted by start (take / skip) - exponential.
    // Time O(2^n)   Space O(n)
    static long recursion(int[] s, int[] e, int[] p) {
        int[][] jobs = sortedByStart(s, e, p);
        return rec(jobs, 0);
    }

    private static long rec(int[][] jobs, int i) {
        if (i == jobs.length) return 0;
        int next = i + 1;
        while (next < jobs.length && jobs[next][0] < jobs[i][1]) next++;       // first compatible job (linear scan)
        return Math.max(rec(jobs, i + 1), jobs[i][2] + rec(jobs, next));
    }

    // APPROACH 2: Top-down memo + binary search for the next compatible job.
    // Time O(n log n)   Space O(n)
    static long memoBinarySearch(int[] s, int[] e, int[] p) {
        int[][] jobs = sortedByStart(s, e, p);
        long[] memo = new long[jobs.length + 1];
        Arrays.fill(memo, -1);
        return top(jobs, 0, memo);
    }

    private static long top(int[][] jobs, int i, long[] memo) {
        if (i == jobs.length) return 0;
        if (memo[i] != -1) return memo[i];
        int lo = i + 1, hi = jobs.length;                                       // first index with start >= end[i]
        while (lo < hi) { int mid = lo + (hi - lo) / 2; if (jobs[mid][0] >= jobs[i][1]) hi = mid; else lo = mid + 1; }
        return memo[i] = Math.max(top(jobs, i + 1, memo), jobs[i][2] + top(jobs, lo, memo));
    }

    // APPROACH 3 (OPTIMAL, bottom-up): sort by end, dp over a sorted array of end times + binary search.
    // Time O(n log n)   Space O(n)
    static long dpByEnd(int[] s, int[] e, int[] p) {
        int n = s.length;
        int[][] jobs = new int[n][];
        for (int i = 0; i < n; i++) jobs[i] = new int[] {s[i], e[i], p[i]};
        Arrays.sort(jobs, (a, b) -> a[1] - b[1]);
        long[] dp = new long[n + 1];                                            // dp[i] = best using first i jobs
        int[] ends = new int[n];
        for (int i = 0; i < n; i++) ends[i] = jobs[i][1];
        for (int i = 1; i <= n; i++) {
            int[] job = jobs[i - 1];
            int lo = 0, hi = i - 1;                                             // count of earlier jobs with end <= start
            while (lo < hi) { int mid = lo + (hi - lo) / 2; if (ends[mid] <= job[0]) lo = mid + 1; else hi = mid; }
            dp[i] = Math.max(dp[i - 1], dp[lo] + job[2]);
        }
        return dp[n];
    }

    // APPROACH 4: TreeMap "best profit up to time t" (floorEntry gives the best compatible result).
    // Time O(n log n)   Space O(n)
    static long treeMap(int[] s, int[] e, int[] p) {
        int n = s.length;
        int[][] jobs = new int[n][];
        for (int i = 0; i < n; i++) jobs[i] = new int[] {s[i], e[i], p[i]};
        Arrays.sort(jobs, (a, b) -> a[1] - b[1]);
        TreeMap<Integer, Long> best = new TreeMap<>();
        best.put(0, 0L);
        for (int[] j : jobs) {
            long cand = best.floorEntry(j[0]).getValue() + j[2];
            if (cand > best.lastEntry().getValue()) best.put(j[1], cand);
        }
        return best.lastEntry().getValue();
    }

    private static int[][] sortedByStart(int[] s, int[] e, int[] p) {
        int[][] jobs = new int[s.length][];
        for (int i = 0; i < s.length; i++) jobs[i] = new int[] {s[i], e[i], p[i]};
        Arrays.sort(jobs, (a, b) -> a[0] - b[0]);
        return jobs;
    }

    /*
     * TIPS & TRICKS
     *  - Weighted interval scheduling: sort by END, dp[i] = max(skip, profit + dp[last compatible]);
     *    last compatible via binary search (upper_bound on end times).
     *  - Unweighted: greedy by earliest end (435, 452). Weighted needs DP.
     *  - Compatible condition `end <= start` allows back-to-back jobs.
     *  - Use long for the profit total.
     *  - Related: 2054 Two Best Non-Overlapping Events, 1353, 646, 435, 3414 (this list), 740 Delete and Earn.
     */

    public static void main(String[] args) {
        int[][] st = {{1, 2, 3, 3}, {1, 2, 3, 4, 6}, {1, 1, 1}, {1}, {1, 3, 5}, {1, 2, 3}};
        int[][] en = {{3, 4, 5, 6}, {3, 5, 10, 6, 9}, {2, 3, 4}, {2}, {2, 4, 6}, {10, 10, 10}};
        int[][] pr = {{50, 10, 40, 70}, {20, 20, 100, 70, 60}, {5, 6, 4}, {7}, {5, 6, 7}, {3, 4, 5}};
        long[] exp = {120, 150, 6, 7, 18, 5};
        for (int i = 0; i < st.length; i++) {
            ck("recursion", exp[i], recursion(st[i], en[i], pr[i]));
            ck("memoBinarySearch", exp[i], memoBinarySearch(st[i], en[i], pr[i]));
            ck("dpByEnd", exp[i], dpByEnd(st[i], en[i], pr[i]));
            ck("treeMap", exp[i], treeMap(st[i], en[i], pr[i]));
        }
        System.out.println("LC 1235: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
