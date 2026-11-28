package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Core 9 of 9

import java.util.Random;

/**
 * =====================================================================================
 * Q247 | LeetCode 76 - Minimum Window Substring   [Hard]
 * Topics: Hash Table, String, Sliding Window
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 76 - Minimum Window Substring)
 *   https://leetcode.com/problems/minimum-window-substring/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given two strings s and t of lengths m and n respectively, return the minimum window substring of s such that every
 *   character in t (including duplicates) is included in the window. If there is no such substring, return the empty
 *   string "".
 *
 *   The testcases will be generated such that the answer is unique.
 *
 *   Example 1:
 *
 *   Input: s = "ADOBECODEBANC", t = "ABC"
 *   Output: "BANC"
 *   Explanation: The minimum window substring "BANC" includes 'A', 'B', and 'C' from string t.
 *
 *   Example 2:
 *
 *   Input: s = "a", t = "a"
 *   Output: "a"
 *   Explanation: The entire string s is the minimum window.
 *
 *   Example 3:
 *
 *   Input: s = "a", t = "aa"
 *   Output: ""
 *   Explanation: Both 'a's from t must be included in the window.
 *   Since the largest window of s only has one 'a', return empty string.
 *
 *   Constraints:
 *
 *   - m == s.length
 *   - n == t.length
 *   - 1 <= m, n <= 10^5
 *   - s and t consist of uppercase and lowercase English letters.
 *
 *   Follow up: Could you find an algorithm that runs in O(m + n) time?
 *
 * PROBLEM
 *   Return the SHORTEST substring of s that contains EVERY character of t (with multiplicity); "" if none exists.
 *   s="ADOBECODEBANC", t="ABC" -> "BANC"      s="a", t="a" -> "a"      s="a", t="aa" -> ""
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the "shortest valid window" template (contrast: Q001/Q025 are LONGEST windows)
 *   Two pointers + a count of how many requirements are satisfied:
 *       need[c]   = how many copies of c the window must contain
 *       missing   = number of characters of t NOT yet covered (decrement only when need[c] > 0)
 *   EXPAND right: add s[right]; if it was still needed, `missing--`.
 *   While the window is VALID (missing == 0): record it if shorter, then SHRINK from the left (remove s[left]; if that makes the
 *   character needed again, `missing++`). Each character enters and leaves once: O(|s| + |t|).
 *
 * STEP 2: EDGE CASES
 *   - |t| > |s| -> "" ; t has repeated characters (counts matter: "aa" needs two a's)
 *   - the whole string is the answer ; the answer is a single character ; no valid window
 *   - uppercase AND lowercase letters (use a 128/256 array)
 *   - compare the minimum LENGTH with a sentinel (MAX) and return substring(start, start + len)
 */
public class C09_LC0076_MinimumWindowSubstring {

    // APPROACH 1: Brute force - check every substring against the required counts.
    // Time O(n^2 * 128)   Space O(128)
    static String bruteForce(String s, String t) {
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        int bestLen = Integer.MAX_VALUE, bestStart = 0;
        for (int i = 0; i < s.length(); i++) {
            int[] have = new int[128];
            for (int j = i; j < s.length(); j++) {
                have[s.charAt(j)]++;
                if (covers(have, need) && j - i + 1 < bestLen) { bestLen = j - i + 1; bestStart = i; }
            }
        }
        return bestLen == Integer.MAX_VALUE ? "" : s.substring(bestStart, bestStart + bestLen);
    }

    private static boolean covers(int[] have, int[] need) {
        for (int c = 0; c < 128; c++) if (have[c] < need[c]) return false;
        return true;
    }

    // APPROACH 2 (OPTIMAL): Sliding window with a `missing` counter.
    // Time O(|s| + |t|)   Space O(128)
    static String slidingWindow(String s, String t) {
        if (t.length() > s.length()) return "";
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        int missing = t.length(), left = 0, bestLen = Integer.MAX_VALUE, bestStart = 0;
        for (int right = 0; right < s.length(); right++) {
            if (need[s.charAt(right)]-- > 0) missing--;                       // this character was still needed
            while (missing == 0) {                                             // valid window: shrink as much as possible
                if (right - left + 1 < bestLen) { bestLen = right - left + 1; bestStart = left; }
                if (++need[s.charAt(left)] > 0) missing++;                     // dropping it makes a requirement unmet again
                left++;
            }
        }
        return bestLen == Integer.MAX_VALUE ? "" : s.substring(bestStart, bestStart + bestLen);
    }

    // APPROACH 3: Filtered-window optimisation - slide only over the positions of characters that appear in t
    // (useful when t is tiny and s is huge).
    // Time O(|s| + |t|)   Space O(|s|)
    static String filteredWindow(String s, String t) {
        if (t.length() > s.length()) return "";
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        int[] idx = new int[s.length()];
        int m = 0;
        for (int i = 0; i < s.length(); i++) if (need[s.charAt(i)] > 0) idx[m++] = i;       // only relevant positions
        int missing = t.length(), left = 0, bestLen = Integer.MAX_VALUE, bestStart = 0;
        for (int right = 0; right < m; right++) {
            if (need[s.charAt(idx[right])]-- > 0) missing--;
            while (missing == 0) {
                int len = idx[right] - idx[left] + 1;
                if (len < bestLen) { bestLen = len; bestStart = idx[left]; }
                if (++need[s.charAt(idx[left])] > 0) missing++;
                left++;
            }
        }
        return bestLen == Integer.MAX_VALUE ? "" : s.substring(bestStart, bestStart + bestLen);
    }

    /*
     * TIPS & TRICKS
     *  - SHORTEST window template: expand until valid, then `while (valid) { record; shrink; }` - record INSIDE the loop.
     *    LONGEST window template: expand, `while (invalid) shrink`, record after.
     *  - Replace "compare two 128-arrays every step" by a `missing` counter that changes only when a NEEDED character enters/leaves.
     *    The need[] array doubles as the window count: it goes NEGATIVE for surplus characters.
     *  - Related: Q225 438, Q001 3, Q176 209, Q247 here, 567 Permutation in String, 30 (Q110), 727, 1004, 1234.
     */

    public static void main(String[] args) {
        String[][] t = {{"ADOBECODEBANC", "ABC"}, {"a", "a"}, {"a", "aa"}, {"ab", "b"}, {"abc", "cba"}, {"aaflslflsldkalskaaa", "aaa"}, {"bbaa", "aba"}, {"cabwefgewcwaefgcf", "cae"}};
        String[] e = {"BANC", "a", "", "b", "abc", "aaa", "baa", "cwae"};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i][0], t[i][1]));
            ck("slidingWindow", e[i], slidingWindow(t[i][0], t[i][1]));
            ck("filteredWindow", e[i], filteredWindow(t[i][0], t[i][1]));
        }
        Random rnd = new Random(14);
        for (int it = 0; it < 3000; it++) {
            StringBuilder s = new StringBuilder(), tt = new StringBuilder();
            for (int i = rnd.nextInt(20); i > 0; i--) s.append((char) ('a' + rnd.nextInt(4)));
            for (int i = 1 + rnd.nextInt(4); i > 0; i--) tt.append((char) ('a' + rnd.nextInt(4)));
            String b = bruteForce(s.toString(), tt.toString());
            if (b.length() != slidingWindow(s.toString(), tt.toString()).length()) throw new AssertionError("random sliding " + s + " / " + tt);
            if (b.length() != filteredWindow(s.toString(), tt.toString()).length()) throw new AssertionError("random filtered " + s + " / " + tt);
        }
        System.out.println("LC 76: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected \"" + e + "\" got \"" + g + "\""); }
}
