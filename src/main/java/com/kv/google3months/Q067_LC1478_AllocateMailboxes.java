package com.kv.google3months;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q067 | LeetCode 1478 - Allocate Mailboxes   [Hard]
 * Topics: Array, Math, Dynamic Programming, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1478 - Allocate Mailboxes)
 *   https://leetcode.com/problems/allocate-mailboxes/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the array houses where houses[i] is the location of the i^th house along a street and an integer k, allocate k
 *   mailboxes in the street.
 *
 *   Return the minimum total distance between each house and its nearest mailbox.
 *
 *   The test cases are generated so that the answer fits in a 32-bit integer.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: houses = [1,4,8,10,20], k = 3
 *   Output: 5
 *   Explanation: Allocate mailboxes in position 3, 9 and 20.
 *   Minimum total distance from each houses to nearest mailboxes is |3-1| + |4-3| + |9-8| + |10-9| + |20-20| = 5
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: houses = [2,3,5,12,18], k = 2
 *   Output: 9
 *   Explanation: Allocate mailboxes in position 3 and 14.
 *   Minimum total distance from each houses to nearest mailboxes is |2-3| + |3-3| + |5-3| + |12-14| + |18-14| = 9.
 *
 *   Constraints:
 *
 *   - 1 <= k <= houses.length <= 100
 *   - 1 <= houses[i] <= 10^4
 *   - All the integers of houses are unique.
 *
 * PROBLEM
 *   Houses at positions houses[]. Place exactly k mailboxes (at house positions) to MINIMISE the sum of
 *   distances from each house to its nearest mailbox.   [1,4,8,10,20], k=3 -> 5
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "partition a sorted line into k groups" DP + MEDIAN COST
 *   (1) Sort houses. Each mailbox serves a CONTIGUOUS group of houses (never interleave).
 *   (2) Cost of serving houses[i..j] with ONE mailbox = sum |h - median| (Q048 Min Moves II: the median
 *       minimises absolute deviations). Pre-compute cost[i][j].
 *   (3) dp[m][j] = min over i of dp[m-1][i-1] + cost[i][j]   (first j houses, m mailboxes).
 *   This is the same "split array into k parts" DP as Q018 (410), with a different cost function.
 *
 * STEP 2: EDGE CASES
 *   - k == n -> 0 (one mailbox per house) ; k == 1 -> cost[0][n-1] (the median)
 *   - unsorted input, duplicates ; k > n not allowed
 *   - cost[i][j] incremental: cost[i][j] = cost[i+1][j-1] + (h[j] - h[i])  (pairs around the median)
 */
public class Q067_LC1478_AllocateMailboxes {

    // cost[i][j] = best single-mailbox cost for houses i..j (sorted array) via the "outer pair" recurrence.
    private static int[][] costTable(int[] h) {
        int n = h.length;
        int[][] cost = new int[n][n];
        for (int len = 2; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                cost[i][j] = (len > 2 ? cost[i + 1][j - 1] : 0) + h[j] - h[i];
            }
        return cost;
    }

    // APPROACH 1: Plain recursion (try every group end) - exponential.
    // Time O(C(n-1, k-1) * n)   Space O(k)
    static int recursion(int[] houses, int k) {
        int[] h = houses.clone();
        Arrays.sort(h);
        return rec(h, costTable(h), 0, k);
    }

    private static int rec(int[] h, int[][] cost, int start, int k) {
        int n = h.length;
        if (k == 1) return cost[start][n - 1];
        int best = Integer.MAX_VALUE;
        for (int end = start; end <= n - k; end++) best = Math.min(best, cost[start][end] + rec(h, cost, end + 1, k - 1));
        return best;
    }

    // APPROACH 2: Top-down DP with memoisation on (start, mailboxes left).
    // Time O(k * n^2)   Space O(k * n)
    static int memo(int[] houses, int k) {
        int[] h = houses.clone();
        Arrays.sort(h);
        int[][] memo = new int[h.length][k + 1];
        for (int[] row : memo) Arrays.fill(row, -1);
        return top(h, costTable(h), 0, k, memo);
    }

    private static int top(int[] h, int[][] cost, int start, int k, int[][] memo) {
        int n = h.length;
        if (k == 1) return cost[start][n - 1];
        if (memo[start][k] != -1) return memo[start][k];
        int best = Integer.MAX_VALUE;
        for (int end = start; end <= n - k; end++) best = Math.min(best, cost[start][end] + top(h, cost, end + 1, k - 1, memo));
        return memo[start][k] = best;
    }

    // APPROACH 3 (OPTIMAL for this constraint set): Bottom-up DP.
    // dp[m][j] = min cost to serve the first j houses with m mailboxes.
    // Time O(k * n^2)   Space O(n^2) for cost + O(k * n)
    static int bottomUp(int[] houses, int k) {
        int[] h = houses.clone();
        Arrays.sort(h);
        int n = h.length;
        int[][] cost = costTable(h);
        int INF = Integer.MAX_VALUE / 2;
        int[][] dp = new int[k + 1][n + 1];
        for (int[] row : dp) Arrays.fill(row, INF);
        dp[0][0] = 0;
        for (int m = 1; m <= k; m++)
            for (int j = m; j <= n; j++)
                for (int i = m; i <= j; i++)                      // last group = houses i-1 .. j-1
                    dp[m][j] = Math.min(dp[m][j], dp[m - 1][i - 1] + cost[i - 1][j - 1]);
        return dp[k][n];
    }

    /*
     * TIPS & TRICKS
     *  - "Group a sorted line into k contiguous groups, minimise total cost" => dp[groups][prefix] with a
     *    precomputed cost[i][j]. Identify the cost function (here: sum of distances to the median).
     *  - Median cost recurrence: cost(i, j) = cost(i+1, j-1) + h[j] - h[i].
     *  - Faster variants exist (divide-and-conquer optimisation, Knuth, convex hull) - mention only.
     *  - Related: 410 Split Array Largest Sum, 462, 296, 813 Largest Sum of Averages, 1043, 1335.
     */

    public static void main(String[] args) {
        int[][] h = {{1, 4, 8, 10, 20}, {2, 3, 5, 12, 18}, {7, 4, 6, 1}, {3, 6, 14, 10}, {1}, {1, 2, 3, 4, 5, 6}, {5, 5, 5}, {1, 100, 2, 101, 3}};
        int[] k = {3, 2, 1, 4, 1, 2, 2, 2};
        int[] e = {5, 9, 8, 0, 0, 4, 0, 3};
        for (int i = 0; i < h.length; i++) {
            ck("recursion", e[i], recursion(h[i], k[i]));
            ck("memo", e[i], memo(h[i], k[i]));
            ck("bottomUp", e[i], bottomUp(h[i], k[i]));
        }
        System.out.println("LC 1478: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
