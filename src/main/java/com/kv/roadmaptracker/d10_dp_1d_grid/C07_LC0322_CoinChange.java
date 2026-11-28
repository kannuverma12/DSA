package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Core 7 of 9

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q207 | LeetCode 322 - Coin Change   [Medium]
 * Topics: Array, Dynamic Programming, Breadth-First Search, Unbounded Knapsack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 322 - Coin Change)
 *   https://leetcode.com/problems/coin-change/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array coins representing coins of different denominations and an integer amount representing
 *   a total amount of money.
 *
 *   Return the fewest number of coins that you need to make up that amount. If that amount of money cannot be made up by
 *   any combination of the coins, return -1.
 *
 *   You may assume that you have an infinite number of each kind of coin.
 *
 *   Example 1:
 *
 *   Input: coins = [1,2,5], amount = 11
 *   Output: 3
 *   Explanation: 11 = 5 + 5 + 1
 *
 *   Example 2:
 *
 *   Input: coins = [2], amount = 3
 *   Output: -1
 *
 *   Example 3:
 *
 *   Input: coins = [1], amount = 0
 *   Output: 0
 *
 *   Constraints:
 *
 *   - 1 <= coins.length <= 12
 *   - 1 <= coins[i] <= 2^31 - 1
 *   - 0 <= amount <= 10^4
 *
 * PROBLEM
 *   coins[] (unlimited supply of each) and an amount. Return the FEWEST coins needed to make exactly `amount`, or -1.
 *   coins=[1,2,5], 11 -> 3 (5+5+1)      coins=[2], 3 -> -1      coins=[1], 0 -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- unbounded knapsack, MINIMISING the count (cousin of Q148 518 which COUNTS ways)
 *   dp[a] = fewest coins for amount a:   dp[0] = 0,   dp[a] = 1 + min over coins c <= a of dp[a - c]   (INF if none).
 *   GREEDY (largest coin first) is WRONG for general coin systems (coins [1,3,4], amount 6: greedy 4+1+1 = 3 coins, optimal
 *   3+3 = 2). The loop order does not matter for the MINIMUM (it matters for counting combinations vs permutations).
 *   BFS view: amounts are nodes, each coin is an edge a -> a + c; the shortest path from 0 to `amount` is the answer.
 *
 * STEP 2: EDGE CASES
 *   - amount = 0 -> 0 ; no way to form the amount -> -1 ; a coin larger than the amount ; duplicate / single coin
 *   - use INF = amount + 1 (not Integer.MAX_VALUE) to avoid overflow in `1 + dp[...]`
 *   - amounts up to 10^4 with up to 12 coins -> O(amount * coins) is fine
 */
public class C07_LC0322_CoinChange {

    // APPROACH 1: Plain recursion over the amount.
    // Time O(coins^amount)   Space O(amount)
    static int recursion(int[] coins, int amount) {
        int r = rec(coins, amount);
        return r == Integer.MAX_VALUE ? -1 : r;
    }

    private static int rec(int[] coins, int rem) {
        if (rem == 0) return 0;
        int best = Integer.MAX_VALUE;
        for (int c : coins) {
            if (c > rem) continue;
            int sub = rec(coins, rem - c);
            if (sub != Integer.MAX_VALUE) best = Math.min(best, sub + 1);
        }
        return best;
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(amount * coins)   Space O(amount)
    static int memo(int[] coins, int amount) {
        int[] m = new int[amount + 1];
        Arrays.fill(m, -2);                                                     // -2 = not computed, -1 = impossible
        return top(coins, amount, m);
    }

    private static int top(int[] coins, int rem, int[] m) {
        if (rem == 0) return 0;
        if (m[rem] != -2) return m[rem];
        int best = Integer.MAX_VALUE;
        for (int c : coins) {
            if (c > rem) continue;
            int sub = top(coins, rem - c, m);
            if (sub != -1) best = Math.min(best, sub + 1);
        }
        return m[rem] = best == Integer.MAX_VALUE ? -1 : best;
    }

    // APPROACH 3 (OPTIMAL): Bottom-up DP.
    // Time O(amount * coins)   Space O(amount)
    static int bottomUp(int[] coins, int amount) {
        int INF = amount + 1;
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++)
            for (int c : coins) if (c <= a) dp[a] = Math.min(dp[a], dp[a - c] + 1);
        return dp[amount] >= INF ? -1 : dp[amount];
    }

    // APPROACH 4: BFS over amounts (level = number of coins). First time we reach `amount` is the minimum.
    // Time O(amount * coins)   Space O(amount)
    static int bfs(int[] coins, int amount) {
        if (amount == 0) return 0;
        boolean[] seen = new boolean[amount + 1];
        Deque<Integer> q = new ArrayDeque<>();
        q.add(0);
        seen[0] = true;
        for (int level = 1; !q.isEmpty(); level++) {
            for (int size = q.size(); size > 0; size--) {
                int cur = q.poll();
                for (int c : coins) {
                    long next = (long) cur + c;
                    if (next == amount) return level;
                    if (next < amount && !seen[(int) next]) { seen[(int) next] = true; q.add((int) next); }
                }
            }
        }
        return -1;
    }

    /*
     * TIPS & TRICKS
     *  - "Fewest items to reach a total, unlimited supply" => dp[a] = 1 + min(dp[a - coin]). Greedy only works for
     *    canonical systems (like Roman numerals in Q196) - always test with [1,3,4] / 6.
     *  - Use INF = amount + 1 so `dp + 1` never overflows. Unreachable => -1.
     *  - The BFS viewpoint (shortest path in an implicit graph) also solves 279 Perfect Squares and 752 Open the Lock.
     *  - Counting ways instead of minimising => Q148 518 (watch the loop order).
     *  - Related: 279 (Q228), 518 (Q148), 377, 983, 1049, 474, 2218.
     */

    public static void main(String[] args) {
        int[][] coins = {{1, 2, 5}, {2}, {1}, {1, 3, 4}, {186, 419, 83, 408}, {2, 5, 10, 1}, {5}, {7, 3}, {1, 2147483647}, {3, 7, 405, 436}};
        int[] amount = {11, 3, 0, 6, 6249, 27, 11, 11, 2, 8839};
        int[] e = {3, -1, 0, 2, 20, 4, -1, -1, 2, 25};
        for (int i = 0; i < coins.length; i++) {
            if (amount[i] <= 15) ck("recursion", e[i], recursion(coins[i], amount[i]));
            ck("memo", e[i], memo(coins[i], amount[i]));
            ck("bottomUp", e[i], bottomUp(coins[i], amount[i]));
            ck("bfs", e[i], bfs(coins[i], amount[i]));
        }
        System.out.println("LC 322: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
