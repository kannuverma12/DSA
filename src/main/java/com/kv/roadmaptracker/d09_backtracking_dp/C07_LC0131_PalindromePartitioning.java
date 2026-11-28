package com.kv.roadmaptracker.d09_backtracking_dp;

// ROADMAP: Day 9 · Backtracking, DP introduction · Core 7 of 8

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q097 | LeetCode 131 - Palindrome Partitioning   [Medium]
 * Topics: String, Dynamic Programming, Backtracking
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 131 - Palindrome Partitioning)
 *   https://leetcode.com/problems/palindrome-partitioning/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s, partition s such that every substring of the partition is a palindrome. Return all possible
 *   palindrome partitioning of s.
 *
 *   Example 1:
 *
 *   Input: s = "aab"
 *   Output: [["a","a","b"],["aa","b"]]
 *
 *   Example 2:
 *
 *   Input: s = "a"
 *   Output: [["a"]]
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 16
 *   - s contains only lowercase English letters.
 *
 * PROBLEM
 *   Partition s so that EVERY piece is a palindrome; return all possible partitions.
 *   "aab" -> [["a","a","b"],["aa","b"]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "cut points" backtracking + palindrome test
 *   Standard partition template: at index `start`, try every end `i >= start`; if s[start..i] is a
 *   palindrome, choose it, recurse from i + 1, un-choose. A partition is complete when start == n.
 *   The palindrome test is the only expensive part: O(L) per check -> precompute a DP table
 *   pal[i][j] = s[i]==s[j] && (j-i<2 || pal[i+1][j-1]) (Q013 style) so every test is O(1).
 *
 * STEP 2: EDGE CASES
 *   - single character -> [["a"]] ; all same chars "aaaa" -> 2^(n-1) partitions (worst case)
 *   - no palindromes longer than 1 -> exactly one partition (all single chars)
 *   - copy the path when storing a result
 *   - the output is exponential, so the total time is dominated by output size: O(n * 2^n)
 */
public class C07_LC0131_PalindromePartitioning {

    // APPROACH 1: Backtracking, palindrome checked with two pointers every time.
    // Time O(n * 2^n)   Space O(n) recursion (+ output)
    static List<List<String>> backtrackingNaive(String s) {
        List<List<String>> res = new ArrayList<>();
        dfs(s, 0, new ArrayList<>(), res, null);
        return res;
    }

    // APPROACH 2 (OPTIMAL): Backtracking + precomputed palindrome DP table (O(1) checks).
    // Time O(n * 2^n)   Space O(n^2) table + recursion
    static List<List<String>> backtrackingWithDp(String s) {
        int n = s.length();
        boolean[][] pal = new boolean[n][n];
        for (int i = n - 1; i >= 0; i--)
            for (int j = i; j < n; j++) pal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || pal[i + 1][j - 1]);
        List<List<String>> res = new ArrayList<>();
        dfs(s, 0, new ArrayList<>(), res, pal);
        return res;
    }

    private static void dfs(String s, int start, List<String> path, List<List<String>> res, boolean[][] pal) {
        if (start == s.length()) { res.add(new ArrayList<>(path)); return; }
        for (int end = start; end < s.length(); end++) {
            boolean ok = pal != null ? pal[start][end] : isPalindrome(s, start, end);
            if (!ok) continue;
            path.add(s.substring(start, end + 1));
            dfs(s, end + 1, path, res, pal);
            path.remove(path.size() - 1);
        }
    }

    private static boolean isPalindrome(String s, int l, int r) {
        while (l < r) if (s.charAt(l++) != s.charAt(r--)) return false;
        return true;
    }

    // APPROACH 3: Bottom-up DP that builds all partitions of every suffix (memo of results).
    // parts[i] = all partitions of s[i..]; parts[i] = { [s[i..j]] + p : s[i..j] palindrome, p in parts[j+1] }
    // Time O(n * 2^n)   Space O(2^n * n)
    static List<List<String>> suffixDp(String s) {
        int n = s.length();
        List<List<List<String>>> parts = new ArrayList<>();
        for (int i = 0; i <= n; i++) parts.add(new ArrayList<>());
        parts.get(n).add(new ArrayList<>());                      // empty suffix: one empty partition
        for (int i = n - 1; i >= 0; i--)
            for (int j = i; j < n; j++)
                if (isPalindrome(s, i, j))
                    for (List<String> rest : parts.get(j + 1)) {
                        List<String> p = new ArrayList<>();
                        p.add(s.substring(i, j + 1));
                        p.addAll(rest);
                        parts.get(i).add(p);
                    }
        return parts.get(0);
    }

    /*
     * TIPS & TRICKS
     *  - "Split a string into pieces that satisfy a predicate, list all ways" => cut-point backtracking:
     *    for end in [start, n): if ok(start, end) { choose; recurse(end + 1); undo }.
     *  - Speed the predicate with a precomputed DP table; DP loop order i DESCENDING (needs pal[i+1][j-1]).
     *  - Count only / minimum cuts => 1D DP, no enumeration (132 Palindrome Partitioning II).
     *  - Same template: 93 Restore IP Addresses, 139/140 Word Break I/II, 17, 39, 78, 1593 Split a String
     *    Into the Max Number of Unique Substrings.
     */

    public static void main(String[] args) {
        String[] in = {"aab", "a", "aaa", "abc", "abba", "aabb", "racecar", "aaaa"};
        int[] counts = {2, 1, 4, 1, 3, 4, 4, 8};
        for (int i = 0; i < in.length; i++) {
            Set<List<String>> a = new HashSet<>(backtrackingNaive(in[i]));
            if (a.size() != counts[i]) throw new AssertionError("count " + in[i] + " got " + a.size());
            if (!a.equals(new HashSet<>(backtrackingWithDp(in[i])))) throw new AssertionError("dp " + in[i]);
            if (!a.equals(new HashSet<>(suffixDp(in[i])))) throw new AssertionError("suffixDp " + in[i]);
        }
        if (!backtrackingWithDp("aab").toString().equals("[[a, a, b], [aa, b]]")) throw new AssertionError("order");
        System.out.println("LC 131: all approaches passed");
    }
}
