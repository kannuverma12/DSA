package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Core 3 of 7

import java.util.Arrays;

/**
 * =====================================================================================
 * Q206 | LeetCode 72 - Edit Distance   [Medium]
 * Topics: String, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 72 - Edit Distance)
 *   https://leetcode.com/problems/edit-distance/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given two strings word1 and word2, return the minimum number of operations required to convert word1 to word2.
 *
 *   You have the following three operations permitted on a word:
 *
 *   - Insert a character
 *   - Delete a character
 *   - Replace a character
 *
 *   Example 1:
 *
 *   Input: word1 = "horse", word2 = "ros"
 *   Output: 3
 *   Explanation:
 *   horse -> rorse (replace 'h' with 'r')
 *   rorse -> rose (remove 'r')
 *   rose -> ros (remove 'e')
 *
 *   Example 2:
 *
 *   Input: word1 = "intention", word2 = "execution"
 *   Output: 5
 *   Explanation:
 *   intention -> inention (remove 't')
 *   inention -> enention (replace 'i' with 'e')
 *   enention -> exention (replace 'n' with 'x')
 *   exention -> exection (replace 'n' with 'c')
 *   exection -> execution (insert 'u')
 *
 *   Constraints:
 *
 *   - 0 <= word1.length, word2.length <= 500
 *   - word1 and word2 consist of lowercase English letters.
 *
 * PROBLEM
 *   Minimum number of operations to convert word1 into word2, where an operation is: INSERT a character, DELETE a
 *   character, or REPLACE a character.   "horse" -> "ros" = 3      "intention" -> "execution" = 5
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the classic (Levenshtein) two-string DP, sibling of LCS (Q114)
 *   dp[i][j] = edit distance between the first i characters of word1 and the first j of word2.
 *       if word1[i-1] == word2[j-1] :  dp[i][j] = dp[i-1][j-1]                    (free match)
 *       else                        :  dp[i][j] = 1 + min( dp[i-1][j-1],         REPLACE
 *                                                          dp[i-1][j],           DELETE from word1
 *                                                          dp[i][j-1] )          INSERT into word1
 *   Base: dp[i][0] = i (delete everything), dp[0][j] = j (insert everything).
 *   Memorise the three neighbours: diagonal = replace, up = delete, left = insert.
 *
 * STEP 2: EDGE CASES
 *   - either string empty -> the other's length ; identical strings -> 0 ; completely different strings
 *   - word lengths up to 500 -> O(mn) is 250k cells (fine) ; recursion without memo is exponential
 *   - rolling 1D array: keep the DIAGONAL value before overwriting it
 */
public class C03_LC0072_EditDistance {

    // APPROACH 1: Plain recursion on suffixes.
    // Time O(3^(m+n))   Space O(m + n)
    static int recursion(String a, String b) { return rec(a, b, a.length(), b.length()); }

    private static int rec(String a, String b, int i, int j) {
        if (i == 0) return j;
        if (j == 0) return i;
        if (a.charAt(i - 1) == b.charAt(j - 1)) return rec(a, b, i - 1, j - 1);
        return 1 + Math.min(rec(a, b, i - 1, j - 1), Math.min(rec(a, b, i - 1, j), rec(a, b, i, j - 1)));
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(m * n)   Space O(m * n)
    static int memo(String a, String b) {
        int[][] m = new int[a.length() + 1][b.length() + 1];
        for (int[] row : m) Arrays.fill(row, -1);
        return top(a, b, a.length(), b.length(), m);
    }

    private static int top(String a, String b, int i, int j, int[][] m) {
        if (i == 0) return j;
        if (j == 0) return i;
        if (m[i][j] != -1) return m[i][j];
        int ans = a.charAt(i - 1) == b.charAt(j - 1) ? top(a, b, i - 1, j - 1, m)
            : 1 + Math.min(top(a, b, i - 1, j - 1, m), Math.min(top(a, b, i - 1, j, m), top(a, b, i, j - 1, m)));
        return m[i][j] = ans;
    }

    // APPROACH 3: Bottom-up 2D table.
    // Time O(m * n)   Space O(m * n)
    static int dp2D(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1]
                    : 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
        return dp[m][n];
    }

    // APPROACH 4 (OPTIMAL space): One rolling row + a saved diagonal.
    // Time O(m * n)   Space O(min(m, n))
    static int dp1D(String a, String b) {
        if (a.length() < b.length()) { String t = a; a = b; b = t; }          // columns follow the shorter string
        int m = a.length(), n = b.length();
        int[] dp = new int[n + 1];
        for (int j = 0; j <= n; j++) dp[j] = j;
        for (int i = 1; i <= m; i++) {
            int diag = dp[0];                                                  // dp[i-1][j-1]
            dp[0] = i;
            for (int j = 1; j <= n; j++) {
                int up = dp[j];                                                // dp[i-1][j]
                dp[j] = a.charAt(i - 1) == b.charAt(j - 1) ? diag : 1 + Math.min(diag, Math.min(up, dp[j - 1]));
                diag = up;
            }
        }
        return dp[n];
    }

    /*
     * TIPS & TRICKS
     *  - Transform one string into another with local edits => dp[i][j] over prefixes. Match -> diagonal; mismatch ->
     *    1 + min(diagonal, up, left). Learn the meaning of each arrow (replace / delete / insert).
     *  - Same family: Q114 1143 LCS (edit distance with only insert/delete = m + n - 2 * LCS), Q083 115, 583, 712,
     *    97, 10 (Q193), 44, 1092.
     *  - Reconstruct the actual operations by walking back from (m, n) choosing the neighbour that produced the value.
     *  - Rolling array again needs the saved DIAGONAL.
     */

    public static void main(String[] args) {
        String[][] t = {{"horse", "ros"}, {"intention", "execution"}, {"", ""}, {"", "abc"}, {"abc", ""}, {"abc", "abc"}, {"a", "b"}, {"kitten", "sitting"}, {"sunday", "saturday"}, {"abcdef", "azced"}, {"dinitrophenylhydrazine", "acetylphenylhydrazine"}};
        int[] e = {3, 5, 0, 3, 3, 0, 1, 3, 3, 3, 6};
        for (int i = 0; i < t.length; i++) {
            if (t[i][0].length() + t[i][1].length() <= 14) ck("recursion", e[i], recursion(t[i][0], t[i][1]));
            ck("memo", e[i], memo(t[i][0], t[i][1]));
            ck("dp2D", e[i], dp2D(t[i][0], t[i][1]));
            ck("dp1D", e[i], dp1D(t[i][0], t[i][1]));
        }
        System.out.println("LC 72: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
