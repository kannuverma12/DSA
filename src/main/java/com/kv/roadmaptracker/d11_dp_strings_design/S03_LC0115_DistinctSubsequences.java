package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Stretch 3 of 5

import java.util.Arrays;

/**
 * =====================================================================================
 * Q083 | LeetCode 115 - Distinct Subsequences   [Hard]
 * Topics: String, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 115 - Distinct Subsequences)
 *   https://leetcode.com/problems/distinct-subsequences/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given two strings s and t, return the number of distinct subsequences of s which equals t.
 *
 *   The test cases are generated so that the answer fits on a 32-bit signed integer.
 *
 *   Example 1:
 *
 *   Input: s = "rabbbit", t = "rabbit"
 *   Output: 3
 *   Explanation:
 *   As shown below, there are 3 ways you can generate "rabbit" from s.
 *   rabbbit
 *   rabbbit
 *   rabbbit
 *
 *   Example 2:
 *
 *   Input: s = "babgbag", t = "bag"
 *   Output: 5
 *   Explanation:
 *   As shown below, there are 5 ways you can generate "bag" from s.
 *   babgbag
 *   babgbag
 *   babgbag
 *   babgbag
 *   babgbag
 *
 *   Constraints:
 *
 *   - 1 <= s.length, t.length <= 1000
 *   - s and t consist of English letters.
 *
 * PROBLEM
 *   Count the number of DISTINCT SUBSEQUENCES of s that equal t (different index sets count separately).
 *   s="rabbbit", t="rabbit" -> 3        s="babgbag", t="bag" -> 5
 *
 * STEP 1: RECOGNISE THE PATTERN  -- two-string DP ("count the ways to match")
 *   State: f(i, j) = ways that s[i..] contains t[j..] as a subsequence (or prefix version dp[i][j]).
 *   Decision at the first characters:
 *       s[i] != t[j] -> must skip s[i]                      f(i+1, j)
 *       s[i] == t[j] -> either USE it (match both) or SKIP  f(i+1, j+1) + f(i+1, j)
 *   Base: t exhausted (j == |t|) -> 1 way (the empty remainder) ; s exhausted first -> 0.
 *   Ladder: recursion -> memo -> 2D table -> rolling 1D array (iterate j DOWNWARD).
 *
 * STEP 2: EDGE CASES
 *   - |t| > |s| -> 0 ; t empty -> 1 ; equal strings -> 1 ; no match -> 0
 *   - answers grow fast: values fit in int for LeetCode inputs (guaranteed), long is safer for tests
 *   - 1D rolling: update from the end (like 0/1 knapsack) to avoid using the same character twice
 */
public class S03_LC0115_DistinctSubsequences {

    // APPROACH 1: Plain recursion.
    // Time O(2^|s|)   Space O(|s|)
    static long recursion(String s, String t) { return rec(s, t, 0, 0); }

    private static long rec(String s, String t, int i, int j) {
        if (j == t.length()) return 1;
        if (i == s.length()) return 0;
        long ways = rec(s, t, i + 1, j);                                   // skip s[i]
        if (s.charAt(i) == t.charAt(j)) ways += rec(s, t, i + 1, j + 1);   // use s[i]
        return ways;
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(|s| * |t|)   Space O(|s| * |t|)
    static long memo(String s, String t) {
        long[][] m = new long[s.length() + 1][t.length() + 1];
        for (long[] row : m) Arrays.fill(row, -1);
        return top(s, t, 0, 0, m);
    }

    private static long top(String s, String t, int i, int j, long[][] m) {
        if (j == t.length()) return 1;
        if (i == s.length()) return 0;
        if (m[i][j] != -1) return m[i][j];
        long ways = top(s, t, i + 1, j, m);
        if (s.charAt(i) == t.charAt(j)) ways += top(s, t, i + 1, j + 1, m);
        return m[i][j] = ways;
    }

    // APPROACH 3: Bottom-up 2D table. dp[i][j] = ways s[0..i) contains t[0..j) as a subsequence.
    // Time O(|s| * |t|)   Space O(|s| * |t|)
    static long dp2D(String s, String t) {
        int n = s.length(), m = t.length();
        long[][] dp = new long[n + 1][m + 1];
        for (int i = 0; i <= n; i++) dp[i][0] = 1;                          // empty t: exactly one way
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++) {
                dp[i][j] = dp[i - 1][j];                                    // skip s[i-1]
                if (s.charAt(i - 1) == t.charAt(j - 1)) dp[i][j] += dp[i - 1][j - 1];
            }
        return dp[n][m];
    }

    // APPROACH 4 (OPTIMAL space): Rolling 1D array, iterate j from high to low.
    // Time O(|s| * |t|)   Space O(|t|)
    static long dp1D(String s, String t) {
        int m = t.length();
        long[] dp = new long[m + 1];
        dp[0] = 1;
        for (int i = 0; i < s.length(); i++)
            for (int j = Math.min(i + 1, m); j >= 1; j--)
                if (s.charAt(i) == t.charAt(j - 1)) dp[j] += dp[j - 1];
        return dp[m];
    }

    /*
     * TIPS & TRICKS
     *  - "Count ways to form T from S as a subsequence" => dp[i][j] with the skip / use decision; same
     *    skeleton as 72 Edit Distance, 1143 LCS, 97 Interleaving String, 10 Regex, 44 Wildcard.
     *  - The base row (t empty) is all 1s; the base column (s empty, t non-empty) is 0.
     *  - Rolling array: dp[j] += dp[j-1] with j DESCENDING (dp[j-1] must still be the OLD value).
     *  - Related: 940 Distinct Subsequences II (this list), 392 Is Subsequence, 1143, 516, 1035, 583.
     */

    public static void main(String[] args) {
        String[][] t = {{"rabbbit", "rabbit"}, {"babgbag", "bag"}, {"a", "b"}, {"aaa", "aa"}, {"abc", ""}, {"", "a"}, {"abc", "abc"}, {"ab", "abc"}, {"aaaaa", "aa"}};
        long[] e = {3, 5, 0, 3, 1, 0, 1, 0, 10};
        for (int i = 0; i < t.length; i++) {
            ck("recursion", e[i], recursion(t[i][0], t[i][1]));
            ck("memo", e[i], memo(t[i][0], t[i][1]));
            ck("dp2D", e[i], dp2D(t[i][0], t[i][1]));
            ck("dp1D", e[i], dp1D(t[i][0], t[i][1]));
        }
        System.out.println("LC 115: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
