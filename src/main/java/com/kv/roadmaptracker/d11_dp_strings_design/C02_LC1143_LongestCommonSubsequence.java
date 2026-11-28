package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Core 2 of 7

import java.util.Arrays;

/**
 * =====================================================================================
 * Q114 | LeetCode 1143 - Longest Common Subsequence   [Medium]
 * Topics: String, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1143 - Longest Common Subsequence)
 *   https://leetcode.com/problems/longest-common-subsequence/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given two strings text1 and text2, return the length of their longest common subsequence. If there is no common
 *   subsequence, return 0.
 *
 *   A subsequence of a string is a new string generated from the original string with some characters (can be none)
 *   deleted without changing the relative order of the remaining characters.
 *
 *   - For example, "ace" is a subsequence of "abcde".
 *
 *   A common subsequence of two strings is a subsequence that is common to both strings.
 *
 *   Example 1:
 *
 *   Input: text1 = "abcde", text2 = "ace"
 *   Output: 3
 *   Explanation: The longest common subsequence is "ace" and its length is 3.
 *
 *   Example 2:
 *
 *   Input: text1 = "abc", text2 = "abc"
 *   Output: 3
 *   Explanation: The longest common subsequence is "abc" and its length is 3.
 *
 *   Example 3:
 *
 *   Input: text1 = "abc", text2 = "def"
 *   Output: 0
 *   Explanation: There is no such common subsequence, so the result is 0.
 *
 *   Constraints:
 *
 *   - 1 <= text1.length, text2.length <= 1000
 *   - text1 and text2 consist of only lowercase English characters.
 *
 * PROBLEM
 *   Length of the longest SUBSEQUENCE (not necessarily contiguous) common to text1 and text2.
 *   "abcde", "ace" -> 3      "abc", "abc" -> 3      "abc", "def" -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- THE classic two-string DP
 *   State: f(i, j) = LCS length of text1[i..] and text2[j..] (or prefixes dp[i][j]).
 *       if the first characters are EQUAL  -> they can be matched: 1 + f(i+1, j+1)
 *       otherwise                          -> drop one of them:    max(f(i+1, j), f(i, j+1))
 *   Learn this skeleton cold - it generalises to Edit Distance (72), Distinct Subsequences (115),
 *   Shortest Common Supersequence (1092), Longest Palindromic Subsequence (516 = LCS(s, reverse(s))),
 *   Delete Operation for Two Strings (583), Uncrossed Lines (1035).
 *
 * STEP 2: EDGE CASES
 *   - empty strings -> 0 ; identical strings -> n ; no common character -> 0
 *   - subsequence vs SUBSTRING: contiguous version resets to 0 on mismatch (718)
 *   - 1D rolling array: remember the DIAGONAL value (dp[i-1][j-1]) before overwriting
 */
public class C02_LC1143_LongestCommonSubsequence {

    // APPROACH 1: Plain recursion.
    // Time O(2^(m+n))   Space O(m + n)
    static int recursion(String a, String b) { return rec(a, b, 0, 0); }

    private static int rec(String a, String b, int i, int j) {
        if (i == a.length() || j == b.length()) return 0;
        if (a.charAt(i) == b.charAt(j)) return 1 + rec(a, b, i + 1, j + 1);
        return Math.max(rec(a, b, i + 1, j), rec(a, b, i, j + 1));
    }

    // APPROACH 2: Memoisation (top-down).
    // Time O(m * n)   Space O(m * n)
    static int memo(String a, String b) {
        int[][] m = new int[a.length()][b.length()];
        for (int[] row : m) Arrays.fill(row, -1);
        return top(a, b, 0, 0, m);
    }

    private static int top(String a, String b, int i, int j, int[][] m) {
        if (i == a.length() || j == b.length()) return 0;
        if (m[i][j] != -1) return m[i][j];
        return m[i][j] = a.charAt(i) == b.charAt(j) ? 1 + top(a, b, i + 1, j + 1, m)
            : Math.max(top(a, b, i + 1, j, m), top(a, b, i, j + 1, m));
    }

    // APPROACH 3: Bottom-up 2D table.  dp[i][j] = LCS of a[0..i) and b[0..j).
    // Time O(m * n)   Space O(m * n)
    static int dp2D(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        return dp[m][n];
    }

    // APPROACH 4 (OPTIMAL space): Single rolling row, tracking the previous diagonal.
    // Time O(m * n)   Space O(min(m, n))
    static int dp1D(String a, String b) {
        if (a.length() < b.length()) { String t = a; a = b; b = t; }          // keep the shorter string as the row
        int[] dp = new int[b.length() + 1];
        for (int i = 1; i <= a.length(); i++) {
            int diag = 0;                                                      // dp[i-1][j-1]
            for (int j = 1; j <= b.length(); j++) {
                int up = dp[j];                                                // dp[i-1][j]
                dp[j] = a.charAt(i - 1) == b.charAt(j - 1) ? diag + 1 : Math.max(dp[j], dp[j - 1]);
                diag = up;
            }
        }
        return dp[b.length()];
    }

    // BONUS: reconstruct one LCS string from the 2D table (walk back from dp[m][n]).
    static String reconstruct(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        StringBuilder sb = new StringBuilder();
        for (int i = m, j = n; i > 0 && j > 0; ) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) { sb.append(a.charAt(i - 1)); i--; j--; }
            else if (dp[i - 1][j] >= dp[i][j - 1]) i--;
            else j--;
        }
        return sb.reverse().toString();
    }

    /*
     * TIPS & TRICKS
     *  - Two sequences + "common / transform / match" => dp[i][j] over prefixes. Equal -> diagonal + 1;
     *    different -> max of up / left.
     *  - Rolling array: save `diag` BEFORE overwriting dp[j].
     *  - Reconstruction: walk back from (m, n): equal -> take the char; else move toward the larger neighbour.
     *  - LCS of a string with its reverse = longest palindromic subsequence (516).
     *  - Related: 72, 115, 516, 583, 712, 1035, 1092, 1312, 97, 10, 44, 718.
     */

    public static void main(String[] args) {
        String[][] t = {{"abcde", "ace"}, {"abc", "abc"}, {"abc", "def"}, {"", "abc"}, {"a", "a"}, {"bl", "yby"}, {"oxcpqrsvwf", "shmtulqrypy"}, {"AGGTAB", "GXTXAYB"}, {"aaaa", "aa"}};
        int[] e = {3, 3, 0, 0, 1, 1, 2, 4, 2};
        for (int i = 0; i < t.length; i++) {
            ck("recursion", e[i], recursion(t[i][0], t[i][1]));
            ck("memo", e[i], memo(t[i][0], t[i][1]));
            ck("dp2D", e[i], dp2D(t[i][0], t[i][1]));
            ck("dp1D", e[i], dp1D(t[i][0], t[i][1]));
            String s = reconstruct(t[i][0], t[i][1]);
            if (s.length() != e[i] || !isSubsequence(s, t[i][0]) || !isSubsequence(s, t[i][1])) throw new AssertionError("reconstruct " + s);
        }
        System.out.println("LC 1143: all approaches passed");
    }

    private static boolean isSubsequence(String s, String t) {
        int i = 0;
        for (int j = 0; j < t.length() && i < s.length(); j++) if (s.charAt(i) == t.charAt(j)) i++;
        return i == s.length();
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
