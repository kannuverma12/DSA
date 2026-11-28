package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * Q110 | LeetCode 30 - Substring with Concatenation of All Words   [Hard]
 * Topics: Hash Table, String, Sliding Window
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 30 - Substring with Concatenation of All Words)
 *   https://leetcode.com/problems/substring-with-concatenation-of-all-words/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a string s and an array of strings words. All the strings of words are of the same length.
 *
 *   A concatenated string is a string that exactly contains all the strings of any permutation of words concatenated.
 *
 *   - For example, if words = ["ab","cd","ef"], then "abcdef", "abefcd", "cdabef", "cdefab", "efabcd", and "efcdab" are
 *     all concatenated strings. "acdbef" is not a concatenated string because it is not the concatenation of any
 *     permutation of words.
 *
 *   Return an array of the starting indices of all the concatenated substrings in s. You can return the answer in any
 *   order.
 *
 *   Example 1:
 *
 *   Input: s = "barfoothefoobarman", words = ["foo","bar"]
 *
 *   Output: [0,9]
 *
 *   Explanation:
 *
 *   The substring starting at 0 is "barfoo". It is the concatenation of ["bar","foo"] which is a permutation of words.
 *
 *   The substring starting at 9 is "foobar". It is the concatenation of ["foo","bar"] which is a permutation of words.
 *
 *   Example 2:
 *
 *   Input: s = "wordgoodgoodgoodbestword", words = ["word","good","best","word"]
 *
 *   Output: []
 *
 *   Explanation:
 *
 *   There is no concatenated substring.
 *
 *   Example 3:
 *
 *   Input: s = "barfoofoobarthefoobarman", words = ["bar","foo","the"]
 *
 *   Output: [6,9,12]
 *
 *   Explanation:
 *
 *   The substring starting at 6 is "foobarthe". It is the concatenation of ["foo","bar","the"].
 *
 *   The substring starting at 9 is "barthefoo". It is the concatenation of ["bar","the","foo"].
 *
 *   The substring starting at 12 is "thefoobar". It is the concatenation of ["the","foo","bar"].
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 10^4
 *   - 1 <= words.length <= 5000
 *   - 1 <= words[i].length <= 30
 *   - s and words[i] consist of lowercase English letters.
 *
 * PROBLEM
 *   words[] are all the SAME length w. Find every starting index in s of a substring that is a
 *   concatenation of ALL words exactly once, in ANY order.
 *   s="barfoothefoobarman", words=["foo","bar"] -> [0, 9]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- sliding window over WORDS, not characters
 *   Total length L = w * count. A candidate start i is valid iff s[i..i+L) splits into `count` blocks of
 *   width w whose multiset equals the multiset of `words`.
 *   (1) Brute force: for every i cut the blocks and compare frequency maps - O(n * count * w).
 *   (2) OPTIMISE: starts that differ by w share blocks. Run a sliding window separately for each of the w
 *       alignments (offset 0..w-1): the window moves one WORD at a time, adding the new block and removing
 *       the oldest, maintaining a frequency map of blocks. Complexity O(n * w) -> each block hashed once
 *       per offset.
 *
 * STEP 2: EDGE CASES
 *   - duplicate words (["word","good","good"]) - use COUNTS, not a set
 *   - s shorter than the total length -> []
 *   - overlapping answers ("aaaa" with ["a","a"]) - report every valid start
 *   - a block that is not in the dictionary resets the window ; a block with too high a count shrinks it
 */
public class Q110_LC0030_SubstringWithConcatenationOfAllWords {

    // APPROACH 1: Brute force - test every start with a fresh frequency map.
    // Time O(n * count * w)   Space O(count)
    static List<Integer> bruteForce(String s, String[] words) {
        List<Integer> res = new ArrayList<>();
        int w = words[0].length(), count = words.length, total = w * count;
        Map<String, Integer> need = freq(words);
        for (int i = 0; i + total <= s.length(); i++) {
            Map<String, Integer> seen = new HashMap<>();
            int j = 0;
            for (; j < count; j++) {
                String block = s.substring(i + j * w, i + (j + 1) * w);
                int c = seen.merge(block, 1, Integer::sum);
                if (c > need.getOrDefault(block, 0)) break;
            }
            if (j == count) res.add(i);
        }
        return res;
    }

    // APPROACH 2 (OPTIMAL): w independent sliding windows moving one word at a time.
    // Time O(n * w)   Space O(count)
    static List<Integer> slidingWindow(String s, String[] words) {
        List<Integer> res = new ArrayList<>();
        int w = words[0].length(), count = words.length, n = s.length();
        Map<String, Integer> need = freq(words);
        for (int offset = 0; offset < w; offset++) {
            int left = offset, matched = 0;
            Map<String, Integer> window = new HashMap<>();
            for (int right = offset; right + w <= n; right += w) {
                String block = s.substring(right, right + w);
                if (!need.containsKey(block)) { window.clear(); matched = 0; left = right + w; continue; }   // reset
                window.merge(block, 1, Integer::sum);
                matched++;
                while (window.get(block) > need.get(block)) {                    // too many of this word: shrink from the left
                    String out = s.substring(left, left + w);
                    window.merge(out, -1, Integer::sum);
                    left += w;
                    matched--;
                }
                if (matched == count) {
                    res.add(left);
                    String out = s.substring(left, left + w);                    // slide: drop the oldest word
                    window.merge(out, -1, Integer::sum);
                    left += w;
                    matched--;
                }
            }
        }
        Collections.sort(res);
        return res;
    }

    private static Map<String, Integer> freq(String[] words) {
        Map<String, Integer> m = new HashMap<>();
        for (String x : words) m.merge(x, 1, Integer::sum);
        return m;
    }

    /*
     * TIPS & TRICKS
     *  - Fixed-size tokens => slide a window in units of ONE TOKEN and repeat for each alignment offset
     *    (0..w-1). That is the whole trick turning O(n*count*w) into O(n*w).
     *  - Frequency map equality ("is this window a permutation of the dictionary") is the same idea as
     *    438 Find All Anagrams and 76 Minimum Window Substring (counters + matched count).
     *  - Remember to shrink when a single token's count exceeds the requirement, and reset on foreign tokens.
     *  - Related: 438, 76, 567 Permutation in String, 3, 159, 1456, 187 Repeated DNA Sequences.
     */

    public static void main(String[] args) {
        String[] s = {"barfoothefoobarman", "wordgoodgoodgoodbestword", "barfoofoobarthefoobarman", "aaaa", "abc", "lingmindraboofooowingdingbarrwingmonkeypoundcake", "aaaaaaaaaaaaaa"};
        String[][] w = {{"foo", "bar"}, {"word", "good", "best", "word"}, {"bar", "foo", "the"}, {"a", "a"}, {"abcd"}, {"fooo", "barr", "wing", "ding", "wing"}, {"aa", "aa"}};
        for (int i = 0; i < s.length; i++) {
            List<Integer> e = bruteForce(s[i], w[i]);
            Collections.sort(e);
            ck("slidingWindow", e, slidingWindow(s[i], w[i]));
        }
        ck("known1", Arrays.asList(0, 9), slidingWindow(s[0], w[0]));
        ck("known2", new ArrayList<Integer>(), slidingWindow(s[1], w[1]));
        ck("known3", Arrays.asList(6, 9, 12), slidingWindow(s[2], w[2]));
        ck("known4", Arrays.asList(0, 1, 2), slidingWindow(s[3], w[3]));
        ck("known6", Arrays.asList(13), slidingWindow(s[5], w[5]));
        System.out.println("LC 30: all approaches passed");
    }

    private static void ck(String n, List<Integer> e, List<Integer> g) { if (!e.equals(g)) throw new AssertionError(n + " expected " + e + " got " + g); }

}
