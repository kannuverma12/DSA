package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * Q234 | LeetCode 32 - Longest Valid Parentheses   [Hard]
 * Topics: String, Dynamic Programming, Stack, Bracket Sequences
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 32 - Longest Valid Parentheses)
 *   https://leetcode.com/problems/longest-valid-parentheses/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string containing just the characters '(' and ')', return the length of the longest valid (well-formed)
 *   parentheses substring.
 *
 *   Example 1:
 *
 *   Input: s = "(()"
 *   Output: 2
 *   Explanation: The longest valid parentheses substring is "()".
 *
 *   Example 2:
 *
 *   Input: s = ")()())"
 *   Output: 4
 *   Explanation: The longest valid parentheses substring is "()()".
 *
 *   Example 3:
 *
 *   Input: s = ""
 *   Output: 0
 *
 *   Constraints:
 *
 *   - 0 <= s.length <= 3 * 10^4
 *   - s[i] is '(', or ')'.
 *
 * PROBLEM
 *   s contains only '(' and ')'. Return the length of the LONGEST VALID (well-formed, contiguous) parentheses substring.
 *   "(()" -> 2      ")()())" -> 4      "" -> 0      "()(()" -> 2      "()(())" -> 6
 *
 * STEP 1: RECOGNISE THE PATTERN  -- four classic solutions of increasing elegance
 *   (a) BRUTE FORCE: check every even-length substring with a balance counter - O(n^2).
 *   (b) STACK OF INDICES: push -1 as a base; for '(' push its index; for ')' pop - if the stack becomes empty push the current
 *       index as the new base, else the valid run ends here: length = i - stack.peek().  O(n).
 *   (c) DP: dp[i] = length of the longest valid substring ENDING at i.
 *           s[i] == ')' and s[i-1] == '(' : dp[i] = dp[i-2] + 2
 *           s[i] == ')' and s[i-1] == ')' and s[i - dp[i-1] - 1] == '(' : dp[i] = dp[i-1] + 2 + dp[i - dp[i-1] - 2]
 *   (d) TWO PASSES with counters and no extra space: scan left to right with open/close counts (reset when close > open;
 *       record 2 * close when open == close), then scan right to left with the roles swapped (reset when open > close) - the
 *       second pass catches strings like "(()" where '(' dominate.
 *
 * STEP 2: EDGE CASES
 *   - empty string ; no valid pair ; "()()" (adjacent valid blocks join) ; ")(" ; "(()" (answer 2, not 3)
 *   - the base index -1 in the stack approach (so a valid run starting at index 0 has length i - (-1))
 *   - dp index bounds: i - dp[i-1] - 1 >= 0 and i - dp[i-1] - 2 >= 0 checks
 */
public class Q234_LC0032_LongestValidParentheses {

    // APPROACH 1: Brute force - test every substring of even length with a balance counter.
    // Time O(n^2)   Space O(1)
    static int bruteForce(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            int bal = 0;
            for (int j = i; j < s.length(); j++) {
                bal += s.charAt(j) == '(' ? 1 : -1;
                if (bal < 0) break;                                           // can never recover
                if (bal == 0) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Stack of indices with a base marker.
    // Time O(n)   Space O(n)
    static int stack(String s) {
        Deque<Integer> st = new ArrayDeque<>();
        st.push(-1);                                                          // index just BEFORE the current valid run
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') st.push(i);
            else {
                st.pop();
                if (st.isEmpty()) st.push(i);                                 // unmatched ')': new base
                else best = Math.max(best, i - st.peek());
            }
        }
        return best;
    }

    // APPROACH 3: Dynamic programming - dp[i] = longest valid substring ending at i.
    // Time O(n)   Space O(n)
    static int dp(String s) {
        int n = s.length(), best = 0;
        int[] dp = new int[n];
        for (int i = 1; i < n; i++) {
            if (s.charAt(i) != ')') continue;
            if (s.charAt(i - 1) == '(') dp[i] = (i >= 2 ? dp[i - 2] : 0) + 2;
            else if (i - dp[i - 1] - 1 >= 0 && s.charAt(i - dp[i - 1] - 1) == '(')
                dp[i] = dp[i - 1] + 2 + (i - dp[i - 1] - 2 >= 0 ? dp[i - dp[i - 1] - 2] : 0);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    // APPROACH 4: Two scans with open/close counters, O(1) space.
    // Time O(n)   Space O(1)
    static int twoCounters(String s) {
        int open = 0, close = 0, best = 0;
        for (int i = 0; i < s.length(); i++) {                                // left to right
            if (s.charAt(i) == '(') open++; else close++;
            if (open == close) best = Math.max(best, 2 * close);
            else if (close > open) { open = 0; close = 0; }
        }
        open = 0;
        close = 0;
        for (int i = s.length() - 1; i >= 0; i--) {                           // right to left
            if (s.charAt(i) == '(') open++; else close++;
            if (open == close) best = Math.max(best, 2 * open);
            else if (open > close) { open = 0; close = 0; }
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Longest valid parentheses SUBSTRING" => stack of INDICES with a -1 base (length = i - top), or dp over end positions,
     *    or two counter scans (left-to-right then right-to-left to fix the open-heavy case).
     *  - The index stack remembers where the last unmatched position is; popping to empty means a new unmatched ')' became the base.
     *  - Do not confuse with 20 Valid Parentheses (boolean) or 22 (generate) or 921/1541 (insert/delete).
     *  - Related: Q130 921, Q218 1541, Q138 678, Q088 22, Q071 856, 1963, 1249.
     */

    public static void main(String[] args) {
        String[] in = {"(()", ")()())", "", "()(()", "()(())", "((()))", ")(", "()()", "(()())", "))))((((", "()(()()(", "((())()(()"};
        int[] e = {2, 4, 0, 2, 6, 6, 0, 4, 6, 0, 4, 4};
        for (int i = 0; i < in.length; i++) {
            e[i] = bruteForce(in[i]);
            ck("stack", in[i], e[i], stack(in[i]));
            ck("dp", in[i], e[i], dp(in[i]));
            ck("twoCounters", in[i], e[i], twoCounters(in[i]));
        }
        ck("known1", "(()", 2, stack("(()"));
        ck("known2", ")()())", 4, stack(")()())"));
        ck("known3", "()(())", 6, stack("()(())"));
        Random rnd = new Random(5);
        for (int it = 0; it < 5000; it++) {
            StringBuilder sb = new StringBuilder();
            for (int k = rnd.nextInt(20); k > 0; k--) sb.append(rnd.nextBoolean() ? '(' : ')');
            int b = bruteForce(sb.toString());
            ck("random stack", sb.toString(), b, stack(sb.toString()));
            ck("random dp", sb.toString(), b, dp(sb.toString()));
            ck("random counters", sb.toString(), b, twoCounters(sb.toString()));
        }
        System.out.println("LC 32: all approaches passed");
    }

    private static void ck(String n, String in, int e, int g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
