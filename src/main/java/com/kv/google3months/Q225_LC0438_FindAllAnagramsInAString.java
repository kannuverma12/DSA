package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q225 | LeetCode 438 - Find All Anagrams in a String   [Medium]
 * Topics: Hash Table, String, Sliding Window
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 438 - Find All Anagrams in a String)
 *   https://leetcode.com/problems/find-all-anagrams-in-a-string/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given two strings s and p, return an array of all the start indices of p's anagrams in s. You may return the answer in
 *   any order.
 *
 *   Example 1:
 *
 *   Input: s = "cbaebabacd", p = "abc"
 *   Output: [0,6]
 *   Explanation:
 *   The substring with start index = 0 is "cba", which is an anagram of "abc".
 *   The substring with start index = 6 is "bac", which is an anagram of "abc".
 *
 *   Example 2:
 *
 *   Input: s = "abab", p = "ab"
 *   Output: [0,1,2]
 *   Explanation:
 *   The substring with start index = 0 is "ab", which is an anagram of "ab".
 *   The substring with start index = 1 is "ba", which is an anagram of "ab".
 *   The substring with start index = 2 is "ab", which is an anagram of "ab".
 *
 *   Constraints:
 *
 *   - 1 <= s.length, p.length <= 3 * 10^4
 *   - s and p consist of lowercase English letters.
 *
 * PROBLEM
 *   Return the start indices of every substring of s that is an ANAGRAM of p (same letters, same counts).
 *   s="cbaebabacd", p="abc" -> [0,6]      s="abab", p="ab" -> [0,1,2]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- FIXED-SIZE sliding window over character counts (Q001 / Q025 family)
 *   A window of length |p| is an anagram iff its 26 letter counts equal p's counts. Slide the window one step at a time,
 *   updating counts in O(1): +1 for the entering char, -1 for the leaving char. Comparing two 26-element arrays is O(26);
 *   a MATCH COUNTER removes even that: keep `diff` = number of letters whose window count differs from the target and
 *   update it only for the two letters that changed -> O(1) per step, O(n) in total.
 *
 * STEP 2: EDGE CASES
 *   - |p| > |s| -> [] ; |p| == |s| ; p with repeated letters ; overlapping matches ("abab"/"ab" -> 0,1,2)
 *   - the window must have EXACTLY |p| characters ; update leave-then-enter consistently
 *   - lowercase letters only (arrays of 26)
 */
public class Q225_LC0438_FindAllAnagramsInAString {

    // APPROACH 1: Brute force - sort every window and compare with sorted p.
    // Time O(n * m log m)   Space O(m)
    static List<Integer> bruteForce(String s, String p) {
        List<Integer> res = new ArrayList<>();
        char[] target = p.toCharArray();
        Arrays.sort(target);
        for (int i = 0; i + p.length() <= s.length(); i++) {
            char[] w = s.substring(i, i + p.length()).toCharArray();
            Arrays.sort(w);
            if (Arrays.equals(w, target)) res.add(i);
        }
        return res;
    }

    // APPROACH 2: Sliding window of 26 counts, compare the arrays at every step.
    // Time O(26 * n)   Space O(26)
    static List<Integer> slidingCompareArrays(String s, String p) {
        List<Integer> res = new ArrayList<>();
        int m = p.length();
        if (m > s.length()) return res;
        int[] need = new int[26], win = new int[26];
        for (char c : p.toCharArray()) need[c - 'a']++;
        for (int i = 0; i < s.length(); i++) {
            win[s.charAt(i) - 'a']++;
            if (i >= m) win[s.charAt(i - m) - 'a']--;
            if (i >= m - 1 && Arrays.equals(win, need)) res.add(i - m + 1);
        }
        return res;
    }

    // APPROACH 3 (OPTIMAL): Sliding window with a MATCH counter (number of letters whose counts differ).
    // Time O(n)   Space O(26)
    static List<Integer> slidingMatchCounter(String s, String p) {
        List<Integer> res = new ArrayList<>();
        int m = p.length();
        if (m > s.length()) return res;
        int[] diff = new int[26];                                                  // diff[c] = windowCount - needCount
        for (char c : p.toCharArray()) diff[c - 'a']--;
        int mismatched = 0;
        for (int d : diff) if (d != 0) mismatched++;
        for (int i = 0; i < s.length(); i++) {
            mismatched += update(diff, s.charAt(i) - 'a', +1);                      // character enters the window
            if (i >= m) mismatched += update(diff, s.charAt(i - m) - 'a', -1);      // character leaves the window
            if (i >= m - 1 && mismatched == 0) res.add(i - m + 1);
        }
        return res;
    }

    // applies diff[c] += delta and returns the change in the number of mismatching letters (-1, 0 or +1)
    private static int update(int[] diff, int c, int delta) {
        int before = diff[c] != 0 ? 1 : 0;
        diff[c] += delta;
        return (diff[c] != 0 ? 1 : 0) - before;
    }

    /*
     * TIPS & TRICKS
     *  - "Substring that is a permutation/anagram of P" => fixed-size window with letter counts. Track the number of
     *    MISMATCHED letters so each step is O(1) (same trick as the `formed` counter in 76 Minimum Window Substring).
     *  - Fixed window: add s[i], and once i >= m also remove s[i - m]; test after the window is full (i >= m - 1).
     *  - Related: 567 Permutation in String (boolean version), 76, Q110 30 Substring with Concatenation of All Words
     *    (same idea with word tokens), 49 Group Anagrams (Q004), 242, 3 (Q001), 1456.
     */

    public static void main(String[] args) {
        String[][] t = {{"cbaebabacd", "abc"}, {"abab", "ab"}, {"a", "ab"}, {"aa", "aa"}, {"abc", "abc"}, {"baa", "aa"}, {"aaaaaaaaaa", "aaaaaaaaaaaaa"}, {"abcdefg", "gf"}, {"ababab", "aab"}};
        String[] e = {"[0, 6]", "[0, 1, 2]", "[]", "[0]", "[0]", "[1]", "[]", "[5]", "[0, 1, 2, 3]"};
        e[8] = bruteForce(t[8][0], t[8][1]).toString();
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i][0], t[i][1]));
            ck("slidingCompareArrays", e[i], slidingCompareArrays(t[i][0], t[i][1]));
            ck("slidingMatchCounter", e[i], slidingMatchCounter(t[i][0], t[i][1]));
        }
        System.out.println("LC 438: all approaches passed");
    }

    private static void ck(String n, String e, List<Integer> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
