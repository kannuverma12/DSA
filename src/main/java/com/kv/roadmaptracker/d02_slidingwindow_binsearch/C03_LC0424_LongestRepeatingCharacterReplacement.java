package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Core 3 of 9

/**
 * =====================================================================================
 * Q025 | LeetCode 424 - Longest Repeating Character Replacement   [Medium]
 * Topics: Hash Table, String, Sliding Window
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 424 - Longest Repeating Character Replacement)
 *   https://leetcode.com/problems/longest-repeating-character-replacement/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a string s and an integer k. You can choose any character of the string and change it to any other
 *   uppercase English character. You can perform this operation at most k times.
 *
 *   Return the length of the longest substring containing the same letter you can get after performing the above
 *   operations.
 *
 *   Example 1:
 *
 *   Input: s = "ABAB", k = 2
 *   Output: 4
 *   Explanation: Replace the two 'A's with two 'B's or vice versa.
 *
 *   Example 2:
 *
 *   Input: s = "AABABBA", k = 1
 *   Output: 4
 *   Explanation: Replace the one 'A' in the middle with 'B' and form "AABBBBA".
 *   The substring "BBBB" has the longest repeating letters, which is 4.
 *   There may exists other ways to achieve this answer too.
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 10^5
 *   - s consists of only uppercase English letters.
 *   - 0 <= k <= s.length
 *
 * PROBLEM
 *   s of uppercase letters, integer k. You may replace at most k characters (any letter).
 *   Return the length of the longest substring of ONE repeated letter after replacements.
 *   "AABABBA", k=1 -> 4      "ABAB", k=2 -> 4
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Window is VALID iff  (window length - count of the most frequent letter) <= k
 *   (everything not the majority letter must be replaced). "Longest valid window" => SLIDING WINDOW.
 *   Maintain counts[26]; track maxFreq in the window.
 *   THE NON-OBVIOUS TRICK: maxFreq never needs to DECREASE. A window only matters if it beats the
 *   best length so far, which requires a larger maxFreq - so a stale (too high) maxFreq can
 *   never produce a wrong bigger answer. The window therefore only SLIDES (never shrinks).
 *
 * STEP 2: EDGE CASES
 *   - k = 0 -> longest run of equal letters ; k >= n -> n
 *   - single char ; all same ; all different
 *   - recompute maxFreq correctly in the safe version (scan 26 letters) vs. lazy version
 */
public class C03_LC0424_LongestRepeatingCharacterReplacement {

    // APPROACH 1: Brute force - for every substring compute its max frequency.
    // Time O(n^2 * 26) with incremental counts   Space O(26)
    static int bruteForce(String s, int k) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            int[] cnt = new int[26];
            int maxF = 0;
            for (int j = i; j < s.length(); j++) {
                maxF = Math.max(maxF, ++cnt[s.charAt(j) - 'A']);
                if (j - i + 1 - maxF <= k) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // APPROACH 2: Standard sliding window, recompute max frequency by scanning 26 counters.
    // Time O(26 * n)   Space O(26)
    static int slidingWindowSafe(String s, int k) {
        int[] cnt = new int[26];
        int left = 0, best = 0;
        for (int right = 0; right < s.length(); right++) {
            cnt[s.charAt(right) - 'A']++;
            while (right - left + 1 - maxCount(cnt) > k) cnt[s.charAt(left++) - 'A']--;
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    private static int maxCount(int[] c) { 
        int m = 0; 
        for (int x : c) 
            m = Math.max(m, x); 
        return m; 
    }

    // APPROACH 3 (OPTIMAL): Non-shrinking window with a monotone maxFreq.
    // `if` instead of `while`: the window slides by at most one per step, never contracts.
    // Time O(n)   Space O(26)
    static int slidingWindowOptimal(String s, int k) {
        int[] cnt = new int[26];
        int left = 0, maxF = 0;
        for (int right = 0; right < s.length(); right++) {
            maxF = Math.max(maxF, ++cnt[s.charAt(right) - 'A']);
            if (right - left + 1 - maxF > k) cnt[s.charAt(left++) - 'A']--;   // slide, not shrink
        }
        return s.length() - left;      // final window length == best length

        /*
        int[] cnt = new int[26];
        int left = 0, maxF = 0;
        for (int right = 0; right < s.length(); right++) {
            int idx = s.charAt(right) - 'A';    // 'A' -> 0, 'B' -> 1, ... 'Z' -> 25
            cnt[idx]++;
            maxF = Math.max(maxF, cnt[idx]);
            if (right - left + 1 - maxF > k) {   // slide, not shrink
                int outIdx = s.charAt(left) - 'A';
                cnt[outIdx]--;
                left++;
            }
        }
        return s.length() - left;  
         */
    }

    // APPROACH 4: Per-letter window - for each letter, longest window where the count of OTHER
    // letters <= k. Simple to reason about. Time O(26 * n)   Space O(1)
    static int perLetter(String s, int k) {
        int best = 0;
        for (char c = 'A'; c <= 'Z'; c++) {
            int left = 0, other = 0;
            for (int right = 0; right < s.length(); right++) {
                if (s.charAt(right) != c) other++;
                while (other > k) if (s.charAt(left++) != c) other--;
                best = Math.max(best, right - left + 1);
            }
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "At most k changes/replacements/flips to make a window uniform" => window valid iff
     *    len - maxFreq <= k. Same shape: 1004 Max Consecutive Ones III (flip zeros), 1493, 487.
     *  - Longest window => answer is the biggest window size ever seen, so the window never needs
     *    to shrink: use `if`, not `while` (a famous O(n) simplification).
     *  - Shortest-window problems (76, 209) are the opposite: shrink inside the loop.
     */

    public static void main(String[] args) {
        String[] s = {"ABAB", "AABABBA", "AAAA", "ABCDE", "A", "AABBBCCDD", "BAAAB", "ABBB"};
        int[] k = {2, 1, 2, 1, 0, 2, 2, 2};
        int[] e = {4, 4, 4, 2, 1, 5, 5, 4};
        for (int i = 0; i < s.length; i++) {
            ck("bruteForce", e[i], bruteForce(s[i], k[i]));
            ck("slidingSafe", e[i], slidingWindowSafe(s[i], k[i]));
            ck("slidingOptimal", e[i], slidingWindowOptimal(s[i], k[i]));
            ck("perLetter", e[i], perLetter(s[i], k[i]));
        }
        System.out.println("LC 424: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
