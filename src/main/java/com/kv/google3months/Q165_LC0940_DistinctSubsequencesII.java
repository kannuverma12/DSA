package com.kv.google3months;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q165 | LeetCode 940 - Distinct Subsequences II   [Hard]
 * Topics: String, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 940 - Distinct Subsequences II)
 *   https://leetcode.com/problems/distinct-subsequences-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s, return the number of distinct non-empty subsequences of s. Since the answer may be very large,
 *   return it modulo 10^9 + 7.
 *
 *   A subsequence of a string is a new string that is formed from the original string by deleting some (can be none) of
 *   the characters without disturbing the relative positions of the remaining characters. (i.e., "ace" is a subsequence of
 *   "abcde" while "aec" is not.
 *
 *   Example 1:
 *
 *   Input: s = "abc"
 *   Output: 7
 *   Explanation: The 7 distinct subsequences are "a", "b", "c", "ab", "ac", "bc", and "abc".
 *
 *   Example 2:
 *
 *   Input: s = "aba"
 *   Output: 6
 *   Explanation: The 6 distinct subsequences are "a", "b", "ab", "aa", "ba", and "aba".
 *
 *   Example 3:
 *
 *   Input: s = "aaa"
 *   Output: 3
 *   Explanation: The 3 distinct subsequences are "a", "aa" and "aaa".
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 2000
 *   - s consists of lowercase English letters.
 *
 * PROBLEM
 *   Count the DISTINCT NON-EMPTY subsequences of s (as strings), modulo 10^9 + 7.
 *   "abc" -> 7 (a, b, c, ab, ac, bc, abc)      "aba" -> 6      "aaa" -> 3 (a, aa, aaa)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- count by LAST CHARACTER (or "double, minus the duplicates")
 *   Appending a character c to EVERY distinct subsequence seen so far (and also starting a new one with just c)
 *   creates the new subsequences ENDING in c. But every distinct subsequence that already ended in c is
 *   regenerated - so the new total of "ends with c" REPLACES the old one:
 *        endsWith[c] = (sum of all endsWith[*]) + 1          (the +1 is the single-character string "c")
 *        answer = sum of endsWith[*]
 *   Equivalent DP on prefixes:  dp[i] = 2 * dp[i-1] - dp[last(s[i]) - 1]   (dp[0] = 1 counts the empty string),
 *   where last(c) is the previous index of the same character - subtract the double-counted subsequences.
 *
 * STEP 2: EDGE CASES
 *   - one character -> 1 ; all identical -> n ; all distinct -> 2^n - 1
 *   - the subtraction can go negative modulo 10^9+7 -> add MOD before taking %
 *   - the empty subsequence is NOT counted in the answer (subtract 1 in the prefix formulation)
 *   - lowercase letters only: endsWith[26]
 */
public class Q165_LC0940_DistinctSubsequencesII {

    private static final long MOD = 1_000_000_007L;

    // APPROACH 1: Brute force - generate every subsequence into a HashSet of strings.
    // Time O(2^n * n)   Space O(2^n * n)   (n <= 20)
    static int bruteForce(String s) {
        Set<String> set = new HashSet<>();
        int n = s.length();
        for (int mask = 1; mask < (1 << n); mask++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i));
            set.add(sb.toString());
        }
        return set.size();
    }

    // APPROACH 2 (OPTIMAL, intuitive): endsWith[26] counters.
    // Time O(26 n) -> O(n) with a running total   Space O(26)
    static int endsWithCounters(String s) {
        long[] ends = new long[26];
        for (char ch : s.toCharArray()) {
            long total = 0;
            for (long x : ends) total += x;
            ends[ch - 'a'] = (total + 1) % MOD;                         // all old subsequences + ch, plus "ch" itself
        }
        long ans = 0;
        for (long x : ends) ans += x;
        return (int) (ans % MOD);
    }

    // APPROACH 3 (OPTIMAL, O(1) per character): dp[i] = 2 * dp[i-1] - dp[last - 1], tracked with a running total.
    // Time O(n)   Space O(n)
    static int doublingMinusDuplicates(String s) {
        int n = s.length();
        long[] dp = new long[n + 1];                                    // dp[i] = distinct subsequences of s[0..i) INCLUDING the empty one
        dp[0] = 1;
        int[] last = new int[26];
        Arrays.fill(last, -1);
        for (int i = 1; i <= n; i++) {
            int c = s.charAt(i - 1) - 'a';
            dp[i] = 2 * dp[i - 1] % MOD;
            if (last[c] != -1) dp[i] = (dp[i] - dp[last[c]] + MOD) % MOD;      // dp index of the prefix before the previous occurrence
            last[c] = i - 1;
        }
        return (int) ((dp[n] - 1 + MOD) % MOD);                          // remove the empty subsequence
    }

    /*
     * TIPS & TRICKS
     *  - "Count DISTINCT subsequences" => doubling (each char: take or skip) minus the subsequences already counted
     *    when the same character appeared before.
     *  - Track by LAST CHARACTER: the new endsWith[c] is the total + 1 and REPLACES the old value (the old ones are a
     *    subset of the new ones).
     *  - Add MOD before % after a subtraction.
     *  - Related: Q083 115 Distinct Subsequences (match a target), 1987 Number of Unique Good Subsequences, 2262
     *    Total Appeal of a String, 1143 LCS (Q114), 392, 727.
     */

    public static void main(String[] args) {
        String[] in = {"abc", "aba", "aaa", "a", "abab", "leetcode", "zz", "abcabc"};
        int[] e = {7, 6, 3, 1, 11, 0, 2, 0};
        e[5] = bruteForce("leetcode");
        e[7] = bruteForce("abcabc");
        for (int i = 0; i < in.length; i++) {
            ck("bruteForce", e[i], bruteForce(in[i]));
            ck("endsWithCounters", e[i], endsWithCounters(in[i]));
            ck("doublingMinusDuplicates", e[i], doublingMinusDuplicates(in[i]));
        }
        Random rnd = new Random(17);
        for (int it = 0; it < 500; it++) {
            StringBuilder sb = new StringBuilder();
            for (int k = rnd.nextInt(13); k >= 0; k--) sb.append((char) ('a' + rnd.nextInt(4)));
            int b = bruteForce(sb.toString());
            ck("random counters", b, endsWithCounters(sb.toString()));
            ck("random doubling", b, doublingMinusDuplicates(sb.toString()));
        }
        StringBuilder big = new StringBuilder();                          // large input: only the DP approaches are feasible
        for (int i = 0; i < 2000; i++) big.append((char) ('a' + rnd.nextInt(26)));
        ck("big", endsWithCounters(big.toString()), doublingMinusDuplicates(big.toString()));
        System.out.println("LC 940: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
