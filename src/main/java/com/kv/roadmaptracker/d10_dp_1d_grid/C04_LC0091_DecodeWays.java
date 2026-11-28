package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Core 4 of 9

import java.util.Arrays;

/**
 * =====================================================================================
 * Q135 | LeetCode 91 - Decode Ways   [Medium]
 * Topics: String, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 91 - Decode Ways)
 *   https://leetcode.com/problems/decode-ways/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You have intercepted a secret message encoded as a string of numbers. The message is decoded via the following
 *   mapping:
 *
 *   "1" -> 'A'
 *
 *   "2" -> 'B'
 *
 *   ...
 *
 *   "25" -> 'Y'
 *
 *   "26" -> 'Z'
 *
 *   However, while decoding the message, you realize that there are many different ways you can decode the message because
 *   some codes are contained in other codes ("2" and "5" vs "25").
 *
 *   For example, "11106" can be decoded into:
 *
 *   - "AAJF" with the grouping (1, 1, 10, 6)
 *   - "KJF" with the grouping (11, 10, 6)
 *   - The grouping (1, 11, 06) is invalid because "06" is not a valid code (only "6" is valid).
 *
 *   Note: there may be strings that are impossible to decode.
 *
 *   Given a string s containing only digits, return the number of ways to decode it. If the entire string cannot be
 *   decoded in any valid way, return 0.
 *
 *   The test cases are generated so that the answer fits in a 32-bit integer.
 *
 *   Example 1:
 *
 *   Input: s = "12"
 *
 *   Output: 2
 *
 *   Explanation:
 *
 *   "12" could be decoded as "AB" (1 2) or "L" (12).
 *
 *   Example 2:
 *
 *   Input: s = "226"
 *
 *   Output: 3
 *
 *   Explanation:
 *
 *   "226" could be decoded as "BZ" (2 26), "VF" (22 6), or "BBF" (2 2 6).
 *
 *   Example 3:
 *
 *   Input: s = "06"
 *
 *   Output: 0
 *
 *   Explanation:
 *
 *   "06" cannot be mapped to "F" because of the leading zero ("6" is different from "06"). In this case, the string is not
 *   a valid encoding, so return 0.
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 100
 *   - s contains only digits and may contain leading zero(s).
 *
 * PROBLEM
 *   Letters map to numbers: 'A' -> 1, ..., 'Z' -> 26. Given a digit string s, count the ways to decode it.
 *   "12" -> 2 (AB, L)      "226" -> 3 (BZ, VF, BBF)      "06" -> 0 (a leading zero cannot be decoded)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the "climbing stairs with validity checks" DP (Fibonacci-like)
 *   ways(i) = ways to decode s[i..]. At position i you may take:
 *       ONE digit  s[i]     if it is not '0'                -> ways(i + 1)
 *       TWO digits s[i..i+1] if the number is in [10, 26]   -> ways(i + 2)
 *   ways(n) = 1 (empty suffix). Only the last two values are needed => O(1) space.
 *
 * STEP 2: EDGE CASES  (38.9% acceptance - all about zeros)
 *   - '0' alone is invalid ("0", "30", "100") ; "10" and "20" are valid ONLY as two-digit codes
 *   - "27".."99" can only be read as single digits ; "01".."09" are invalid as two-digit codes
 *   - empty string -> 0 by the problem statement (non-empty guaranteed) ; single digit "0" -> 0
 *   - the answer fits in int (guaranteed), long is used here only as a safety net
 */
public class C04_LC0091_DecodeWays {

    // APPROACH 1: Plain recursion.
    // Time O(2^n)   Space O(n)
    static long recursion(String s) { return rec(s, 0); }

    private static long rec(String s, int i) {
        if (i == s.length()) return 1;
        if (s.charAt(i) == '0') return 0;
        long ways = rec(s, i + 1);
        if (i + 1 < s.length() && Integer.parseInt(s.substring(i, i + 2)) <= 26) ways += rec(s, i + 2);
        return ways;
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(n)   Space O(n)
    static long memo(String s) {
        long[] m = new long[s.length() + 1];
        Arrays.fill(m, -1);
        return top(s, 0, m);
    }

    private static long top(String s, int i, long[] m) {
        if (i == s.length()) return 1;
        if (s.charAt(i) == '0') return 0;
        if (m[i] != -1) return m[i];
        long ways = top(s, i + 1, m);
        if (i + 1 < s.length() && Integer.parseInt(s.substring(i, i + 2)) <= 26) ways += top(s, i + 2, m);
        return m[i] = ways;
    }

    // APPROACH 3: Bottom-up array, dp[i] = ways to decode the first i characters.
    // Time O(n)   Space O(n)
    static long dpArray(String s) {
        int n = s.length();
        long[] dp = new long[n + 1];
        dp[0] = 1;
        dp[1] = s.charAt(0) == '0' ? 0 : 1;
        for (int i = 2; i <= n; i++) {
            if (s.charAt(i - 1) != '0') dp[i] += dp[i - 1];                               // last digit alone
            int two = (s.charAt(i - 2) - '0') * 10 + (s.charAt(i - 1) - '0');
            if (two >= 10 && two <= 26) dp[i] += dp[i - 2];                               // last two digits together
        }
        return dp[n];
    }

    // APPROACH 4 (OPTIMAL): Two rolling variables.
    // Time O(n)   Space O(1)
    static long twoVariables(String s) {
        long prev2 = 1, prev1 = s.charAt(0) == '0' ? 0 : 1;                               // dp[0], dp[1]
        for (int i = 2; i <= s.length(); i++) {
            long cur = 0;
            if (s.charAt(i - 1) != '0') cur += prev1;
            int two = (s.charAt(i - 2) - '0') * 10 + (s.charAt(i - 1) - '0');
            if (two >= 10 && two <= 26) cur += prev2;
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    /*
     * TIPS & TRICKS
     *  - "Number of ways to split/decode a sequence with 1- or 2-step choices" => Fibonacci-style DP:
     *    dp[i] = (valid 1-step ? dp[i-1] : 0) + (valid 2-step ? dp[i-2] : 0).
     *  - Validity of a two-digit code is [10, 26]: this single test handles both "01"-style invalid prefixes
     *    and values over 26.
     *  - Write the zero cases explicitly BEFORE coding: "0" alone invalid; "10", "20" valid; "30" invalid.
     *  - Related: 639 Decode Ways II (with '*'), 70 Climbing Stairs, 62, 509, 198 House Robber, 1155, 139.
     */

    public static void main(String[] args) {
        String[] in = {"12", "226", "06", "0", "10", "2101", "11106", "27", "1", "100", "230", "2611055971756562", "111111111111111111111111111111111111111111111", "20", "301"};
        long[] e = {2, 3, 0, 0, 1, 1, 2, 1, 1, 0, 0, 4, 1836311903L, 1, 0};
        for (int i = 0; i < in.length; i++) {
            if (in[i].length() <= 30) ck("recursion", in[i], e[i], recursion(in[i]));
            ck("memo", in[i], e[i], memo(in[i]));
            ck("dpArray", in[i], e[i], dpArray(in[i]));
            ck("twoVariables", in[i], e[i], twoVariables(in[i]));
        }
        System.out.println("LC 91: all approaches passed");
    }

    private static void ck(String n, String in, long e, long g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
