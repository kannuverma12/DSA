package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q073 | LeetCode 1190 - Reverse Substrings Between Each Pair of Parentheses   [Medium]
 * Topics: String, Stack, Bracket Sequences
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1190 - Reverse Substrings Between Each Pair of Parentheses)
 *   https://leetcode.com/problems/reverse-substrings-between-each-pair-of-parentheses/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a string s that consists of lower case English letters and brackets.
 *
 *   Reverse the strings in each pair of matching parentheses, starting from the innermost one.
 *
 *   Your result should not contain any brackets.
 *
 *   Example 1:
 *
 *   Input: s = "(abcd)"
 *   Output: "dcba"
 *
 *   Example 2:
 *
 *   Input: s = "(u(love)i)"
 *   Output: "iloveu"
 *   Explanation: The substring "love" is reversed first, then the whole string is reversed.
 *
 *   Example 3:
 *
 *   Input: s = "(ed(et(oc))el)"
 *   Output: "leetcode"
 *   Explanation: First, we reverse the substring "oc", then "etco", and finally, the whole string.
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 2000
 *   - s only contains lower case English characters and parentheses.
 *   - It is guaranteed that all parentheses are balanced.
 *
 * PROBLEM
 *   Reverse the characters inside every pair of matching parentheses, starting from the INNERMOST pair,
 *   and return the string without any brackets.
 *   "(u(love)i)" -> "iloveu"      "(ed(et(oc))el)" -> "leetcode"
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Nested structure, inside-out processing => STACK. Three solutions with different cost:
 *     (a) STACK of StringBuilders: '(' opens a new buffer; ')' reverses the finished buffer and appends
 *         it to the parent                                        O(n^2) worst (copy per ')')
 *     (b) STACK of indices + in-place reversal of the char array   O(n^2) worst
 *     (c) WORMHOLE / teleport: pre-match brackets, then walk once; at a bracket jump to its partner and
 *         flip the direction of travel. Every character is visited once  -> O(n)
 *
 * STEP 2: EDGE CASES
 *   - no parentheses ; empty content "()" ; adjacent groups "(ab)(cd)"
 *   - deep nesting "((((a))))" (even depth -> original order)
 *   - the answer must not contain '(' or ')'
 */
public class Q073_LC1190_ReverseSubstringsBetweenEachPairOfParentheses {

    // APPROACH 1: Stack of StringBuilders.
    // Time O(n^2)   Space O(n)
    static String stackOfBuilders(String s) {
        Deque<StringBuilder> st = new ArrayDeque<>();
        StringBuilder cur = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '(') { st.push(cur); cur = new StringBuilder(); }
            else if (c == ')') { cur.reverse(); st.peek().append(cur); cur = st.pop(); }
            else cur.append(c);
        }
        return cur.toString();
    }

    // APPROACH 2: Stack of '(' positions; reverse the segment inside a char[] when ')' arrives; strip at the end.
    // Time O(n^2)   Space O(n)
    static String inPlaceReverse(String s) {
        char[] a = s.toCharArray();
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < a.length; i++) {
            if (a[i] == '(') st.push(i);
            else if (a[i] == ')') {
                int l = st.pop() + 1, r = i - 1;
                while (l < r) { char t = a[l]; a[l++] = a[r]; a[r--] = t; }
            }
        }
        StringBuilder sb = new StringBuilder();
        for (char c : a) if (c != '(' && c != ')') sb.append(c);
        return sb.toString();
    }

    // APPROACH 3 (OPTIMAL): "Wormhole" - precompute matching pairs, jump on brackets, flip direction.
    // Time O(n)   Space O(n)
    static String wormhole(String s) {
        int n = s.length();
        int[] pair = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (s.charAt(i) == '(') st.push(i);
            else if (s.charAt(i) == ')') { int j = st.pop(); pair[i] = j; pair[j] = i; }
        }
        StringBuilder sb = new StringBuilder();
        int i = 0, dir = 1;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '(' || c == ')') { i = pair[i]; dir = -dir; }     // teleport to the partner, reverse travel
            else sb.append(c);
            i += dir;
        }
        return sb.toString();
    }

    /*
     * TIPS & TRICKS
     *  - Nested "do something inside-out" => stack. When the cost of repeated copying matters, look for a
     *    traversal trick: here, jump to the matching bracket and reverse direction.
     *  - Precompute bracket pairs with one stack pass; use the `pair[]` array for O(1) jumps.
     *  - Related: 394 Decode String, 726 Number of Atoms, 20, 856, 1021, 224/772 (nested expressions),
     *    1249 Minimum Remove to Make Valid Parentheses.
     */

    public static void main(String[] args) {
        String[] in = {"(abcd)", "(u(love)i)", "(ed(et(oc))el)", "a(bcdefghijkl(mno)p)q", "abc", "", "()", "(ab)(cd)", "((((a))))", "(a(b)c)"};
        String[] e = {"dcba", "iloveu", "leetcode", "apmnolkjihgfedcbq", "abc", "", "", "badc", "a", "cba"};
        for (int i = 0; i < in.length; i++) {
            ck("stackOfBuilders", e[i], stackOfBuilders(in[i]));
            ck("inPlaceReverse", e[i], inPlaceReverse(in[i]));
            ck("wormhole", e[i], wormhole(in[i]));
        }
        System.out.println("LC 1190: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected \"" + e + "\" got \"" + g + "\""); }
}
