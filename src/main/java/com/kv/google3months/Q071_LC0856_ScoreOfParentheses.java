package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q071 | LeetCode 856 - Score of Parentheses   [Medium]
 * Topics: String, Stack, Bracket Sequences
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 856 - Score of Parentheses)
 *   https://leetcode.com/problems/score-of-parentheses/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a balanced parentheses string s, return the score of the string.
 *
 *   The score of a balanced parentheses string is based on the following rule:
 *
 *   - "()" has score 1.
 *   - AB has score A + B, where A and B are balanced parentheses strings.
 *   - (A) has score 2 * A, where A is a balanced parentheses string.
 *
 *   Example 1:
 *
 *   Input: s = "()"
 *   Output: 1
 *
 *   Example 2:
 *
 *   Input: s = "(())"
 *   Output: 2
 *
 *   Example 3:
 *
 *   Input: s = "()()"
 *   Output: 2
 *
 *   Constraints:
 *
 *   - 2 <= s.length <= 50
 *   - s consists of only '(' and ')'.
 *   - s is a balanced parentheses string.
 *
 * PROBLEM
 *   Balanced parentheses string. Score rules: "()" = 1 ; "AB" = A + B ; "(A)" = 2 * A.
 *   "()" -> 1    "(())" -> 2    "()()" -> 2    "(()(()))" -> 6
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   The rules are recursive, so three natural implementations exist:
 *     (a) STACK of partial scores: '(' pushes 0; ')' pops v and adds max(2*v, 1) to the new top.
 *     (b) RECURSION: split the string into balanced primitive parts; score("(X)") = max(1, 2*score(X)).
 *     (c) DEPTH TRICK: each "()" contributes 2^(depth) where depth = number of enclosing pairs -
 *         a single pass with a counter, O(1) space.
 *
 * STEP 2: EDGE CASES
 *   - "()" -> 1 (empty inner = 1, not 0: that is the max(1, 2*v) part)
 *   - deep nesting up to 2^(depth) (int is fine for length <= 50)
 *   - concatenations of primitives
 */
public class Q071_LC0856_ScoreOfParentheses {

    // APPROACH 1: Stack of running scores.
    // Time O(n)   Space O(n)
    static int stack(String s) {
        Deque<Integer> st = new ArrayDeque<>();
        st.push(0);                                         // score of the current (outermost) frame
        for (char c : s.toCharArray()) {
            if (c == '(') st.push(0);
            else {
                int inner = st.pop();
                st.push(st.pop() + Math.max(2 * inner, 1)); // "()" -> 1, "(X)" -> 2X
            }
        }
        return st.pop();
    }

    // APPROACH 2: Divide and conquer by balanced primitives.
    // Time O(n^2) worst (rescans nested levels)   Space O(n) recursion
    static int recursion(String s) { return solve(s, 0, s.length()); }

    private static int solve(String s, int lo, int hi) {         // [lo, hi) is balanced
        int ans = 0, bal = 0;
        for (int i = lo; i < hi; i++) {
            bal += s.charAt(i) == '(' ? 1 : -1;
            if (bal == 0) {                                  // one primitive s[lo..i] finished
                if (i - lo == 1) ans += 1;
                else ans += 2 * solve(s, lo + 1, i);
                lo = i + 1;
            }
        }
        return ans;
    }

    // APPROACH 3 (OPTIMAL): Depth counting - every "()" adds 2^depth.
    // Time O(n)   Space O(1)
    static int depthCounting(String s) {
        int ans = 0, depth = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') depth++;
            else {
                depth--;
                if (s.charAt(i - 1) == '(') ans += 1 << depth;   // a core "()" at this nesting depth
            }
        }
        return ans;
    }

    /*
     * TIPS & TRICKS
     *  - Bracket problems: stack, or a BALANCE counter when only the depth matters.
     *  - Nested doubling => 2^depth for each innermost "()". Spot the pattern by listing small cases.
     *  - `max(2*inner, 1)` encodes both rules in one expression.
     *  - Related: 20 Valid Parentheses, 22 Generate Parentheses, 32 Longest Valid, 921, 1541, 678, 1190,
     *    1021 Remove Outermost Parentheses, 1111 Maximum Nesting Depth of Two Valid Parentheses Strings.
     */

    public static void main(String[] args) {
        String[] s = {"()", "(())", "()()", "(()(()))", "((()))", "()(())", "(()())", "((()()))()"};
        int[] e = {1, 2, 2, 6, 4, 3, 4, 9};
        for (int i = 0; i < s.length; i++) {
            ck("stack", e[i], stack(s[i]));
            ck("recursion", e[i], recursion(s[i]));
            ck("depthCounting", e[i], depthCounting(s[i]));
        }
        System.out.println("LC 856: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
