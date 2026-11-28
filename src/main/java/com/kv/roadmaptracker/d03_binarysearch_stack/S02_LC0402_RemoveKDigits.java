package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Stretch 2 of 3

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q064 | LeetCode 402 - Remove K Digits   [Medium]
 * Topics: String, Stack, Greedy, Monotonic Stack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 402 - Remove K Digits)
 *   https://leetcode.com/problems/remove-k-digits/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given string num representing a non-negative integer num, and an integer k, return the smallest possible integer after
 *   removing k digits from num.
 *
 *   Example 1:
 *
 *   Input: num = "1432219", k = 3
 *   Output: "1219"
 *   Explanation: Remove the three digits 4, 3, and 2 to form the new number 1219 which is the smallest.
 *
 *   Example 2:
 *
 *   Input: num = "10200", k = 1
 *   Output: "200"
 *   Explanation: Remove the leading 1 and the number is 200. Note that the output must not contain leading zeroes.
 *
 *   Example 3:
 *
 *   Input: num = "10", k = 2
 *   Output: "0"
 *   Explanation: Remove all the digits from the number and it is left with nothing which is 0.
 *
 *   Constraints:
 *
 *   - 1 <= k <= num.length <= 10^5
 *   - num consists of only digits.
 *   - num does not have any leading zeros except for the zero itself.
 *
 * PROBLEM
 *   Given a non-negative integer as a string num and k, remove exactly k digits so the remaining number
 *   is the SMALLEST possible. No leading zeros in the result ("0" if empty).
 *   "1432219", k=3 -> "1219"     "10200", k=1 -> "200"     "10", k=2 -> "0"
 *
 * STEP 1: RECOGNISE THE PATTERN  -- GREEDY + MONOTONIC (increasing) STACK
 *   Compare numbers digit by digit from the left: the earliest digit matters most. So scanning left to
 *   right, whenever the previous kept digit is GREATER than the current digit, removing the previous
 *   one makes the number smaller (a "peak" is removed). That is exactly a monotonic INCREASING stack
 *   that pops while top > current and removals remain.
 *   Leftover removals (digits already non-decreasing) are taken from the END.
 *
 * STEP 2: EDGE CASES
 *   - k == length -> "0"
 *   - leading zeros after removal ("10200" -> "0200" -> "200"), all zeros -> "0"
 *   - already increasing ("12345", k=2 -> "123") -> trim from the end
 *   - equal digits (do not pop on equality) ; k = 0
 */
public class S02_LC0402_RemoveKDigits {

    // APPROACH 1: Brute force-greedy - k times remove the FIRST digit that is larger than its successor
    // (or the last digit). Correct but quadratic.
    // Time O(n * k)   Space O(n)
    static String repeatedRemoval(String num, int k) {
        StringBuilder sb = new StringBuilder(num);
        for (int r = 0; r < k; r++) {
            int i = 0;
            while (i < sb.length() - 1 && sb.charAt(i) <= sb.charAt(i + 1)) i++;
            sb.deleteCharAt(i);
        }
        return strip(sb);
    }

    // APPROACH 2 (OPTIMAL): Monotonic increasing stack (one pass).
    // Time O(n)   Space O(n)
    static String monotonicStack(String num, int k) {
        Deque<Character> st = new ArrayDeque<>();
        for (char c : num.toCharArray()) {
            while (k > 0 && !st.isEmpty() && st.peekLast() > c) { st.pollLast(); k--; }
            st.addLast(c);
        }
        while (k-- > 0 && !st.isEmpty()) st.pollLast();          // remaining removals from the tail
        StringBuilder sb = new StringBuilder();
        for (char c : st) sb.append(c);
        return strip(sb);
    }

    // APPROACH 3: Same with a char[] used as the stack (no boxing).
    // Time O(n)   Space O(n)
    static String arrayStack(String num, int k) {
        char[] st = new char[num.length()];
        int top = 0, remove = k;
        for (int i = 0; i < num.length(); i++) {
            char c = num.charAt(i);
            while (remove > 0 && top > 0 && st[top - 1] > c) { top--; remove--; }
            st[top++] = c;
        }
        top -= remove;                                            // remaining removals from the tail
        return strip(new StringBuilder(new String(st, 0, Math.max(top, 0))));
    }

    private static String strip(CharSequence s) {
        int i = 0;
        while (i < s.length() && s.charAt(i) == '0') i++;
        return i == s.length() ? "0" : s.subSequence(i, s.length()).toString();
    }

    /*
     * TIPS & TRICKS
     *  - "Smallest/largest number after deleting k digits/chars" => monotonic stack with a removal budget.
     *    Smallest -> increasing stack (pop while top > cur); largest -> decreasing stack.
     *  - After the scan, leftover k must be dropped from the END of the stack.
     *  - Strip leading zeros AFTER building; empty -> "0".
     *  - Related: 316/1081 Remove Duplicate Letters / Smallest Subsequence, 321 Create Maximum Number,
     *    738 Monotone Increasing Digits, 739, 84, 496, 1673 Find the Most Competitive Subsequence.
     */

    public static void main(String[] args) {
        String[] n = {"1432219", "10200", "10", "9", "112", "1234567890", "12345", "100", "10001", "5337", "0", "1111"};
        int[] k = {3, 1, 2, 1, 1, 9, 2, 1, 4, 2, 0, 2};
        String[] e = {"1219", "200", "0", "0", "11", "0", "123", "0", "0", "33", "0", "11"};
        for (int i = 0; i < n.length; i++) {
            ck("repeatedRemoval", e[i], repeatedRemoval(n[i], k[i]));
            ck("monotonicStack", e[i], monotonicStack(n[i], k[i]));
            ck("arrayStack", e[i], arrayStack(n[i], k[i]));
        }
        System.out.println("LC 402: all approaches passed");
    }

    private static void ck(String nm, String e, String g) { if (!e.equals(g)) throw new AssertionError(nm + " expected " + e + " got " + g); }
}
