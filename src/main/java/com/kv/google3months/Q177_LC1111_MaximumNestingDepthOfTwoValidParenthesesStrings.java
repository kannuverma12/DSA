package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q177 | LeetCode 1111 - Maximum Nesting Depth of Two Valid Parentheses Strings   [Medium]
 * Topics: String, Stack, Bracket Sequences, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1111 - Maximum Nesting Depth of Two Valid Parentheses Strings)
 *   https://leetcode.com/problems/maximum-nesting-depth-of-two-valid-parentheses-strings/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A string is a valid parentheses string (denoted VPS) if and only if it consists of "(" and ")" characters only, and:
 *
 *   - It is the empty string, or
 *   - It can be written as AB (A concatenated with B), where A and B are VPS's, or
 *   - It can be written as (A), where A is a VPS.
 *
 *   We can similarly define the nesting depth depth(S) of any VPS S as follows:
 *
 *   - depth("") = 0
 *   - depth(A + B) = max(depth(A), depth(B)), where A and B are VPS's
 *   - depth("(" + A + ")") = 1 + depth(A), where A is a VPS.
 *
 *   For example, "", "()()", and "()(()())" are VPS's (with nesting depths 0, 1, and 2), and ")(" and "(()" are not VPS's.
 *
 *   Given a VPS seq, split it into two disjoint subsequences A and B, such that A and B are VPS's (and A.length + B.length
 *   = seq.length). The subsequences may not necessarily be contiguous.
 *
 *   For example, for the sequence 123456789, one possible split is:
 *
 *   	A = {1, 3, 5, 7, 9},
 *
 *   	B = {2, 4, 6, 8}.
 *
 *   This corresponds to the output [0, 1, 0, 1, 0, 1, 0, 1, 0]  where 0 indicates membership in A and 1 indicates
 *   membership in B.
 *
 *   Now choose any such A and B such that max(depth(A), depth(B)) is the minimum possible value.
 *
 *   Return an answer array (of length seq.length) that encodes such a choice of A and B:  answer[i] = 0 if seq[i] is part
 *   of A, else answer[i] = 1.  Note that even though multiple answers may exist, you may return any of them.
 *
 *   Example 1:
 *
 *   Input: seq = "(()())"
 *   Output: [0,1,1,1,1,0]
 *
 *   Example 2:
 *
 *   Input: seq = "()(())()"
 *   Output: [0,0,0,1,1,0,1,1]
 *
 *   Constraints:
 *
 *   - 1 <= seq.size <= 10000
 *
 * PROBLEM
 *   Given a valid parentheses string `seq`, split its characters into TWO disjoint subsequences A and B (every
 *   character goes to exactly one), both valid parentheses strings, such that max(depth(A), depth(B)) is MINIMISED.
 *   Return answer[i] = 0 if seq[i] belongs to A, 1 if it belongs to B (any optimal split).
 *   "(()())" -> [0,1,1,1,1,0]  (A = "()" , B = "()()" ... depths 1 and 1)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- distribute the nesting levels alternately
 *   If the nesting depth of the whole string is D, the BEST possible max-depth is ceil(D / 2): split the D "layers"
 *   evenly between A and B. A bracket pair at nesting level d (1-based) goes to string (d mod 2). Each pair keeps
 *   its '(' and ')' together, so both subsequences stay balanced, and consecutive levels are separated into
 *   different strings.
 *   Implementation: keep a depth counter; for '(' depth++ then assign depth % 2; for ')' assign depth % 2 then
 *   depth--. (Or assign by the current stack size.)
 *
 * STEP 2: EDGE CASES
 *   - a flat string "()()()" - depth 1: everything may go to A (or alternate; the max depth is 1 either way)
 *   - deep nesting "((((" ... - depths split into ceil(D/2)
 *   - the answer is not unique: tests must VALIDATE (both subsequences valid, minimal max depth) not compare arrays
 */
public class Q177_LC1111_MaximumNestingDepthOfTwoValidParenthesesStrings {

    // APPROACH 1: Brute force - try every assignment of the characters to A / B (n <= 14).
    // Time O(2^n * n)   Space O(n)
    static int[] bruteForce(String seq) {
        int n = seq.length(), bestDepth = Integer.MAX_VALUE, bestMask = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            int[] assign = new int[n];
            for (int i = 0; i < n; i++) assign[i] = mask >> i & 1;
            int d = maxDepth(seq, assign);
            if (d < bestDepth) { bestDepth = d; bestMask = mask; }
        }
        int[] res = new int[n];
        for (int i = 0; i < n; i++) res[i] = bestMask >> i & 1;
        return res;
    }

    // APPROACH 2 (OPTIMAL): Depth parity - the pair at nesting level d goes to d % 2.
    // Time O(n)   Space O(1) besides the output
    static int[] depthParity(String seq) {
        int[] res = new int[seq.length()];
        int depth = 0;
        for (int i = 0; i < seq.length(); i++) {
            if (seq.charAt(i) == '(') { depth++; res[i] = depth % 2; }
            else { res[i] = depth % 2; depth--; }
        }
        return res;
    }

    // APPROACH 3: Stack based - alternate the group by the SIZE of the stack at the moment of the push (same split,
    // written the way "match the pair" problems are usually coded).
    // Time O(n)   Space O(n)
    static int[] stackBased(String seq) {
        int[] res = new int[seq.length()];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < seq.length(); i++) {
            if (seq.charAt(i) == '(') { res[i] = st.size() % 2; st.push(i); }
            else res[i] = res[st.pop()];                                  // a ')' joins the group of its '('
        }
        return res;
    }

    // Validator: both subsequences valid and returns max(depth A, depth B); -1 if invalid.
    static int maxDepth(String seq, int[] assign) {
        int[] bal = new int[2], depth = new int[2];
        for (int i = 0; i < seq.length(); i++) {
            int g = assign[i];
            bal[g] += seq.charAt(i) == '(' ? 1 : -1;
            if (bal[g] < 0) return Integer.MAX_VALUE;                     // invalid
            depth[g] = Math.max(depth[g], bal[g]);
        }
        return bal[0] == 0 && bal[1] == 0 ? Math.max(depth[0], depth[1]) : Integer.MAX_VALUE;
    }

    /*
     * TIPS & TRICKS
     *  - "Split a bracket string into two valid ones minimising depth" => distribute LEVELS alternately; optimum is
     *    ceil(maxDepth / 2).
     *  - Assign '(' and its matching ')' to the SAME group (use the depth/stack height) so each subsequence stays
     *    balanced.
     *  - For "any valid answer" problems write a CHECKER (validity + optimality) rather than comparing arrays.
     *  - Related: 856 (Q071), 1021 Remove Outermost Parentheses, 921 (Q130), 1190 (Q073), 1541, 678 (Q138), 22 (Q088).
     */

    public static void main(String[] args) {
        String[] in = {"(()())", "()(())()", "()()()", "((()))", "(())", "()", "((()())(()))", "(()(()))()"};
        for (String s : in) {
            int d = 0, cur = 0;
            for (char c : s.toCharArray()) { cur += c == '(' ? 1 : -1; d = Math.max(d, cur); }
            int optimum = (d + 1) / 2;
            if (s.length() <= 14) {
                int best = maxDepth(s, bruteForce(s));
                if (best != optimum) throw new AssertionError("brute optimum differs from ceil(D/2) for " + s);
            }
            if (maxDepth(s, depthParity(s)) != optimum) throw new AssertionError("depthParity not optimal for " + s);
            if (maxDepth(s, stackBased(s)) != optimum) throw new AssertionError("stackBased not optimal for " + s);
        }
        System.out.println("LC 1111: all approaches passed");
    }
}
