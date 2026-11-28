package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Core 1 of 8

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 20 - Valid Parentheses   [Easy]
 * Topics: String, Stack
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/valid-parentheses/)
 *   Given a string of the characters ( ) { } [ ], decide whether it is valid: every opening
 *   bracket is closed by the same type, brackets close in the correct order, and every closing
 *   bracket has a matching opening one.
 *     "()" -> true     "()[]{}" -> true     "(]" -> false     "([])" -> true     "([)]" -> false
 *   Constraints: 1 <= length <= 10^4.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "most recent unmatched thing" = STACK
 *   A closing bracket must match the LAST opening bracket not yet closed. "Last in, first out"
 *   is exactly a stack. Push openers; on a closer, the top must be its partner.
 *
 * EDGE CASES
 *   - closer with an empty stack: ")" -> false
 *   - leftovers at the end: "((" -> false (stack must be empty)
 *   - odd length can never be valid (cheap early exit)
 *
 * TIPS
 *   - Push the EXPECTED closer instead of the opener: then the check is a single equality.
 *   - With only ONE bracket type a counter suffices (LC 921, 1541); with several you need the stack.
 */
public class C01_LC0020_ValidParentheses {

    /** Approach 1 - repeatedly delete "()", "[]", "{}". Time O(n^2), Space O(n). */
    static boolean removePairs(String s) {
        String prev;
        do {
            prev = s;
            s = s.replace("()", "").replace("[]", "").replace("{}", "");
        } while (!s.equals(prev));
        return s.isEmpty();
    }

    /** Approach 2 - stack of expected closers (optimal). Time O(n), Space O(n). */
    static boolean stack(String s) {
        if (s.length() % 2 == 1) return false;
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(') st.push(')');
            else if (c == '[') st.push(']');
            else if (c == '{') st.push('}');
            else if (st.isEmpty() || st.pop() != c) return false;
        }
        return st.isEmpty();
    }

    public static void main(String[] args) {
        String[] ok = {"()", "()[]{}", "([])", "{[()()]}"}, bad = {"(]", "([)]", ")", "((", "(", "]["};
        for (String s : ok) check(s, true);
        for (String s : bad) check(s, false);
        Random rnd = new Random(7);
        char[] alpha = "()[]{}".toCharArray();
        for (int t = 0; t < 5000; t++) {
            StringBuilder sb = new StringBuilder();
            int n = 1 + rnd.nextInt(10);
            for (int i = 0; i < n; i++) sb.append(alpha[rnd.nextInt(6)]);
            check(sb.toString(), removePairs(sb.toString()));
        }
        System.out.println("LC 20: all approaches passed");
    }

    private static void check(String s, boolean exp) {
        if (removePairs(s) != exp || stack(s) != exp) throw new AssertionError(s + " expected " + exp);
    }
}
