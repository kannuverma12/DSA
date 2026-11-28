package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q218 | LeetCode 1541 - Minimum Insertions to Balance a Parentheses String   [Medium]
 * Topics: String, Stack, Greedy, Bracket Sequences
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1541 - Minimum Insertions to Balance a Parentheses String)
 *   https://leetcode.com/problems/minimum-insertions-to-balance-a-parentheses-string/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a parentheses string s containing only the characters '(' and ')'. A parentheses string is balanced if
 *   it can be formed using the following rules:
 *
 *   - The empty string is balanced.
 *   - If A is balanced, then '(' + A + '))' is balanced.
 *   - If A and B are balanced, then their concatenation is balanced.
 *
 *   In other words, every left parenthesis '(' must have a corresponding pair of two consecutive right parentheses '))'
 *   that comes after it, and every right parenthesis must belong to exactly one such matching pair.
 *
 *   For example, "())", "())(())))" and "(())())))" are balanced, while ")()", "()))" and "(()))" are not balanced.
 *
 *   You can insert the characters '(' and ')' at any position of the string to balance it if needed.
 *
 *   Return the minimum number of insertions needed to make s balanced.
 *
 *   Example 1:
 *
 *   Input: s = "(()))"
 *
 *   Output: 1
 *
 *   Explanation:
 *
 *   The second '(' is matched with two consecutive ')', but the first '(' has only one matching ')'. We need to insert one
 *   more ')' at the end to make the string "(())))", which is balanced.
 *
 *   Example 2:
 *
 *   Input: s = "())"
 *
 *   Output: 0
 *
 *   Explanation:
 *
 *   The string is already balanced because its '(' is followed by two consecutive ')', and both right parentheses belong
 *   to that matching pair.
 *
 *   Example 3:
 *
 *   Input: s = "))())("
 *
 *   Output: 3
 *
 *   Explanation:
 *
 *   Insert '(' at the beginning to match the first '))', and insert '))' at the end to match the last '('. Three
 *   insertions are needed in total.
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 10^5
 *   - s consists of '(' and ')' only.
 *
 * PROBLEM
 *   A string is BALANCED if every '(' is closed by TWO consecutive '))' that come after it, and every "))" closes an
 *   earlier '('. In one move insert '(' or ')' ANYWHERE. Return the minimum number of insertions to balance s.
 *   "(()))" -> 1 (the first '(' has only one ')' left: append one more)      "())" -> 0 (already balanced)
 *   "))())(" -> 3      "((((((" -> 12      (Each '(' needs exactly TWO ')' to close it.)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Q130 921 with a 2-for-1 closing rule: greedy balance counter
 *   Track `open` = number of '(' still waiting for their TWO closers. Scan left to right:
 *       '('           -> open++
 *       ')' ')' pair  -> consumes one open '(' ; if open == 0 we must INSERT a '(' first (+1)
 *       a lone ')'    (next char is not ')') -> insert one ')' to complete the pair (+1), then it consumes an open
 *                       '(' as above
 *   At the end every remaining open '(' needs TWO inserted ')' -> + 2 * open.
 *
 * STEP 2: EDGE CASES
 *   - a lone ')' at the very end ("())" scanned as "()" + "..." -> look ahead safely) ; ")))" -> needs insertions
 *   - consecutive ')' groups of odd length ("(()))))" ) - pair them left to right greedily
 *   - no parentheses ; only '(' -> 2 * n ; only ')' ->  ceil handling
 *   - the look-ahead index must not run past the end of the string
 */
public class Q218_LC1541_MinimumInsertionsToBalanceAParenthesesString {

    // APPROACH 1: Brute force - BFS over strings obtained by inserting one parenthesis at a time until the string is balanced.
    // Time exponential   Space exponential   (only for short inputs)
    static int bruteForce(String s) {
        Set<String> seen = new HashSet<>();
        Deque<String> level = new ArrayDeque<>();
        level.add(s);
        seen.add(s);
        for (int moves = 0; ; moves++) {
            Deque<String> next = new ArrayDeque<>();
            for (String cur : level) {
                if (balanced(cur)) return moves;
                for (int pos = 0; pos <= cur.length(); pos++)
                    for (char c : new char[] {'(', ')'}) {
                        String t = cur.substring(0, pos) + c + cur.substring(pos);
                        if (seen.add(t)) next.add(t);
                    }
            }
            level = next;
        }
    }

    private static boolean balanced(String s) {                                  // '(' closed by exactly "))"
        int open = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') open++;
            else {
                if (i + 1 >= s.length() || s.charAt(i + 1) != ')' || open == 0) return false;
                open--;
                i++;
            }
        }
        return open == 0;
    }

    // APPROACH 2: Stack of '(' with pair detection (explicit, easy to reason about).
    // Time O(n)   Space O(n)
    static int stack(String s) {
        Deque<Character> st = new ArrayDeque<>();
        int ins = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') { st.push('('); continue; }
            if (i + 1 < s.length() && s.charAt(i + 1) == ')') i++;                // consumed "))"
            else ins++;                                                            // lone ')': insert one more ')'
            if (st.isEmpty()) ins++;                                               // nothing to close: insert '('
            else st.pop();
        }
        return ins + 2 * st.size();
    }

    // APPROACH 3 (OPTIMAL): The same with an integer counter instead of a stack.
    // Time O(n)   Space O(1)
    static int counter(String s) {
        int open = 0, ins = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') { open++; continue; }
            if (i + 1 < s.length() && s.charAt(i + 1) == ')') i++; else ins++;
            if (open == 0) ins++; else open--;
        }
        return ins + 2 * open;
    }

    /*
     * TIPS & TRICKS
     *  - One bracket type => counters replace the stack. Generalise the "closers per opener" rule (here 2) into the
     *    transition `consume one opener per closing GROUP`.
     *  - Handle a lone ')' by completing the pair FIRST (+1), then match it with an opener (or insert '(' if none).
     *  - Count leftover openers x (closers needed per opener).
     *  - Related: Q130 921, Q138 678, 1249, 32 Longest Valid Parentheses, 22 (Q088), 856 (Q071), 2116.
     */

    public static void main(String[] args) {
        String[] in = {"(()))", "())", "))())(", "((((((", "", "(", ")", ")))", "()", "(()", "))(", "()()))"};
        int[] e = {1, 0, 3, 12, 0, 2, 2, 3, 1, 3, 4, 3};
        for (int i = 0; i < in.length; i++) {
            if (in[i].length() <= 5) e[i] = bruteForce(in[i]);                     // trust BFS for short inputs
            ck("stack", in[i], e[i], stack(in[i]));
            ck("counter", in[i], e[i], counter(in[i]));
        }
        ck("known1", "(()))", 1, counter("(()))"));
        ck("known2", "())", 0, counter("())"));
        ck("known3", "))())(", 3, counter("))())("));
        ck("known4", "((((((", 12, counter("(((((("));
        Random rnd = new Random(30);
        for (int it = 0; it < 300; it++) {
            StringBuilder sb = new StringBuilder();
            for (int k = rnd.nextInt(6); k > 0; k--) sb.append(rnd.nextBoolean() ? '(' : ')');
            int b = bruteForce(sb.toString());
            ck("random stack", sb.toString(), b, stack(sb.toString()));
            ck("random counter", sb.toString(), b, counter(sb.toString()));
        }
        System.out.println("LC 1541: all approaches passed");
    }

    private static void ck(String n, String in, int e, int g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
