package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Core 2 of 9

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * LeetCode 3 - Longest Substring Without Repeating Characters   [Medium]
 * Topics: Hash Table, String, Sliding Window
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3 - Longest Substring Without Repeating Characters)
 *   https://leetcode.com/problems/longest-substring-without-repeating-characters/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s, find the length of the longest substring without duplicate characters.
 *
 *   Example 1:
 *
 *   Input: s = "abcabcbb"
 *   Output: 3
 *   Explanation: The answer is "abc", with the length of 3. Note that "bca" and "cab" are also correct answers.
 *
 *   Example 2:
 *
 *   Input: s = "bbbbb"
 *   Output: 1
 *   Explanation: The answer is "b", with the length of 1.
 *
 *   Example 3:
 *
 *   Input: s = "pwwkew"
 *   Output: 3
 *   Explanation: The answer is "wke", with the length of 3.
 *   Notice that the answer must be a substring, "pwke" is a subsequence and not a substring.
 *
 *   Constraints:
 *
 *   - 0 <= s.length <= 10^5
 *   - s consists of English letters, digits, symbols and spaces.
 *
 * PROBLEM
 *   Given a string s, return the length of the longest substring that has no repeated characters.
 *   "abcabcbb" -> 3 ("abc")      "bbbbb" -> 1      "pwwkew" -> 3 ("wke")
 *   NOTE: substring = contiguous. "pwke" is a subsequence, NOT a substring.
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN
 * -------------------------------------------------------------------------------------
 *   Keywords: "longest/shortest SUBSTRING (or subarray)" + "a condition on the window"
 *   (no repeats). That is the SLIDING WINDOW signature.
 *
 *   Sliding-window recipe (memorise this, it solves ~20 problems in this list):
 *     1. Keep a window [left, right].
 *     2. EXPAND  right by one each step (add s[right] to window state).
 *     3. While the window is INVALID, SHRINK from left (remove s[left] from state).
 *     4. After the window is valid, record the answer (right-left+1).
 *
 * -------------------------------------------------------------------------------------
 * STEP 2: EDGE CASES
 * -------------------------------------------------------------------------------------
 *   - empty string -> 0
 *   - all same chars -> 1
 *   - all distinct -> n
 *   - non-letters / spaces / unicode (use a 256 or 128 array, or a map to be safe)
 *   - the repeated char is OUTSIDE the current window (must not move left backwards!)
 *     e.g. "abba": at the last 'a', its last index is 0 but left is already 2.
 *
 * -------------------------------------------------------------------------------------
 * SOLUTIONS  (brute force -> optimal)
 * -------------------------------------------------------------------------------------
 */
public class C02_LC0003_LongestSubstringWithoutRepeating {

    // ---------------------------------------------------------------------------------
    // APPROACH 1: Brute force - check every substring
    // ---------------------------------------------------------------------------------
    // Idea: for every (i, j) test whether s[i..j] has unique chars using a set.
    // Time : O(n^3)  -> O(n^2) pairs * O(n) uniqueness check
    // Space: O(min(n, alphabet))
    // Verdict: TLE for n = 5*10^4. Good only to establish correctness baseline.
    static int bruteForce(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            for (int j = i; j < s.length(); j++) {
                if (allUnique(s, i, j)) {
                    best = Math.max(best, j - i + 1);
                }
            }
        }
        return best;
    }

    private static boolean allUnique(String s, int from, int to) {
        Set<Character> seen = new HashSet<>();
        for (int k = from; k <= to; k++) {
            if (!seen.add(s.charAt(k))) return false;
        }
        return true;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 2: Better brute force - extend from each start, stop at first repeat
    // ---------------------------------------------------------------------------------
    // Observation: if s[i..j] has a duplicate, s[i..j+1] does too -> no need to continue.
    // Time : O(n^2)
    // Space: O(min(n, alphabet))
    static int bruteForceEarlyBreak(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            Set<Character> seen = new HashSet<>();
            for (int j = i; j < s.length(); j++) {
                if (!seen.add(s.charAt(j))) break;
                best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 3: Sliding window with a Set (shrink one char at a time)
    // ---------------------------------------------------------------------------------
    // Each char is added once and removed at most once -> 2n operations.
    // Time : O(n)   (amortised; the inner while never moves left past right)
    // Space: O(min(n, alphabet))
    static int slidingWindowSet(String s) {
        Set<Character> window = new HashSet<>();
        int left = 0, best = 0;
        for (int right = 0; right < s.length(); right++) {
            while (window.contains(s.charAt(right))) {   // window invalid -> shrink
                window.remove(s.charAt(left++));
            }
            window.add(s.charAt(right));
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 4 (OPTIMAL): Sliding window + "last seen index" -> JUMP left directly
    // ---------------------------------------------------------------------------------
    // Instead of removing chars one by one, remember the last index of each char.
    // If s[right] was seen at index k >= left, jump left to k + 1 in O(1).
    // Time : O(n)   single pass
    // Space: O(min(n, alphabet))
    // The Math.max(left, ...) is the "abba" trap: never move left backwards.
    static int slidingWindowJump(String s) {
        Map<Character, Integer> lastSeen = new HashMap<>();
        int left = 0, best = 0;
        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            if (lastSeen.containsKey(c)) {
                left = Math.max(left, lastSeen.get(c) + 1);
            }
            lastSeen.put(c, right);
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 5: Same as 4 but with an int[128/256] instead of a HashMap
    // ---------------------------------------------------------------------------------
    // Same O(n) time, O(1) space (fixed 256 slots). Fastest in practice, no boxing.
    // Store index+1 so that 0 means "never seen" (avoids filling with -1).
    static int slidingWindowArray(String s) {
        int[] nextPos = new int[256];
        int left = 0, best = 0;
        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            left = Math.max(left, nextPos[c]);
            nextPos[c] = right + 1;
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    /*
     * -------------------------------------------------------------------------------
     * TIPS & TRICKS TO REMEMBER
     * -------------------------------------------------------------------------------
     *  - "Longest substring such that <property>"  => sliding window, ALWAYS try it first.
     *  - Two flavours of shrinking:
     *       a) while(invalid) left++      (generic, works for any state)
     *       b) jump left using an index map (only when the violation is "duplicate")
     *  - Longest window => record the answer AFTER fixing the window.
     *    Shortest window (e.g. LC 76, 209) => record INSIDE the shrink loop.
     *  - The answer is bounded by the alphabet size, so space is O(1) in disguise.
     *  - Related problems in this list: 424, 904, 1004, 76, 438, 30, 209, 713, 1658.
     */

    // ----------------------------- self test --------------------------------------
    public static void main(String[] args) {
        String[] inputs = {"abcabcbb", "bbbbb", "pwwkew", "", " ", "abba", "dvdf", "tmmzuxt", "au"};
        int[] expected  = {3,          1,       3,        0,  1,   2,      3,      5,         2};
        for (int i = 0; i < inputs.length; i++) {
            check(inputs[i], expected[i], "bruteForce", bruteForce(inputs[i]));
            check(inputs[i], expected[i], "bruteForceEarlyBreak", bruteForceEarlyBreak(inputs[i]));
            check(inputs[i], expected[i], "slidingWindowSet", slidingWindowSet(inputs[i]));
            check(inputs[i], expected[i], "slidingWindowJump", slidingWindowJump(inputs[i]));
            check(inputs[i], expected[i], "slidingWindowArray", slidingWindowArray(inputs[i]));
        }
        System.out.println("LC 3: all approaches passed");
    }

    private static void check(String in, int exp, String name, int got) {
        if (exp != got) throw new AssertionError(name + "(\"" + in + "\") expected " + exp + " got " + got);
    }
}
