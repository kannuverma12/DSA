package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q130 | LeetCode 921 - Minimum Add to Make Parentheses Valid   [Medium]
 * Topics: String, Stack, Greedy, Bracket Sequences
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 921 - Minimum Add to Make Parentheses Valid)
 *   https://leetcode.com/problems/minimum-add-to-make-parentheses-valid/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A parentheses string is valid if and only if:
 *
 *   - It is the empty string,
 *   - It can be written as AB (A concatenated with B), where A and B are valid strings, or
 *   - It can be written as (A), where A is a valid string.
 *
 *   You are given a parentheses string s. In one move, you can insert a parenthesis at any position of the string.
 *
 *   - For example, if s = "()))", you can insert an opening parenthesis to be "(()))" or a closing parenthesis to be
 *     "())))".
 *
 *   Return the minimum number of moves required to make s valid.
 *
 *   Example 1:
 *
 *   Input: s = "())"
 *   Output: 1
 *
 *   Example 2:
 *
 *   Input: s = "((("
 *   Output: 3
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 1000
 *   - s[i] is either '(' or ')'.
 *
 * PROBLEM
 *   s consists of '(' and ')'. In one move insert a parenthesis at any position. Return the minimum number of
 *   insertions to make s valid.   "())" -> 1      "(((" -> 3      "()))((" -> 4
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the BALANCE COUNTER (a stack that only counts)
 *   Scan left to right keeping `open` = number of currently unmatched '('.
 *       '('            -> open++
 *       ')' with open>0 -> match it: open--
 *       ')' with open==0 -> unmatched ')' - needs an inserted '(' : add++
 *   At the end every remaining unmatched '(' needs an inserted ')'. Answer = add + open.
 *   A stack of characters works identically but stores only identical symbols - a counter is enough.
 *
 * STEP 2: EDGE CASES
 *   - empty string -> 0 ; already valid -> 0 ; only closing / only opening brackets
 *   - ')' arriving when the balance is 0 must be counted immediately (you cannot "borrow" a later '(')
 *   - alternating ")(" -> 2
 */
public class Q130_LC0921_MinimumAddToMakeParenthesesValid {

    // APPROACH 1: Explicit stack - pop matching pairs, whatever remains is the answer.
    // Time O(n)   Space O(n)
    static int stack(String s) {
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == ')' && !st.isEmpty() && st.peek() == '(') st.pop();
            else st.push(c);
        }
        return st.size();
    }

    // APPROACH 2 (OPTIMAL): Balance counter - unmatched '(' and unmatched ')' tracked separately.
    // Time O(n)   Space O(1)
    static int counters(String s) {
        int open = 0, needOpen = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') open++;
            else if (open > 0) open--;
            else needOpen++;                       // a ')' with nothing to match
        }
        return open + needOpen;
    }

    // APPROACH 3: Prefix-balance view - the answer is (-minimum prefix balance) + (final balance + that).
    // balance = (#open - #close) of each prefix; deficit = -min(0, minBalance); leftover = finalBalance + deficit.
    // Time O(n)   Space O(1)
    static int prefixBalance(String s) {
        int balance = 0, min = 0;
        for (char c : s.toCharArray()) {
            balance += c == '(' ? 1 : -1;
            min = Math.min(min, balance);
        }
        return -min + (balance - min);
    }

    /*
     * TIPS & TRICKS
     *  - Parentheses with ONE bracket type => a stack degenerates into an integer counter.
     *  - The minimum prefix balance tells you how many '(' you must add up front; the final balance (adjusted)
     *    tells you how many ')' to append.
     *  - Unmatched ')' cannot be fixed later by a '(' that appears after it - handle it on the spot.
     *  - Related: 1249 Minimum Remove to Make Valid Parentheses, 1541 Minimum Insertions to Balance (2 ')' per
     *    '('), 678 Valid Parenthesis String (wildcards), 20, 32, 22, 856, 1963.
     */

    public static void main(String[] args) {
        String[] in = {"())", "(((", "()", "()))((", "", ")(", "(()", "((()))", "))))", "()()()", "(()))("};
        int[] e = {1, 3, 0, 4, 0, 2, 1, 0, 4, 0, 2};
        for (int i = 0; i < in.length; i++) {
            ck("stack", in[i], e[i], stack(in[i]));
            ck("counters", in[i], e[i], counters(in[i]));
            ck("prefixBalance", in[i], e[i], prefixBalance(in[i]));
        }
        System.out.println("LC 921: all approaches passed");
    }

    private static void ck(String n, String in, int e, int g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
