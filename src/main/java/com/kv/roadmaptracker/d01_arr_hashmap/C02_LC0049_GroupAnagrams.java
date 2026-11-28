package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 2 of 10

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * LeetCode 49 - Group Anagrams   [Medium]
 * Topics: Array, Hash Table, String, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 49 - Group Anagrams)
 *   https://leetcode.com/problems/group-anagrams/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of strings strs, group the anagrams together. You can return the answer in any order.
 *
 *   Example 1:
 *
 *   Input: strs = ["eat","tea","tan","ate","nat","bat"]
 *
 *   Output: [["bat"],["nat","tan"],["ate","eat","tea"]]
 *
 *   Explanation:
 *
 *   - There is no string in strs that can be rearranged to form "bat".
 *   - The strings "nat" and "tan" are anagrams as they can be rearranged to form each other.
 *   - The strings "ate", "eat", and "tea" are anagrams as they can be rearranged to form each other.
 *
 *   Example 2:
 *
 *   Input: strs = [""]
 *
 *   Output: [[""]]
 *
 *   Example 3:
 *
 *   Input: strs = ["a"]
 *
 *   Output: [["a"]]
 *
 *   Constraints:
 *
 *   - 1 <= strs.length <= 10^4
 *   - 0 <= strs[i].length <= 100
 *   - strs[i] consists of lowercase English letters.
 *
 * PROBLEM
 *   Group the strings that are anagrams of each other (any order of groups).
 *   ["eat","tea","tan","ate","nat","bat"] -> [["bat"],["nat","tan"],["ate","eat","tea"]]
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN
 * -------------------------------------------------------------------------------------
 *   "Group items that are 'the same' under some equivalence" => HASH BY A CANONICAL KEY.
 *   Question to ask: "what do all anagrams share that non-anagrams do not?"
 *       - their sorted characters         ("aet")
 *       - their character frequency vector (a1 e1 t1)
 *       - the product of distinct primes per letter (works, but overflows -> avoid)
 *   Then: Map<key, List<original>>.
 *
 * STEP 2: EDGE CASES
 *   - empty string "" is its own group (key "" / all-zero counts)
 *   - single-char strings, a single input string, all identical strings
 *   - letters only lower-case per constraints; if not, use a 256-wide count or a sort
 *   - Beware key collisions in count-based keys: counts [1,11] vs [11,1] concatenated
 *     without a separator both become "111". ALWAYS add a delimiter ('#').
 *
 * -------------------------------------------------------------------------------------
 * SOLUTIONS
 * -------------------------------------------------------------------------------------
 */
public class C02_LC0049_GroupAnagrams {

    // ---------------------------------------------------------------------------------
    // APPROACH 1: Brute force - compare every string with every group
    // ---------------------------------------------------------------------------------
    // For each word, scan existing groups and test "is anagram of group's first word".
    // Time : O(n^2 * L)  (L = word length, anagram test O(L) with counts)
    // Space: O(n * L)
    static List<List<String>> bruteForce(String[] strs) {
        List<List<String>> groups = new ArrayList<>();
        boolean[] used = new boolean[strs.length];
        for (int i = 0; i < strs.length; i++) {
            if (used[i]) continue;
            List<String> g = new ArrayList<>();
            g.add(strs[i]);
            for (int j = i + 1; j < strs.length; j++) {
                if (!used[j] && isAnagram(strs[i], strs[j])) {
                    g.add(strs[j]);
                    used[j] = true;
                }
            }
            groups.add(g);
        }
        return groups;
    }

    private static boolean isAnagram(String a, String b) {
        if (a.length() != b.length()) return false;
        int[] c = new int[26];
        for (int i = 0; i < a.length(); i++) { c[a.charAt(i) - 'a']++; c[b.charAt(i) - 'a']--; }
        for (int x : c) if (x != 0) return false;
        return true;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 2: Hash by SORTED string (the classic answer)
    // ---------------------------------------------------------------------------------
    // Time : O(n * L log L)   (sorting each word)
    // Space: O(n * L)
    static List<List<String>> sortedKey(String[] strs) {
        Map<String, List<String>> map = new HashMap<>();
        for (String s : strs) {
            char[] ch = s.toCharArray();
            Arrays.sort(ch);
            map.computeIfAbsent(new String(ch), k -> new ArrayList<>()).add(s);
        }
        return new ArrayList<>(map.values());
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 3 (OPTIMAL): Hash by character-count signature
    // ---------------------------------------------------------------------------------
    // Counting replaces sorting: O(L) per word instead of O(L log L).
    // Time : O(n * (L + 26))  = O(n * L)      Space: O(n * L)
    // The key is e.g. "1#0#0#...#1" (separator prevents "1,11" vs "11,1" collisions).
    static List<List<String>> countKey(String[] strs) {
        Map<String, List<String>> map = new HashMap<>();
        for (String s : strs) {
            int[] cnt = new int[26];
            for (int i = 0; i < s.length(); i++) cnt[s.charAt(i) - 'a']++;
            StringBuilder key = new StringBuilder();
            for (int c : cnt) key.append(c).append('#');
            map.computeIfAbsent(key.toString(), k -> new ArrayList<>()).add(s);
        }
        return new ArrayList<>(map.values());
    }

    /*
     * -------------------------------------------------------------------------------
     * TIPS & TRICKS
     * -------------------------------------------------------------------------------
     *  - "Group by / are they equivalent?" => design a CANONICAL FORM and use it as a
     *    HashMap key. Sorted form = simple; count form = faster for long words.
     *  - Use computeIfAbsent(key, k -> new ArrayList<>()).add(x) - the idiom to remember.
     *  - Which approach to say first? Sorted key (2 lines, obviously correct), then
     *    mention counting as an optimisation when L is large.
     *  - Same trick: 242 Valid Anagram, 438 Find All Anagrams (sliding window of counts),
     *    205 Isomorphic Strings (pattern signature), 290 Word Pattern, 760 Find Anagram Mappings,
     *    833 Find And Replace in String (index-keyed lookup).
     */

    public static void main(String[] args) {
        String[][] tests = {
            {"eat", "tea", "tan", "ate", "nat", "bat"}, {""}, {"a"}, {"", ""}, {"abc", "bca", "cab", "xyz"},
            {"ab", "ba", "aab", "aba", "baa", "b"}
        };
        for (String[] t : tests) {
            Set<Set<String>> expected = normalise(bruteForce(t));
            if (!expected.equals(normalise(sortedKey(t)))) throw new AssertionError("sortedKey " + Arrays.toString(t));
            if (!expected.equals(normalise(countKey(t)))) throw new AssertionError("countKey " + Arrays.toString(t));
            if (sortedKey(t).size() != expected.size()) throw new AssertionError("group count " + Arrays.toString(t));
        }
        System.out.println("LC 49: all approaches passed");
    }

    // order-insensitive comparison; groups compared as sorted lists to keep duplicates ("" ,"")
    private static Set<Set<String>> normalise(List<List<String>> groups) {
        Set<Set<String>> out = new HashSet<>();
        for (List<String> g : groups) {
            List<String> copy = new ArrayList<>(g);
            copy.sort(null);
            out.add(new HashSet<>(Arrays.asList(String.join("|", copy))));
        }
        return out;
    }
}
