package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Stretch 4 of 5

import java.util.regex.Pattern;

/**
 * =====================================================================================
 * Q193 | LeetCode 10 - Regular Expression Matching   [Hard]
 * Topics: String, Dynamic Programming, Recursion
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 10 - Regular Expression Matching)
 *   https://leetcode.com/problems/regular-expression-matching/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an input string s and a pattern p, implement regular expression matching with support for '.' and '*' where:
 *
 *   - '.' Matches any single character.​​​​
 *   - '*' Matches zero or more of the preceding element.
 *
 *   Return a boolean indicating whether the matching covers the entire input string (not partial).
 *
 *   Example 1:
 *
 *   Input: s = "aa", p = "a"
 *   Output: false
 *   Explanation: "a" does not match the entire string "aa".
 *
 *   Example 2:
 *
 *   Input: s = "aa", p = "a*"
 *   Output: true
 *   Explanation: '*' means zero or more of the preceding element, 'a'. Therefore, by repeating 'a' once, it becomes "aa".
 *
 *   Example 3:
 *
 *   Input: s = "ab", p = ".*"
 *   Output: true
 *   Explanation: ".*" means "zero or more (*) of any character (.)".
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 20
 *   - 1 <= p.length <= 20
 *   - s contains only lowercase English letters.
 *   - p contains only lowercase English letters, '.', and '*'.
 *   - It is guaranteed for each appearance of the character '*', there will be a previous valid character to match.
 *
 * PROBLEM
 *   Implement matching with '.' (any single character) and '*' (ZERO or more of the PRECEDING element). The match must
 *   cover the ENTIRE string.   ("aa","a") -> false   ("aa","a*") -> true   ("ab",".*") -> true   ("aab","c*a*b") -> true
 *
 * STEP 1: RECOGNISE THE PATTERN  -- two-string DP over (i, j) = (position in s, position in p)
 *   match(i, j) = does s[i..] match p[j..]?
 *     first = (i < n) && (p[j] == s[i] || p[j] == '.')
 *     if p[j+1] == '*':   match(i, j+2)                    // use ZERO copies of p[j]
 *                      || (first && match(i+1, j))         // use ONE more copy and stay on the same '*' pattern
 *     else:               first && match(i+1, j+1)
 *   Base: j == m -> i == n.  The '*' always binds to the character BEFORE it, so look at p[j+1], not p[j].
 *   Recursion has overlapping subproblems -> memoise (O(n*m)); then convert to a bottom-up table.
 *
 * STEP 2: EDGE CASES
 *   - empty string vs "a*" or ".*" (true) or "a*b*c*" (true) ; empty pattern vs empty string (true)
 *   - "*" never appears first in a valid pattern ; ".*" matches everything
 *   - mismatch where the '*' must consume zero chars ("aab" vs "c*a*b" - c* matches nothing)
 *   - a pattern longer than the string ("a" vs "ab*")
 */
public class S04_LC0010_RegularExpressionMatching {

    // APPROACH 1: Plain recursion on the pattern's structure.
    // Time O(2^(n + m)) worst   Space O(n + m)
    static boolean recursion(String s, String p) { return rec(s, p, 0, 0); }

    private static boolean rec(String s, String p, int i, int j) {
        if (j == p.length()) return i == s.length();
        boolean first = i < s.length() && (p.charAt(j) == s.charAt(i) || p.charAt(j) == '.');
        if (j + 1 < p.length() && p.charAt(j + 1) == '*') return rec(s, p, i, j + 2) || (first && rec(s, p, i + 1, j));
        return first && rec(s, p, i + 1, j + 1);
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(n * m)   Space O(n * m)
    static boolean memo(String s, String p) {
        Boolean[][] m = new Boolean[s.length() + 1][p.length() + 1];
        return top(s, p, 0, 0, m);
    }

    private static boolean top(String s, String p, int i, int j, Boolean[][] m) {
        if (m[i][j] != null) return m[i][j];
        boolean ans;
        if (j == p.length()) ans = i == s.length();
        else {
            boolean first = i < s.length() && (p.charAt(j) == s.charAt(i) || p.charAt(j) == '.');
            if (j + 1 < p.length() && p.charAt(j + 1) == '*') ans = top(s, p, i, j + 2, m) || (first && top(s, p, i + 1, j, m));
            else ans = first && top(s, p, i + 1, j + 1, m);
        }
        return m[i][j] = ans;
    }

    // APPROACH 3 (OPTIMAL): Bottom-up table dp[i][j] = s[i..] matches p[j..], filled from the end.
    // Time O(n * m)   Space O(n * m)
    static boolean bottomUp(String s, String p) {
        int n = s.length(), m = p.length();
        boolean[][] dp = new boolean[n + 1][m + 1];
        dp[n][m] = true;
        for (int i = n; i >= 0; i--)
            for (int j = m - 1; j >= 0; j--) {
                boolean first = i < n && (p.charAt(j) == s.charAt(i) || p.charAt(j) == '.');
                if (j + 1 < m && p.charAt(j + 1) == '*') dp[i][j] = dp[i][j + 2] || (first && dp[i + 1][j]);
                else dp[i][j] = first && dp[i + 1][j + 1];
            }
        return dp[0][0];
    }

    /*
     * TIPS & TRICKS
     *  - Pattern matching with wildcards = DP on (position in text, position in pattern). Same family: 44 Wildcard
     *    Matching ('?' and '*' = ANY sequence), 72 Edit Distance, 97 Interleaving String, 115 (Q083), 1143 (Q114).
     *  - For '*' in THIS problem look one character AHEAD: p[j+1] == '*' means "zero or more of p[j]".
     *  - The two '*' transitions: skip the whole `x*` unit (zero uses) or consume one char and stay (more uses).
     *  - Java's java.util.regex gives the same result for this restricted grammar - handy as an oracle in tests.
     */

    public static void main(String[] args) {
        String[][] t = {{"aa", "a"}, {"aa", "a*"}, {"ab", ".*"}, {"aab", "c*a*b"}, {"mississippi", "mis*is*p*."}, {"", "a*"}, {"", ""}, {"a", "ab*"}, {"ab", ".*c"},
            {"aaa", "a*a"}, {"aaa", "ab*a*c*a"}, {"abcd", "d*"}, {"a", "."}, {"a", ".."}, {"bbbba", ".*a*a"}, {"mississippi", "mis*is*ip*."}};
        boolean[] e = {false, true, true, true, false, true, true, true, false, true, true, false, true, false, true, true};
        for (int i = 0; i < t.length; i++) {
            boolean oracle = Pattern.matches(t[i][1], t[i][0]);
            if (oracle != e[i]) throw new AssertionError("test data mismatch with java regex, case " + i);
            ck("recursion", e[i], recursion(t[i][0], t[i][1]));
            ck("memo", e[i], memo(t[i][0], t[i][1]));
            ck("bottomUp", e[i], bottomUp(t[i][0], t[i][1]));
        }
        System.out.println("LC 10: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
