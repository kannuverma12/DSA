package com.kv.roadmaptracker.d09_backtracking_dp;

// ROADMAP: Day 9 · Backtracking, DP introduction · Core 1 of 8

/**
 * =====================================================================================
 * LeetCode 70 - Climbing Stairs   [Easy]
 * Topics: Math, Dynamic Programming, Memoization
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/climbing-stairs/)
 *   You are climbing a staircase with n steps. Each move climbs 1 or 2 steps. In how many
 *   distinct ways can you reach the top?
 *     n = 2 -> 2  (1+1, 2)        n = 3 -> 3  (1+1+1, 1+2, 2+1)
 *   Constraints: 1 <= n <= 45.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the "hello world" of DP
 *   Think about the LAST move: you arrived at step n either from n-1 (a 1-step) or from n-2
 *   (a 2-step). Those two groups don't overlap, so ways(n) = ways(n-1) + ways(n-2).
 *   Plain recursion recomputes the same n many times (exponential) -> memoise -> O(n).
 *
 *   This file shows ALL FOUR forms of a DP. Practise converting between them:
 *     1. plain recursion  2. top-down memo  3. bottom-up table  4. O(1) rolling variables
 *
 * EDGE CASES
 *   - n = 1 -> 1 ; base cases: ways(0) = 1 (one way to do nothing), ways(1) = 1
 *   - n = 45 fits in int (1,836,311,903); n = 46 would overflow
 *
 * TIPS
 *   - It's Fibonacci shifted by one. Variants: steps {1,2,3}; cost per step (LC 746);
 *     some steps broken; "climb with at most k at a time" -> sliding-window sum of dp.
 */
public class C01_LC0070_ClimbingStairs {

    /** Approach 1 - plain recursion. Time O(2^n), Space O(n). Only for tiny n. */
    static int recursion(int n) {
        if (n <= 1) return 1;
        return recursion(n - 1) + recursion(n - 2);
    }

    /** Approach 2 - top-down memo. Time O(n), Space O(n). */
    static int memo(int n) { return memo(n, new int[n + 1]); }
    private static int memo(int n, int[] m) {
        if (n <= 1) return 1;
        if (m[n] != 0) return m[n];
        return m[n] = memo(n - 1, m) + memo(n - 2, m);
    }

    /** Approach 3 - bottom-up table. Time O(n), Space O(n). */
    static int table(int n) {
        int[] dp = new int[n + 1];
        dp[0] = 1; dp[1] = 1;
        for (int i = 2; i <= n; i++) dp[i] = dp[i - 1] + dp[i - 2];
        return dp[n];
    }

    /** Approach 4 - rolling variables (optimal). Time O(n), Space O(1). */
    static int rolling(int n) {
        int a = 1, b = 1;                 // ways(i-2), ways(i-1)
        for (int i = 2; i <= n; i++) { int c = a + b; a = b; b = c; }
        return b;
    }

    public static void main(String[] args) {
        int[] expected = {1, 1, 2, 3, 5, 8, 13, 21};
        for (int n = 1; n < expected.length; n++) check(n, expected[n], true);
        for (int n = 1; n <= 45; n++) check(n, table(n), n <= 30);
        if (rolling(45) != 1836311903) throw new AssertionError("n=45");
        System.out.println("LC 70: all approaches passed");
    }

    private static void check(int n, int exp, boolean withRecursion) {
        if ((withRecursion && recursion(n) != exp) || memo(n) != exp || table(n) != exp || rolling(n) != exp)
            throw new AssertionError("n=" + n);
    }
}
