package com.kv.google3months;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q186 | LeetCode 451 - Sort Characters By Frequency   [Medium]
 * Topics: Hash Table, String, Sorting, Heap, Bucket Sort, Counting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 451 - Sort Characters By Frequency)
 *   https://leetcode.com/problems/sort-characters-by-frequency/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s, sort it in decreasing order based on the frequency of the characters. The frequency of a character
 *   is the number of times it appears in the string.
 *
 *   Return the sorted string. If there are multiple answers, return any of them.
 *
 *   Example 1:
 *
 *   Input: s = "tree"
 *   Output: "eert"
 *   Explanation: 'e' appears twice while 'r' and 't' both appear once.
 *   So 'e' must appear before both 'r' and 't'. Therefore "eetr" is also a valid answer.
 *
 *   Example 2:
 *
 *   Input: s = "cccaaa"
 *   Output: "aaaccc"
 *   Explanation: Both 'c' and 'a' appear three times, so both "cccaaa" and "aaaccc" are valid answers.
 *   Note that "cacaca" is incorrect, as the same characters must be together.
 *
 *   Example 3:
 *
 *   Input: s = "Aabb"
 *   Output: "bbAa"
 *   Explanation: "bbaA" is also a valid answer, but "Aabb" is incorrect.
 *   Note that 'A' and 'a' are treated as two different characters.
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 5 * 10^5
 *   - s consists of uppercase and lowercase English letters and digits.
 *
 * PROBLEM
 *   Sort the characters of s in DECREASING order of frequency; equal characters must stay together; ties between
 *   different characters may come in any order.   "tree" -> "eert" or "eetr"      "cccaaa" -> "aaaccc" or "cccaaa"
 *
 * STEP 1: RECOGNISE THE PATTERN  -- count, then order the distinct characters by count (Q002 / Q169 family)
 *   1) COUNT the characters (array of 128/256 or a HashMap).
 *   2) ORDER the distinct characters by frequency descending, then emit each one `count` times.
 *   Ordering options: sort the distinct characters (O(d log d)), a max-heap (O(d log d)), or BUCKET SORT by frequency
 *   (a frequency is in [1, n] so buckets give O(n) total - the "sort by a bounded key" trick).
 *
 * STEP 2: EDGE CASES
 *   - empty string ; a single repeated character ; all distinct (any order)
 *   - case sensitive: 'a' and 'A' are different characters ; digits and symbols
 *   - the output must keep equal characters CONTIGUOUS
 *   - tests must accept any valid tie order (validate the property)
 */
public class Q186_LC0451_SortCharactersByFrequency {

    // APPROACH 1: Count in an array, sort the distinct characters by frequency descending.
    // Time O(n + d log d)   Space O(n)
    static String sortDistinct(String s) {
        int[] cnt = new int[128];
        for (char c : s.toCharArray()) cnt[c]++;
        List<Character> chars = new ArrayList<>();
        for (char c = 0; c < 128; c++) if (cnt[c] > 0) chars.add(c);
        chars.sort((a, b) -> cnt[b] - cnt[a]);
        StringBuilder sb = new StringBuilder();
        for (char c : chars) for (int i = 0; i < cnt[c]; i++) sb.append(c);
        return sb.toString();
    }

    // APPROACH 2: Max-heap of (character, count).
    // Time O(n + d log d)   Space O(d)
    static String maxHeap(String s) {
        Map<Character, Integer> cnt = new HashMap<>();
        for (char c : s.toCharArray()) cnt.merge(c, 1, Integer::sum);
        PriorityQueue<Map.Entry<Character, Integer>> pq = new PriorityQueue<>((a, b) -> b.getValue() - a.getValue());
        pq.addAll(cnt.entrySet());
        StringBuilder sb = new StringBuilder();
        while (!pq.isEmpty()) {
            Map.Entry<Character, Integer> e = pq.poll();
            for (int i = 0; i < e.getValue(); i++) sb.append(e.getKey());
        }
        return sb.toString();
    }

    // APPROACH 3 (OPTIMAL): Bucket sort by frequency (frequency <= n).
    // Time O(n)   Space O(n)
    static String bucketSort(String s) {
        int[] cnt = new int[128];
        for (char c : s.toCharArray()) cnt[c]++;
        @SuppressWarnings("unchecked")
        List<Character>[] bucket = new List[s.length() + 1];
        for (char c = 0; c < 128; c++) {
            if (cnt[c] == 0) continue;
            if (bucket[cnt[c]] == null) bucket[cnt[c]] = new ArrayList<>();
            bucket[cnt[c]].add(c);
        }
        StringBuilder sb = new StringBuilder();
        for (int f = s.length(); f >= 1; f--) {
            if (bucket[f] == null) continue;
            for (char c : bucket[f]) for (int i = 0; i < f; i++) sb.append(c);
        }
        return sb.toString();
    }

    /*
     * TIPS & TRICKS
     *  - "Order by frequency" = count, then rank the distinct keys. Bounded frequencies (<= n) => bucket sort in O(n).
     *  - Emit each character `count` times so equal characters stay contiguous.
     *  - Arrays of size 128/256 beat HashMap for characters.
     *  - Related: Q002 347 Top K Frequent Elements, Q169 692, 1636 Sort Array by Increasing Frequency, 387 First
     *    Unique Character, 1481, 767 Reorganize String, 1405 Longest Happy String (Q211).
     */

    static boolean valid(String in, String out) {
        if (in.length() != out.length()) return false;
        int[] cnt = new int[128];
        for (char c : in.toCharArray()) cnt[c]++;
        int prevFreq = Integer.MAX_VALUE;
        boolean[] closed = new boolean[128];
        for (int i = 0; i < out.length(); ) {
            char c = out.charAt(i);
            if (closed[c]) return false;                                  // a character appears in two separate runs
            int j = i;
            while (j < out.length() && out.charAt(j) == c) j++;
            if (j - i != cnt[c] || cnt[c] > prevFreq) return false;      // run length must equal frequency, frequencies non-increasing
            prevFreq = cnt[c];
            closed[c] = true;
            i = j;
        }
        return true;
    }

    public static void main(String[] args) {
        String[] in = {"tree", "cccaaa", "Aabb", "", "a", "abcabcabc", "aAaAaA", "112233", "zzzyyx", "Mississippi"};
        for (String s : in) {
            if (!valid(s, sortDistinct(s))) throw new AssertionError("sortDistinct " + s + " -> " + sortDistinct(s));
            if (!valid(s, maxHeap(s))) throw new AssertionError("maxHeap " + s + " -> " + maxHeap(s));
            if (!valid(s, bucketSort(s))) throw new AssertionError("bucketSort " + s + " -> " + bucketSort(s));
        }
        if (!bucketSort("Mississippi").startsWith("ssss") && !bucketSort("Mississippi").startsWith("iiii")) throw new AssertionError("most frequent first");
        System.out.println("LC 451: all approaches passed");
    }
}
