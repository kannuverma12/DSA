package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Stretch 1 of 4

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q169 | LeetCode 692 - Top K Frequent Words   [Medium]
 * Topics: Array, Hash Table, String, Trie, Sorting, Heap, Bucket Sort
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 692 - Top K Frequent Words)
 *   https://leetcode.com/problems/top-k-frequent-words/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of strings words and an integer k, return the k most frequent strings.
 *
 *   Return the answer sorted by the frequency from highest to lowest. Sort the words with the same frequency by their
 *   lexicographical order.
 *
 *   Example 1:
 *
 *   Input: words = ["i","love","leetcode","i","love","coding"], k = 2
 *   Output: ["i","love"]
 *   Explanation: "i" and "love" are the two most frequent words.
 *   Note that "i" comes before "love" due to a lower alphabetical order.
 *
 *   Example 2:
 *
 *   Input: words = ["the","day","is","sunny","the","the","the","sunny","is","is"], k = 4
 *   Output: ["the","is","sunny","day"]
 *   Explanation: "the", "is", "sunny" and "day" are the four most frequent words, with the number of occurrence being 4,
 *   3, 2 and 1 respectively.
 *
 *   Constraints:
 *
 *   - 1 <= words.length <= 500
 *   - 1 <= words[i].length <= 10
 *   - words[i] consists of lowercase English letters.
 *   - k is in the range [1, The number of unique words[i]]
 *
 *   Follow-up: Could you solve it in O(n log(k)) time and O(n) extra space?
 *
 * PROBLEM
 *   Return the k most frequent words, ordered by FREQUENCY DESCENDING and, for equal frequencies, by LEXICOGRAPHIC
 *   order ascending.
 *   ["i","love","leetcode","i","love","coding"], k=2 -> ["i","love"]
 *   ["the","day","is","sunny","the","the","the","sunny","is","is"], k=4 -> ["the","is","sunny","day"]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Q002 (347 Top K Frequent Elements) with a TWO-KEY ordering
 *   Same phases: COUNT (HashMap) then SELECT the top k. The only new thing is the comparator:
 *       better(a, b) = freq[a] > freq[b]  OR  (freq[a] == freq[b] AND a < b lexicographically)
 *   - Sort all distinct words with that comparator: O(m log m)
 *   - Min-heap of size k whose ROOT is the WORST of the best k: comparator reversed ("worse first"): pop when size > k
 *     -> O(m log k); extract in reverse
 *   - Bucket by frequency, sort each bucket lexicographically: O(m + sorting inside buckets)
 *
 * STEP 2: EDGE CASES
 *   - ties in frequency (the lexicographic tie-break is the whole point)
 *   - k equals the number of distinct words ; all words identical ; k = 1
 *   - heap order reversal at the end (poll gives the worst first)
 *   - uppercase vs lowercase: all lowercase per constraints
 */
public class S01_LC0692_TopKFrequentWords {

    private static Map<String, Integer> count(String[] words) {
        Map<String, Integer> f = new HashMap<>();
        for (String w : words) 
            f.merge(w, 1, Integer::sum);
        return f;
    }

    // APPROACH 1: Count, sort all distinct words with the two-key comparator, take the first k.
    // Time O(n + m log m)   Space O(m)
    static List<String> sortAll(String[] words, int k) {
        Map<String, Integer> f = count(words);
        List<String> list = new ArrayList<>(f.keySet());
        list.sort((a, b) -> f.get(a).equals(f.get(b)) ? a.compareTo(b) : f.get(b) - f.get(a));
        return new ArrayList<>(list.subList(0, k));
    }

    // APPROACH 2 (OPTIMAL for small k): Min-heap of size k keyed by "worst first".
    // Time O(n + m log k)   Space O(m + k)
    static List<String> minHeap(String[] words, int k) {
        Map<String, Integer> f = count(words);
        PriorityQueue<String> pq = new PriorityQueue<>((a, b) -> f.get(a).equals(f.get(b)) ? b.compareTo(a) : f.get(a) - f.get(b));
        for (String w : f.keySet()) {
            pq.add(w);
            if (pq.size() > k) pq.poll();                                      // drop the current worst
        }
        List<String> res = new ArrayList<>();
        while (!pq.isEmpty()) res.add(pq.poll());
        Collections.reverse(res);
        return res;
    }

    // APPROACH 3: Bucket sort by frequency; inside a bucket sort lexicographically.
    // Time O(n + m log m) worst   Space O(m)
    static List<String> bucketSort(String[] words, int k) {
        Map<String, Integer> f = count(words);
        @SuppressWarnings("unchecked")
        List<String>[] bucket = new List[words.length + 1];
        for (Map.Entry<String, Integer> e : f.entrySet()) {
            if (bucket[e.getValue()] == null) bucket[e.getValue()] = new ArrayList<>();
            bucket[e.getValue()].add(e.getKey());
        }
        List<String> res = new ArrayList<>();
        for (int freq = bucket.length - 1; freq >= 1 && res.size() < k; freq--) {
            if (bucket[freq] == null) continue;
            Collections.sort(bucket[freq]);
            for (String w : bucket[freq]) { if (res.size() == k) break; res.add(w); }
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "Top k by (primary DESC, secondary ASC)" => put BOTH keys into the comparator. For the heap, REVERSE it so
     *    the root is the worst candidate, and reverse the polled list at the end.
     *  - Counting + selection is the same skeleton as Q002 347, 451 (this list, sort characters by frequency),
     *    215 (Q047), 973 K Closest Points.
     *  - Trie + DFS gives lexicographic order for free but is rarely worth it here.
     *  - Related: 347 (Q002), 451, 215, 973, 1636 Sort Array by Increasing Frequency, 819 Most Common Word.
     */

    public static void main(String[] args) {
        String[][] w = {{"i", "love", "leetcode", "i", "love", "coding"}, {"the", "day", "is", "sunny", "the", "the", "the", "sunny", "is", "is"}, {"a"}, {"b", "a", "b", "a"},
            {"x", "y", "z"}, {"aaa", "aa", "a"}, {"c", "c", "b", "b", "a"}};
        int[] k = {2, 4, 1, 2, 3, 1, 3};
        String[] e = {"[i, love]", "[the, is, sunny, day]", "[a]", "[a, b]", "[x, y, z]", "[a]", "[b, c, a]"};
        for (int i = 0; i < w.length; i++) {
            ck("sortAll", e[i], sortAll(w[i], k[i]));
            ck("minHeap", e[i], minHeap(w[i], k[i]));
            ck("bucketSort", e[i], bucketSort(w[i], k[i]));
        }
        System.out.println("LC 692: all approaches passed");
    }

    private static void ck(String n, String e, List<String> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
