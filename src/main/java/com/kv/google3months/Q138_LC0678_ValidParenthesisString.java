package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q138 | LeetCode 678 - Valid Parenthesis String   [Medium]
 * Topics: String, Dynamic Programming, Stack, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 678 - Valid Parenthesis String)
 *   https://leetcode.com/problems/valid-parenthesis-string/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s containing only three types of characters: '(', ')' and '*', return true if s is valid.
 *
 *   The following rules define a valid string:
 *
 *   - Any left parenthesis '(' must have a corresponding right parenthesis ')'.
 *   - Any right parenthesis ')' must have a corresponding left parenthesis '('.
 *   - Left parenthesis '(' must go before the corresponding right parenthesis ')'.
 *   - '*' could be treated as a single right parenthesis ')' or a single left parenthesis '(' or an empty string "".
 *
 *   Example 1:
 *
 *   Input: s = "()"
 *   Output: true
 *
 *   Example 2:
 *
 *   Input: s = "(*)"
 *   Output: true
 *
 *   Example 3:
 *
 *   Input: s = "(*))"
 *   Output: true
 *
 *   Example 4:
 *
 *   Input: s = "("
 *   Output: false
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 100
 *   - s[i] is '(', ')' or '*'.
 *
 * PROBLEM
 *   s contains '(', ')' and '*'. Each '*' may act as '(' , ')' or the empty string. Is s valid?
 *   "()" -> true      "(*)" -> true      "(*))" -> true      "(((" -> false      ")*(" -> false
 *
 * STEP 1: RECOGNISE THE PATTERN  -- a RANGE of possible balances (greedy), or two stacks
 *   A single counter is not enough because '*' makes the balance ambiguous. Track the set of reachable
 *   balances as an INTERVAL [lo, hi] (it is always contiguous):
 *       '('  -> lo++, hi++
 *       ')'  -> lo--, hi--
 *       '*'  -> lo-- (as ')'), hi++ (as '(')    [the empty option lies inside the range]
 *   - If hi < 0 at any time: too many ')' even if every '*' were '(' -> invalid.
 *   - Clamp lo to >= 0 (a negative balance can't be repaired: we may choose NOT to use a '*' as ')').
 *   - Valid iff lo == 0 at the end.
 *   Other solutions: recursion/DP over (index, balance), and two index stacks matching '(' to ')' / '*'.
 *
 * STEP 2: EDGE CASES
 *   - only stars ("***") -> true ; "*(" -> false (a '*' before '(' can never close it)
 *   - ")(" -> false ; empty string -> true
 *   - the ORDER matters: a '*' used as ')' must come AFTER the '(' it closes
 */
public class Q138_LC0678_ValidParenthesisString {

    // APPROACH 1: Recursion trying every role for each '*'.
    // Time O(3^k) (k stars)   Space O(n)
    static boolean bruteForce(String s) { return rec(s, 0, 0); }

    private static boolean rec(String s, int i, int bal) {
        if (bal < 0) return false;
        if (i == s.length()) return bal == 0;
        char c = s.charAt(i);
        if (c == '(') return rec(s, i + 1, bal + 1);
        if (c == ')') return rec(s, i + 1, bal - 1);
        return rec(s, i + 1, bal + 1) || rec(s, i + 1, bal - 1) || rec(s, i + 1, bal);
    }

    // APPROACH 2: Memoised DP over (index, balance).
    // Time O(n^2)   Space O(n^2)
    static boolean dp(String s) {
        int n = s.length();
        boolean[][] ok = new boolean[n + 1][n + 2];                        // ok[i][b]: suffix s[i..] can be valid with balance b open
        ok[n][0] = true;
        for (int i = n - 1; i >= 0; i--)
            for (int b = 0; b <= n; b++) {
                char c = s.charAt(i);
                boolean open = ok[i + 1][b + 1], close = b > 0 && ok[i + 1][b - 1], skip = ok[i + 1][b];
                ok[i][b] = c == '(' ? open : c == ')' ? close : open || close || skip;
            }
        return ok[0][0];
    }

    // APPROACH 3: Two stacks of indices - match each ')' with a '(' first, else a '*'; then leftover '(' need a LATER '*'.
    // Time O(n)   Space O(n)
    static boolean twoStacks(String s) {
        Deque<Integer> open = new ArrayDeque<>(), star = new ArrayDeque<>();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(') open.push(i);
            else if (c == '*') star.push(i);
            else if (!open.isEmpty()) open.pop();
            else if (!star.isEmpty()) star.pop();
            else return false;
        }
        while (!open.isEmpty() && !star.isEmpty()) if (open.pop() > star.pop()) return false;     // '*' must come after '('
        return open.isEmpty();
    }

    // APPROACH 4 (OPTIMAL): Greedy range of possible balances [lo, hi].
    // Time O(n)   Space O(1)
    static boolean greedyRange(String s) {
        int lo = 0, hi = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') { lo++; hi++; }
            else if (c == ')') { lo--; hi--; }
            else { lo--; hi++; }
            if (hi < 0) return false;                                      // too many ')' even with every '*' as '('
            lo = Math.max(lo, 0);                                          // a negative low end can be avoided by not using '*' as ')'
        }
        return lo == 0;
    }

    /*
     * TIPS & TRICKS
     *  - Wildcards that can take several roles => track a RANGE of reachable states instead of one value.
     *  - Two checks cooperate: hi < 0 (too many closers, early exit) and lo == 0 at the end (all openers closable).
     *  - Two-stack variant: pair ')' with '(' first (stronger), then use '*' - and verify order of leftovers.
     *  - Related: 20, 22, 32, 921, 1541 Minimum Insertions to Balance, 1249, 2116 Check if a Parentheses String
     *    Can Be Valid, 856.
     */

    public static void main(String[] args) {
        String[] in = {"()", "(*)", "(*))", "(((", ")*(", "*", "***", "*(", ")(", "", "(*()", "((*)", "(*)))", "*()", "())*"};
        boolean[] e = {true, true, true, false, false, true, true, false, false, true, true, true, false, true, false};
        for (int i = 0; i < in.length; i++) {
            ck("bruteForce", in[i], e[i], bruteForce(in[i]));
            ck("dp", in[i], e[i], dp(in[i]));
            ck("twoStacks", in[i], e[i], twoStacks(in[i]));
            ck("greedyRange", in[i], e[i], greedyRange(in[i]));
        }
        java.util.Random rnd = new java.util.Random(4);
        for (int it = 0; it < 5000; it++) {
            StringBuilder sb = new StringBuilder();
            for (int k = rnd.nextInt(14); k > 0; k--) sb.append("()*".charAt(rnd.nextInt(3)));
            boolean b = bruteForce(sb.toString());
            ck("rnd dp", sb.toString(), b, dp(sb.toString()));
            ck("rnd stacks", sb.toString(), b, twoStacks(sb.toString()));
            ck("rnd greedy", sb.toString(), b, greedyRange(sb.toString()));
        }
        System.out.println("LC 678: all approaches passed");
    }

    private static void ck(String n, String in, boolean e, boolean g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
