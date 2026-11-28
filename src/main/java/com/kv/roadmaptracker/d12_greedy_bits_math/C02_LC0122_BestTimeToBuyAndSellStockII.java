package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 2 of 10

/**
 * =====================================================================================
 * Q156 | LeetCode 122 - Best Time to Buy and Sell Stock II   [Medium]
 * Topics: Array, Dynamic Programming, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 122 - Best Time to Buy and Sell Stock II)
 *   https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array prices where prices[i] is the price of a given stock on the i^th day.
 *
 *   On each day, you may decide to buy and/or sell the stock. You can only hold at most one share of the stock at any
 *   time. However, you can sell and buy the stock multiple times on the same day, ensuring you never hold more than one
 *   share of the stock.
 *
 *   Find and return the maximum profit you can achieve.
 *
 *   Example 1:
 *
 *   Input: prices = [7,1,5,3,6,4]
 *   Output: 7
 *   Explanation: Buy on day 2 (price = 1) and sell on day 3 (price = 5), profit = 5-1 = 4.
 *   Then buy on day 4 (price = 3) and sell on day 5 (price = 6), profit = 6-3 = 3.
 *   Total profit is 4 + 3 = 7.
 *
 *   Example 2:
 *
 *   Input: prices = [1,2,3,4,5]
 *   Output: 4
 *   Explanation: Buy on day 1 (price = 1) and sell on day 5 (price = 5), profit = 5-1 = 4.
 *   Total profit is 4.
 *
 *   Example 3:
 *
 *   Input: prices = [7,6,4,3,1]
 *   Output: 0
 *   Explanation: There is no way to make a positive profit, so we never buy the stock to achieve the maximum profit of 0.
 *
 *   Constraints:
 *
 *   - 1 <= prices.length <= 3 * 10^4
 *   - 0 <= prices[i] <= 10^4
 *
 * PROBLEM
 *   prices[i] = stock price on day i. You may buy and sell MANY times, holding at most one share at a time (sell
 *   before buying again; buying and selling on the same day is allowed). Maximise the profit.
 *   [7,1,5,3,6,4] -> 7 (buy 1 sell 5, buy 3 sell 6)      [1,2,3,4,5] -> 4      [7,6,4,3,1] -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- unlimited transactions => capture EVERY upward move
 *   Any profitable plan can be split into single-day steps: if tomorrow's price is higher than today's, you
 *   gain the difference. Because transactions are unlimited and free, the optimum is
 *        sum over i of max(0, prices[i+1] - prices[i])
 *   (equivalently: buy at every valley, sell at the following peak). Greedy works because the problem has NO
 *   cooldown / fee / transaction limit. When those appear (309, 714, 123, 188) you need the STATE DP:
 *        hold[i] = max(hold[i-1], cash[i-1] - price)         cash[i] = max(cash[i-1], hold[i-1] + price)
 *
 * STEP 2: EDGE CASES
 *   - fewer than two days -> 0 ; strictly decreasing -> 0 ; strictly increasing -> last - first
 *   - equal consecutive prices (no gain, no loss) ; plateaus at peaks/valleys
 *   - profit can overflow int only for absurd inputs (up to 3*10^4 days * 10^4) - fine; long used for safety
 */
public class C02_LC0122_BestTimeToBuyAndSellStockII {

    // APPROACH 1: Recursion - at each day either do nothing or (if holding) sell / (if not) buy.
    // Time O(2^n)   Space O(n)
    static int recursion(int[] p) { return rec(p, 0, false); }

    private static int rec(int[] p, int day, boolean holding) {
        if (day == p.length) return 0;
        int skip = rec(p, day + 1, holding);
        int act = holding ? p[day] + rec(p, day + 1, false) : -p[day] + rec(p, day + 1, true);
        return Math.max(skip, act);
    }

    // APPROACH 2: State DP table (cash / hold) - the template that extends to fees, cooldowns, k transactions.
    // Time O(n)   Space O(n)
    static int dpTable(int[] p) {
        int n = p.length;
        if (n == 0) return 0;
        int[] cash = new int[n], hold = new int[n];
        hold[0] = -p[0];
        for (int i = 1; i < n; i++) {
            cash[i] = Math.max(cash[i - 1], hold[i - 1] + p[i]);          // keep cash, or sell today
            hold[i] = Math.max(hold[i - 1], cash[i - 1] - p[i]);          // keep holding, or buy today
        }
        return cash[n - 1];
    }

    // APPROACH 3: State DP with two rolling variables.
    // Time O(n)   Space O(1)
    static int dpRolling(int[] p) {
        int cash = 0, hold = Integer.MIN_VALUE / 2;
        for (int price : p) {
            int newCash = Math.max(cash, hold + price);
            hold = Math.max(hold, cash - price);
            cash = newCash;
        }
        return cash;
    }

    // APPROACH 4 (OPTIMAL, simplest): Greedy - sum of every positive day-to-day increase.
    // Time O(n)   Space O(1)
    static int greedyDiffs(int[] p) {
        int profit = 0;
        for (int i = 1; i < p.length; i++) if (p[i] > p[i - 1]) profit += p[i] - p[i - 1];
        return profit;
    }

    // APPROACH 5: Valley-to-peak scan (the same answer, visualised as explicit transactions).
    // Time O(n)   Space O(1)
    static int valleyPeak(int[] p) {
        int profit = 0, i = 0, n = p.length;
        while (i < n - 1) {
            while (i < n - 1 && p[i + 1] <= p[i]) i++;                    // walk down to a valley
            int buy = i;
            while (i < n - 1 && p[i + 1] >= p[i]) i++;                    // walk up to a peak
            profit += p[i] - p[buy];
        }
        return profit;
    }

    /*
     * TIPS & TRICKS
     *  - Unlimited transactions, no constraints => greedy sum of positive differences. ANY added constraint
     *    (cooldown, fee, at most k) => switch to the (cash, hold) state DP.
     *  - The whole stock family from one template: 121 (one transaction: min so far), 122 (this), 123 (two),
     *    188 (k), 309 (cooldown), 714 (fee). Learn the state machine, not 6 separate solutions.
     *  - Related: Q111 (1911 alternating subsequence sum - same "sum of drops" idea), 53, 376 Wiggle Subsequence.
     */

    public static void main(String[] args) {
        int[][] t = {{7, 1, 5, 3, 6, 4}, {1, 2, 3, 4, 5}, {7, 6, 4, 3, 1}, {}, {5}, {2, 2, 2}, {1, 5, 1, 5, 1, 5}, {3, 2, 6, 5, 0, 3}};
        int[] e = {7, 4, 0, 0, 0, 0, 12, 7};
        for (int i = 0; i < t.length; i++) {
            if (t[i].length <= 20) ck("recursion", e[i], recursion(t[i]));
            ck("dpTable", e[i], dpTable(t[i]));
            ck("dpRolling", e[i], dpRolling(t[i]));
            ck("greedyDiffs", e[i], greedyDiffs(t[i]));
            ck("valleyPeak", e[i], valleyPeak(t[i]));
        }
        System.out.println("LC 122: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
