package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 1 of 10

import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 121 - Best Time to Buy and Sell Stock   [Easy]
 * Topics: Array, Dynamic Programming
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/best-time-to-buy-and-sell-stock/)
 *   prices[i] is a stock's price on day i. Choose one day to buy and a LATER day to sell to
 *   maximise profit. Return the maximum profit, or 0 if no profit is possible.
 *     [7,1,5,3,6,4] -> 5  (buy at 1, sell at 6)        [7,6,4,3,1] -> 0
 *   Constraints: 1 <= n <= 10^5, 0 <= price <= 10^4.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "fix the right end, remember the best left end"
 *   If today is the sell day, the best buy day is simply the minimum price SO FAR.
 *   One pass: track minSoFar, and best = max(best, price - minSoFar).
 *   This "best partner seen so far" idea is a one-variable DP (Kadane on differences).
 *
 * EDGE CASES
 *   - prices only falling -> 0 (never return a negative profit)
 *   - one day -> 0
 *   - update best BEFORE updating the minimum? Either order works here because price - price = 0.
 *
 * TIPS
 *   - Family: II (unlimited trades, LC 122: sum every rise), III/IV (k trades: state machine DP),
 *     with cooldown / fee (state machine DP). Learn this one as the base state.
 */
public class C01_LC0121_BestTimeToBuyAndSellStock {

    /** Approach 1 - try every pair. Time O(n^2), Space O(1). */
    static int bruteForce(int[] p) {
        int best = 0;
        for (int i = 0; i < p.length; i++)
            for (int j = i + 1; j < p.length; j++) best = Math.max(best, p[j] - p[i]);
        return best;
    }

    /** Approach 2 - min so far (optimal). Time O(n), Space O(1). */
    static int minSoFar(int[] p) {
        int min = Integer.MAX_VALUE, best = 0;
        for (int x : p) {
            min = Math.min(min, x);
            best = Math.max(best, x - min);
        }
        return best;
    }

    /** Approach 3 - Kadane on daily differences. Time O(n), Space O(1). */
    static int kadane(int[] p) {
        int cur = 0, best = 0;
        for (int i = 1; i < p.length; i++) {
            cur = Math.max(0, cur + p[i] - p[i - 1]);      // best gain of a holding ending today
            best = Math.max(best, cur);
        }
        return best;
    }

    public static void main(String[] args) {
        check(new int[]{7, 1, 5, 3, 6, 4}, 5);
        check(new int[]{7, 6, 4, 3, 1}, 0);
        check(new int[]{5}, 0);
        Random rnd = new Random(11);
        for (int t = 0; t < 3000; t++) {
            int[] p = new int[1 + rnd.nextInt(15)];
            for (int i = 0; i < p.length; i++) p[i] = rnd.nextInt(50);
            check(p, bruteForce(p));
        }
        System.out.println("LC 121: all approaches passed");
    }

    private static void check(int[] p, int exp) {
        if (bruteForce(p) != exp || minSoFar(p) != exp || kadane(p) != exp) throw new AssertionError("expected " + exp);
    }
}
