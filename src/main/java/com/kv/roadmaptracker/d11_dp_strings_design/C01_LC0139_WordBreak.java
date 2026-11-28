package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Core 1 of 7

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q224 | LeetCode 139 - Word Break   [Medium]
 * Topics: Array, Hash Table, String, Dynamic Programming, Trie, Memoization, BFS
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 139 - Word Break)
 *   https://leetcode.com/problems/word-break/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s and a dictionary of strings wordDict, return true if s can be segmented into a space-separated
 *   sequence of one or more dictionary words.
 *
 *   Note that the same word in the dictionary may be reused multiple times in the segmentation.
 *
 *   Example 1:
 *
 *   Input: s = "leetcode", wordDict = ["leet","code"]
 *   Output: true
 *   Explanation: Return true because "leetcode" can be segmented as "leet code".
 *
 *   Example 2:
 *
 *   Input: s = "applepenapple", wordDict = ["apple","pen"]
 *   Output: true
 *   Explanation: Return true because "applepenapple" can be segmented as "apple pen apple".
 *   Note that you are allowed to reuse a dictionary word.
 *
 *   Example 3:
 *
 *   Input: s = "catsandog", wordDict = ["cats","dog","sand","and","cat"]
 *   Output: false
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 300
 *   - 1 <= wordDict.length <= 1000
 *   - 1 <= wordDict[i].length <= 20
 *   - s and wordDict[i] consist of only lowercase English letters.
 *   - All the strings of wordDict are unique.
 *
 * PROBLEM
 *   Can s be segmented into a space-separated sequence of one or more dictionary words (words may be reused)?
 *   s="leetcode", dict=["leet","code"] -> true      "applepenapple", ["apple","pen"] -> true
 *   "catsandog", ["cats","dog","sand","and","cat"] -> false
 *
 * STEP 1: RECOGNISE THE PATTERN  -- prefix DP ("can the first i characters be broken?")
 *   dp[i] = true iff s[0..i) can be segmented. dp[0] = true (empty prefix).
 *       dp[i] = OR over j < i of ( dp[j] AND s[j..i) is in the dictionary )
 *   Equivalent top-down: canBreak(start) = OR over end of ( s[start..end) in dict AND canBreak(end) ) - plain recursion
 *   revisits the same `start` exponentially often, so MEMOISE it. BFS view: positions are nodes, an edge start -> end exists
 *   when s[start..end) is a word; ask whether n is reachable from 0.
 *   Optimisation: only try word LENGTHS that exist in the dictionary (bounded by the longest word).
 *
 * STEP 2: EDGE CASES
 *   - the string is itself a word ; an unreachable tail ("catsandog") ; words that are prefixes of each other
 *   - a long run of the same letter with a dictionary that can never finish ("aaaaaaab", ["a","aa","aaa"]) - exponential
 *     without memoisation
 *   - empty dictionary -> false ; reuse of words is allowed
 */
public class C01_LC0139_WordBreak {

    // APPROACH 1: Plain recursion over the start index.
    // Time O(2^n) worst   Space O(n)
    static boolean recursion(String s, List<String> dict) { return rec(s, new HashSet<>(dict), 0); }

    private static boolean rec(String s, Set<String> words, int start) {
        if (start == s.length()) return true;
        for (int end = start + 1; end <= s.length(); end++)
            if (words.contains(s.substring(start, end)) && rec(s, words, end)) return true;
        return false;
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(n^2 * L)   Space O(n)
    static boolean memo(String s, List<String> dict) {
        Boolean[] m = new Boolean[s.length()];
        return top(s, new HashSet<>(dict), 0, m);
    }

    private static boolean top(String s, Set<String> words, int start, Boolean[] m) {
        if (start == s.length()) return true;
        if (m[start] != null) return m[start];
        for (int end = start + 1; end <= s.length(); end++)
            if (words.contains(s.substring(start, end)) && top(s, words, end, m)) return m[start] = true;
        return m[start] = false;
    }

    // APPROACH 3 (OPTIMAL, standard): Bottom-up DP with the maximum word length as a bound.
    // Time O(n * maxLen * L)   Space O(n)
    static boolean dp(String s, List<String> dict) {
        Set<String> words = new HashSet<>(dict);
        int maxLen = 0;
        for (String w : dict) maxLen = Math.max(maxLen, w.length());
        boolean[] ok = new boolean[s.length() + 1];
        ok[0] = true;
        for (int i = 1; i <= s.length(); i++)
            for (int len = 1; len <= Math.min(i, maxLen); len++)                     // only plausible word lengths
                if (ok[i - len] && words.contains(s.substring(i - len, i))) { ok[i] = true; break; }
        return ok[s.length()];
    }

    // APPROACH 4: BFS over reachable cut positions.
    // Time O(n^2 * L)   Space O(n)
    static boolean bfs(String s, List<String> dict) {
        Set<String> words = new HashSet<>(dict);
        boolean[] seen = new boolean[s.length() + 1];
        Deque<Integer> q = new ArrayDeque<>();
        q.add(0);
        seen[0] = true;
        while (!q.isEmpty()) {
            int start = q.poll();
            if (start == s.length()) return true;
            for (int end = start + 1; end <= s.length(); end++)
                if (!seen[end] && words.contains(s.substring(start, end))) { seen[end] = true; q.add(end); }
        }
        return false;
    }

    /*
     * TIPS & TRICKS
     *  - "Can this string be split into valid pieces?" => dp[i] over prefixes (or memoised recursion over the start).
     *    Memoisation is what turns exponential into polynomial.
     *  - Bound the inner loop by the LONGEST dictionary word; use a HashSet for O(1) membership. A Trie reduces the
     *    substring creation cost further.
     *  - Counting segmentations => dp[i] += dp[j]; listing them (140 Word Break II) => backtracking guided by the dp table.
     *  - Related: Q097 131, 140, 472 Concatenated Words, 91 (Q135), 818, 1639, 1048 (Q113).
     */

    public static void main(String[] args) {
        String[] s = {"leetcode", "applepenapple", "catsandog", "a", "aaaaaaaaab", "cars", "abcd", "", "ab", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaab"};
        String[][] d = {{"leet", "code"}, {"apple", "pen"}, {"cats", "dog", "sand", "and", "cat"}, {"a"}, {"a", "aa", "aaa", "aaaa"}, {"car", "ca", "rs"}, {"a", "abc", "b", "cd"}, {"a"}, {"a"}, {"a", "aa", "aaa", "aaaa", "aaaaa", "aaaaaa"}};
        boolean[] e = {true, true, false, true, false, true, true, true, false, false};
        for (int i = 0; i < s.length; i++) {
            List<String> dict = Arrays.asList(d[i]);
            if (s[i].length() <= 12) ck("recursion", e[i], recursion(s[i], dict));
            ck("memo", e[i], memo(s[i], dict));
            ck("dp", e[i], dp(s[i], dict));
            ck("bfs", e[i], bfs(s[i], dict));
        }
        System.out.println("LC 139: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
