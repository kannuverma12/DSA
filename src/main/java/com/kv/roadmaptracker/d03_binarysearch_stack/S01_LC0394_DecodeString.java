package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Stretch 1 of 3

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q129 | LeetCode 394 - Decode String   [Medium]
 * Topics: String, Stack, Recursion
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 394 - Decode String)
 *   https://leetcode.com/problems/decode-string/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an encoded string, return its decoded string.
 *
 *   The encoding rule is: k[encoded_string], where the encoded_string inside the square brackets is being repeated exactly
 *   k times. Note that k is guaranteed to be a positive integer.
 *
 *   You may assume that the input string is always valid; there are no extra white spaces, square brackets are well-
 *   formed, etc. Furthermore, you may assume that the original data does not contain any digits and that digits are only
 *   for those repeat numbers, k. For example, there will not be input like 3a or 2[4].
 *
 *   The test cases are generated so that the length of the output will never exceed 10^5.
 *
 *   Example 1:
 *
 *   Input: s = "3[a]2[bc]"
 *   Output: "aaabcbc"
 *
 *   Example 2:
 *
 *   Input: s = "3[a2[c]]"
 *   Output: "accaccacc"
 *
 *   Example 3:
 *
 *   Input: s = "2[abc]3[cd]ef"
 *   Output: "abcabccdcdcdef"
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 30
 *   - s consists of lowercase English letters, digits, and square brackets '[]'.
 *   - s is guaranteed to be a valid input.
 *   - All the integers in s are in the range [1, 300].
 *
 * PROBLEM
 *   Encoding rule: k[encoded] means `encoded` repeated k times (k >= 1, nesting allowed). Decode the string.
 *   "3[a]2[bc]" -> "aaabcbc"      "3[a2[c]]" -> "accaccacc"      "2[abc]3[cd]ef" -> "abcabccdcdcdef"
 *
 * STEP 1: RECOGNISE THE PATTERN  -- nested structure => STACK or RECURSION
 *   Whenever you see '[' you must remember (the text built so far, the repeat count) and start a fresh buffer;
 *   at ']' pop that context and append `buffer * k` to the previous text. Recursion expresses the same idea:
 *   decode(i) returns the decoded text up to the matching ']' and the index where it stopped.
 *
 * STEP 2: EDGE CASES
 *   - multi-digit counts ("10[a]", "100[leetcode]") - accumulate digits: k = k * 10 + d
 *   - text before, between and after the brackets ("abc3[cd]xyz")
 *   - nested brackets of depth > 2 ; empty input ; a count of 1
 *   - the output can be huge (guaranteed to fit) - use StringBuilder, avoid repeated String concatenation
 */
public class S01_LC0394_DecodeString {

    // APPROACH 1 (OPTIMAL, canonical): Two stacks - counts and partial strings.
    // Time O(output length)   Space O(depth + output)
    static String twoStacks(String s) {
        Deque<Integer> counts = new ArrayDeque<>();
        Deque<StringBuilder> prefixes = new ArrayDeque<>();
        StringBuilder cur = new StringBuilder();
        int k = 0;
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) k = k * 10 + (c - '0');
            else if (c == '[') { counts.push(k); prefixes.push(cur); cur = new StringBuilder(); k = 0; }
            else if (c == ']') {
                StringBuilder outer = prefixes.pop();
                int times = counts.pop();
                for (int i = 0; i < times; i++) outer.append(cur);
                cur = outer;
            } else cur.append(c);
        }
        return cur.toString();
    }

    // APPROACH 2: Recursion with a shared index.
    // Time O(output length)   Space O(depth + output)
    static String recursive(String s) { return decode(s, new int[] {0}); }

    private static String decode(String s, int[] pos) {
        StringBuilder sb = new StringBuilder();
        int k = 0;
        while (pos[0] < s.length()) {
            char c = s.charAt(pos[0]++);
            if (Character.isDigit(c)) k = k * 10 + (c - '0');
            else if (c == '[') {
                String inner = decode(s, pos);
                for (int i = 0; i < k; i++) sb.append(inner);
                k = 0;
            } else if (c == ']') return sb.toString();
            else sb.append(c);
        }
        return sb.toString();
    }

    // APPROACH 3: Single stack of characters - on ']' pop the inner text, then the count, push the repeated text.
    // (Mirrors the "stack of chars" explanations; clearer but O(n * depth) for deep nesting.)
    // Time O(output length * depth)   Space O(output)
    static String charStack(String s) {
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c != ']') { st.push(c); continue; }
            StringBuilder inner = new StringBuilder();
            while (st.peek() != '[') inner.insert(0, st.pop());
            st.pop();                                                  // discard '['
            StringBuilder num = new StringBuilder();
            while (!st.isEmpty() && Character.isDigit(st.peek())) num.insert(0, st.pop());
            int times = Integer.parseInt(num.toString());
            StringBuilder rep = new StringBuilder();
            for (int i = 0; i < times; i++) rep.append(inner);
            for (char ch : rep.toString().toCharArray()) st.push(ch);
        }
        StringBuilder res = new StringBuilder();
        while (!st.isEmpty()) res.insert(0, st.pop());
        return res.toString();
    }

    /*
     * TIPS & TRICKS
     *  - '[' => save context (count + text so far) and open a fresh buffer; ']' => repeat the buffer and glue it
     *    to the saved text. The two-stack version is the cleanest.
     *  - Parse numbers digit by digit: k = k * 10 + digit (and reset k after use).
     *  - Same nested-structure pattern: 224/772 calculators, 726 Number of Atoms, 856 Score of Parentheses,
     *    1190 Reverse Substrings Between Parentheses, 636 Exclusive Time of Functions, 71 Simplify Path.
     */

    public static void main(String[] args) {
        String[] in = {"3[a]2[bc]", "3[a2[c]]", "2[abc]3[cd]ef", "abc3[cd]xyz", "10[a]", "", "abc", "2[2[2[a]]]", "1[x]", "3[z]2[2[y]pq4[2[jk]e1[f]]]ef", "100[leetcode]"};
        String[] e = {"aaabcbc", "accaccacc", "abcabccdcdcdef", "abccdcdcdxyz", "aaaaaaaaaa", "", "abc", "aaaaaaaa", "x",
            "zzzyypqjkjkefjkjkefjkjkefjkjkefyypqjkjkefjkjkefjkjkefjkjkefef", repeat("leetcode", 100)};
        for (int i = 0; i < in.length; i++) {
            ck("twoStacks", in[i], e[i], twoStacks(in[i]));
            ck("recursive", in[i], e[i], recursive(in[i]));
            ck("charStack", in[i], e[i], charStack(in[i]));
        }
        System.out.println("LC 394: all approaches passed");
    }

    private static String repeat(String s, int n) { StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) sb.append(s); return sb.toString(); }

    private static void ck(String n, String in, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + "(\"" + in + "\") expected \"" + e + "\" got \"" + g + "\""); }
}
