package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 1 of 12

import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 28 - Find the Index of the First Occurrence in a String   [Easy]
 * Topics: Two Pointers, String, String Matching
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/)
 *   Given strings haystack and needle, return the index of the first occurrence of needle in
 *   haystack, or -1 if needle is not part of haystack.
 *     "sadbutsad", "sad" -> 0        "leetcode", "leeto" -> -1
 *   Constraints: 1 <= lengths <= 10^4, lowercase letters.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- STRING MATCHING; the reason to learn KMP
 *   Brute force tries every start: O(n * m). KMP never moves backwards in the haystack:
 *   when a mismatch happens after matching k characters, it already knows the longest prefix of
 *   the needle that is also a suffix of what matched (the "prefix function" pi), and resumes there.
 *     pi[i] = length of the longest proper prefix of needle[0..i] that is also its suffix.
 *     "ababc" -> pi = [0,0,1,2,0]
 *
 * EDGE CASES
 *   - needle longer than haystack -> -1
 *   - overlapping candidates: "aaab" in "aaaaab" (brute force re-checks; KMP doesn't)
 *
 * TIPS
 *   - In interviews, brute force or indexOf is usually accepted for this problem; KMP is the
 *     follow-up. The same pi array solves LC 459 (repeated substring) and LC 214 (shortest palindrome).
 *   - Rabin-Karp (rolling hash) is the other O(n + m) option - see LC 1044 in your list.
 */
public class S01_LC0028_FindTheIndexOfTheFirstOccurrenceInAString {

    /** Approach 1 - try every start. Time O(n * m), Space O(1). */
    static int bruteForce(String h, String nd) {
        for (int i = 0; i + nd.length() <= h.length(); i++) {
            int j = 0;
            while (j < nd.length() && h.charAt(i + j) == nd.charAt(j)) j++;
            if (j == nd.length()) return i;
        }
        return -1;
    }

    /** Approach 2 - KMP (optimal). Time O(n + m), Space O(m). */
    static int kmp(String h, String nd) {
        int m = nd.length();
        int[] pi = new int[m];
        for (int i = 1, k = 0; i < m; i++) {
            while (k > 0 && nd.charAt(i) != nd.charAt(k)) k = pi[k - 1];
            if (nd.charAt(i) == nd.charAt(k)) k++;
            pi[i] = k;
        }
        for (int i = 0, k = 0; i < h.length(); i++) {
            while (k > 0 && h.charAt(i) != nd.charAt(k)) k = pi[k - 1];
            if (h.charAt(i) == nd.charAt(k)) k++;
            if (k == m) return i - m + 1;
        }
        return -1;
    }

    public static void main(String[] args) {
        check("sadbutsad", "sad", 0);
        check("leetcode", "leeto", -1);
        check("aaaaab", "aaab", 2);
        check("a", "aa", -1);
        Random rnd = new Random(13);
        for (int t = 0; t < 5000; t++) {
            String h = rand(rnd, 1 + rnd.nextInt(15)), nd = rand(rnd, 1 + rnd.nextInt(4));
            check(h, nd, h.indexOf(nd));
        }
        System.out.println("LC 28: all approaches passed");
    }

    static String rand(Random rnd, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append((char) ('a' + rnd.nextInt(2)));
        return sb.toString();
    }

    private static void check(String h, String nd, int exp) {
        if (bruteForce(h, nd) != exp || kmp(h, nd) != exp) throw new AssertionError(h + " / " + nd);
    }
}
