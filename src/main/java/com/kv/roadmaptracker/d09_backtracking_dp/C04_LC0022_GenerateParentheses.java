package com.kv.roadmaptracker.d09_backtracking_dp;

// ROADMAP: Day 9 · Backtracking, DP introduction · Core 4 of 8

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q088 | LeetCode 22 - Generate Parentheses   [Medium]
 * Topics: String, Dynamic Programming, Backtracking, Bracket Sequences
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 22 - Generate Parentheses)
 *   https://leetcode.com/problems/generate-parentheses/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given n pairs of parentheses, write a function to generate all combinations of well-formed parentheses.
 *
 *   Example 1:
 *
 *   Input: n = 3
 *   Output: ["((()))","(()())","(())()","()(())","()()()"]
 *
 *   Example 2:
 *
 *   Input: n = 1
 *   Output: ["()"]
 *
 *   Constraints:
 *
 *   - 1 <= n <= 8
 *
 * PROBLEM
 *   Generate all combinations of n pairs of well-formed parentheses. n=3 -> ((())) (()()) (())() ()(()) ()()()
 *   The count is the Catalan number C(n) = 1, 2, 5, 14, 42, 132, ...
 *
 * STEP 1: RECOGNISE THE PATTERN  -- constrained backtracking
 *   A string is valid iff the running balance never goes negative and ends at 0. Build the string left to
 *   right, and at each position choose '(' or ')' ONLY when legal:
 *       can add '('  if opened < n
 *       can add ')'  if closed < opened
 *   This prunes every invalid prefix - every path in the recursion tree leads to an answer.
 *   DP view (closure number): every valid string = "(" + A + ")" + B where A, B are valid with sizes
 *   i and n-1-i. Build from smaller n.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> ["()"] ; n = 0 -> [""] (the empty string)
 *   - output size is Catalan(n): n = 8 -> 1430 strings (so brute force over 2^(2n) is wasteful)
 */
public class C04_LC0022_GenerateParentheses {

    // APPROACH 1: Brute force - generate all 2^(2n) strings of '(' / ')' and keep the valid ones.
    // Time O(2^(2n) * n)   Space O(n) + output
    static List<String> bruteForce(int n) {
        List<String> res = new ArrayList<>();
        gen(new char[2 * n], 0, res);
        return res;
    }

    private static void gen(char[] cur, int pos, List<String> res) {
        if (pos == cur.length) { if (valid(cur)) res.add(new String(cur)); return; }
        cur[pos] = '('; gen(cur, pos + 1, res);
        cur[pos] = ')'; gen(cur, pos + 1, res);
    }

    private static boolean valid(char[] s) {
        int bal = 0;
        for (char c : s) { bal += c == '(' ? 1 : -1; if (bal < 0) return false; }
        return bal == 0;
    }

    // APPROACH 2 (OPTIMAL, canonical): Backtracking with open / close counters.
    // Time O(4^n / sqrt(n)) = O(Catalan(n) * n)   Space O(n) recursion
    static List<String> backtracking(int n) {
        List<String> res = new ArrayList<>();
        build(n, 0, 0, new StringBuilder(), res);
        return res;
    }

    private static void build(int n, int open, int close, StringBuilder cur, List<String> res) {
        if (cur.length() == 2 * n) { res.add(cur.toString()); return; }
        if (open < n) { cur.append('('); build(n, open + 1, close, cur, res); cur.deleteCharAt(cur.length() - 1); }
        if (close < open) { cur.append(')'); build(n, open, close + 1, cur, res); cur.deleteCharAt(cur.length() - 1); }
    }

    // APPROACH 3: DP / closure number - dp[k] = { "(" + a + ")" + b : a in dp[i], b in dp[k-1-i] }.
    // Time O(Catalan(n) * n)   Space O(sum of all Catalan numbers up to n)
    static List<String> dp(int n) {
        List<List<String>> table = new ArrayList<>();
        table.add(new ArrayList<>(java.util.Collections.singletonList("")));
        for (int k = 1; k <= n; k++) {
            List<String> cur = new ArrayList<>();
            for (int i = 0; i < k; i++)
                for (String a : table.get(i))
                    for (String b : table.get(k - 1 - i)) cur.add("(" + a + ")" + b);
            table.add(cur);
        }
        return table.get(n);
    }

    /*
     * TIPS & TRICKS
     *  - "Generate all VALID X": do not generate-then-filter; add the validity rule as a pruning condition.
     *  - Parentheses rules: open < n, close < open. That is the whole problem.
     *  - Catalan numbers count: valid parentheses, binary trees with n nodes (96 Unique BST), triangulations,
     *    Dyck paths. Recurrence C(n) = sum C(i) * C(n-1-i) is exactly the DP above.
     *  - Related: 20, 32 Longest Valid, 301 Remove Invalid Parentheses, 241 Different Ways to Add
     *    Parentheses, 95 Unique BSTs II, 856, 921, 1541, 678.
     */

    public static void main(String[] args) {
        int[] catalan = {1, 1, 2, 5, 14, 42, 132, 429, 1430};
        for (int n = 0; n <= 8; n++) {
            List<String> bt = backtracking(n), d = dp(n);
            if (bt.size() != catalan[n] || d.size() != catalan[n]) throw new AssertionError("size n=" + n);
            Set<String> a = new HashSet<>(bt);
            if (a.size() != catalan[n] || !a.equals(new HashSet<>(d))) throw new AssertionError("content n=" + n);
            if (n <= 6 && !a.equals(new HashSet<>(bruteForce(n)))) throw new AssertionError("brute n=" + n);
        }
        Set<String> three = new HashSet<>(backtracking(3));
        for (String s : new String[] {"((()))", "(()())", "(())()", "()(())", "()()()"}) if (!three.contains(s)) throw new AssertionError("missing " + s);
        System.out.println("LC 22: all approaches passed");
    }
}
